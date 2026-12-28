/*
 * Copyright (c) 2014 Brocade Communications Systems, Inc. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.util.concurrent;

import static java.util.Objects.requireNonNull;

import com.google.common.util.concurrent.ExecutionList;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListenableFutureTask;
import java.util.concurrent.Callable;
import java.util.concurrent.Executor;
import java.util.concurrent.FutureTask;
import org.eclipse.jdt.annotation.NonNull;
import org.eclipse.jdt.annotation.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A {@link FutureTask} that also implements the {@link ListenableFuture} interface similar to
 * Guava's {@link ListenableFutureTask}. This class differs from ListenableFutureTask in that it
 * allows an {@link Executor} to be specified on construction that is used to execute listener
 * callback Runnables, registered via {@link #addListener}, asynchronously when this task completes.
 * This is useful when you want to guarantee listener executions are off-loaded onto another thread
 * to avoid blocking the thread that completed this task, as a common use case is to pass an
 * executor that runs tasks in the same thread as the caller (i.e. MoreExecutors#sameThreadExecutor)
 * to {@link #addListener}.
 *
 * <p>Note: the Executor specified on construction does not replace the Executor specified in
 * {@link #addListener}. The latter Executor is still used however, if it is detected that the
 * listener Runnable would execute in the thread that completed this task, the listener
 * is executed on Executor specified on construction.
 *
 * @author Thomas Pantelis
 * @author Robert Varga
 *
 * @param <V> the Future result value type
 */
public class AsyncNotifyingListenableFutureTask<V> extends FutureTask<V> implements ListenableFuture<V> {

    private static final class DelegatingAsyncNotifyingListenableFutureTask<V>
            extends AsyncNotifyingListenableFutureTask<V> {

        /**
         * The executor used to run listener callbacks.
         */
        private final @NonNull Executor listenerExecutor;

        private DelegatingAsyncNotifyingListenableFutureTask(final Callable<V> callable,
                final @NonNull Executor listenerExecutor) {
            super(callable);
            this.listenerExecutor = requireNonNull(listenerExecutor);
        }

        private DelegatingAsyncNotifyingListenableFutureTask(final Runnable runnable, final @Nullable V result,
                final @NonNull Executor listenerExecutor) {
            super(runnable, result);
            this.listenerExecutor = requireNonNull(listenerExecutor);
        }

        @Override
        public void addListener(final Runnable listener,  final Executor executor) {
            // Wrap the listener Runnable in a DelegatingRunnable. If the specified executor is one that
            // runs tasks in the same thread as the caller submitting the task
            // (e.g. {@link com.google.common.util.concurrent.MoreExecutors#sameThreadExecutor}) and the
            // listener is executed from the #done method, then the DelegatingRunnable will detect this
            // via the ScopedValue and submit the listener Runnable to the listenerExecutor.
            //
            // On the other hand, if this task is already complete, the call to ExecutionList#add in
            // superclass will execute the listener Runnable immediately and, since the ScopedValue will not be bound,
            // the DelegatingRunnable will run the listener Runnable inline.
            super.addListener(new DelegatingRunnable(listener, listenerExecutor), executor);
        }
    }

    private static final class DelegatingRunnable implements Runnable {
        private final Runnable delegate;
        private final Executor executor;

        DelegatingRunnable(final Runnable delegate, final Executor executor) {
            this.delegate = requireNonNull(delegate);
            this.executor = requireNonNull(executor);
        }

        @Override
        public void run() {
            if (ON_TASK_COMPLETION_THREAD.isBound()) {
                // We're running on the task completion thread so off-load to the executor.
                LOG.trace("Submitting ListenenableFuture Runnable from thread {} to executor {}",
                        Thread.currentThread().getName(), executor);
                executor.execute(delegate);
            } else {
                // We're not running on the task completion thread so run the delegate inline.
                LOG.trace("Executing ListenenableFuture Runnable on this thread: {}",
                        Thread.currentThread().getName());
                delegate.run();
            }
        }
    }

    private static final Logger LOG = LoggerFactory.getLogger(AsyncNotifyingListenableFutureTask.class);

    /**
     * A ScopedValue used to detect if the task completion thread is running the listeners.
     */
    private static final ScopedValue<@Nullable Void> ON_TASK_COMPLETION_THREAD = ScopedValue.newInstance();

    /**
     *  The execution list to hold our listeners.
     */
    private final ExecutionList executionList = new ExecutionList();

    private AsyncNotifyingListenableFutureTask(final @NonNull Callable<V> callable) {
        super(callable);
    }

    private AsyncNotifyingListenableFutureTask(final @NonNull Runnable runnable, final @Nullable V result) {
        super(runnable, result);
    }

    /**
     * Creates an {@code AsyncListenableFutureTask} that will upon running, execute the given
     * {@code Callable}.
     *
     * @param callable the callable task
     * @param listenerExecutor the executor used to run listener callbacks asynchronously.
     *                         If null, no executor is used.
     */
    public static <V> @NonNull AsyncNotifyingListenableFutureTask<V> create(final @NonNull Callable<V> callable,
            final @Nullable Executor listenerExecutor) {
        if (listenerExecutor == null) {
            return new AsyncNotifyingListenableFutureTask<>(callable);
        }
        return new DelegatingAsyncNotifyingListenableFutureTask<>(callable, listenerExecutor);
    }

    /**
     * Creates a {@code AsyncListenableFutureTask} that will upon running, execute the
     * given {@code Runnable}, and arrange that {@code get} will return the
     * given result on successful completion.
     *
     * @param runnable the runnable task
     * @param result the result to return on successful completion.
     * @param listenerExecutor the executor used to run listener callbacks asynchronously.
     *                         If null, no executor is used.
     */
    public static <V> @NonNull AsyncNotifyingListenableFutureTask<V> create(final @NonNull Runnable runnable,
            final @Nullable V result, final @Nullable Executor listenerExecutor) {
        if (listenerExecutor == null) {
            return new AsyncNotifyingListenableFutureTask<>(runnable, result);
        }
        return new DelegatingAsyncNotifyingListenableFutureTask<>(runnable, result, listenerExecutor);
    }

    @Override
    public void addListener(final Runnable listener, final Executor executor) {
        executionList.add(listener, executor);
    }

    /**
     * Called by the base class when the future result is set. We invoke our listeners.
     */
    @Override
    protected void done() {
        ScopedValue.where(ON_TASK_COMPLETION_THREAD, null).run(executionList::execute);
    }
}
