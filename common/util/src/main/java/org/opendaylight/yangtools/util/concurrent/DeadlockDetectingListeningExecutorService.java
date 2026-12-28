/*
 * Copyright (c) 2014 Brocade Communications Systems, Inc. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.util.concurrent;

import static java.util.Objects.requireNonNull;

import com.google.common.util.concurrent.ForwardingListenableFuture.SimpleForwardingListenableFuture;
import com.google.common.util.concurrent.ListenableFuture;
import java.lang.ScopedValue.Carrier;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;
import org.eclipse.jdt.annotation.NonNull;
import org.eclipse.jdt.annotation.Nullable;

/**
 * An implementation of ListeningExecutorService that attempts to detect deadlock scenarios that could occur if clients
 * invoke the returned Future's {@code get} methods synchronously.
 *
 * <p>Deadlock scenarios are most apt to occur with a backing single-threaded executor where setting of the Future's
 * result is executed on the single thread. Here's a scenario:
 * <ul>
 *   <li>Client code is currently executing in an executor's single thread.</li>
 *   <li>The client submits another task to the same executor.</li>
 *   <li>The client calls {@code get()} synchronously on the returned Future</li>
 * </ul>
 * The second submitted task will never execute since the single thread is currently executing the client code which
 * is blocked waiting for the submitted task to complete. Thus, deadlock has occurred.
 *
 * <p>This class prevents this scenario via the use of a {@link ScopedValue} variable. When a task is invoked,
 * the variable is set and, when a task completes, the variable is cleared. Futures returned from this class override
 * the {@code get} methods to check if the veriable is set. If it is, an ExecutionException is thrown with a custom
 * cause.
 *
 * @author Thomas Pantelis
 * @author Robert Varga
 */
public class DeadlockDetectingListeningExecutorService extends AsyncNotifyingListeningExecutorService {
    /*
     * We cannot use a static field simply because our API contract allows nesting, which means some
     * tasks may be submitted to underlay and some to overlay service -- and the two cases need to
     * be discerned reliably.
     */
    private final @NonNull ScopedValue<@Nullable Void> deadlockDetector = ScopedValue.newInstance();
    private final @NonNull Supplier<Exception> deadlockExceptionFunction;

    /**
     * Constructor.
     *
     * @param delegate the backing ExecutorService.
     * @param deadlockExceptionSupplier Supplier that returns an Exception instance to set as the
     *             cause of the ExecutionException when a deadlock is detected.
     */
    public DeadlockDetectingListeningExecutorService(final @NonNull ExecutorService delegate,
            final @NonNull Supplier<Exception> deadlockExceptionSupplier) {
        this(delegate, deadlockExceptionSupplier, null);
    }

    /**
     * Constructor.
     *
     * @param delegate the backing ExecutorService.
     * @param deadlockExceptionSupplier Supplier that returns an Exception instance to set as the
     *             cause of the ExecutionException when a deadlock is detected.
     * @param listenableFutureExecutor the executor used to run listener callbacks asynchronously.
     *             If null, no executor is used.
     */
    public DeadlockDetectingListeningExecutorService(final @NonNull ExecutorService delegate,
            final @NonNull Supplier<Exception> deadlockExceptionSupplier,
            final @Nullable Executor listenableFutureExecutor) {
        super(delegate, listenableFutureExecutor);
        deadlockExceptionFunction = requireNonNull(deadlockExceptionSupplier);
    }

    @Override
    public void execute(final Runnable command) {
        getDelegate().execute(wrapRunnable(command));
    }

    @Override
    public <T> ListenableFuture<T> submit(final Callable<T> task) {
        return wrapListenableFuture(super.submit(wrapCallable(task)));
    }

    @Override
    public ListenableFuture<?> submit(final Runnable task) {
        return wrapListenableFuture(super.submit(wrapRunnable(task)));
    }

    @Override
    public <T> ListenableFuture<T> submit(final Runnable task, final T result) {
        return wrapListenableFuture(super.submit(wrapRunnable(task), result));
    }

    private @NonNull Carrier primeDetector() {
        if (deadlockDetector.isBound()) {
            throw new IllegalStateException("Detector for " + this + " has already been primed");
        }
        return ScopedValue.where(deadlockDetector, null);
    }

    private void checkDeadLockDetector() throws ExecutionException {
        if (deadlockDetector.isBound()) {
            throw new ExecutionException("A potential deadlock was detected.", deadlockExceptionFunction.get());
        }
    }

    private @NonNull Runnable wrapRunnable(final @Nullable Runnable task) {
        requireNonNull(task);
        return () -> primeDetector().run(task);
    }

    private <T> @NonNull Callable<T> wrapCallable(final @NonNull Callable<T> task) {
        requireNonNull(task);
        return () -> primeDetector().call(task::call);
    }

    private <T> @NonNull ListenableFuture<T> wrapListenableFuture(final @NonNull ListenableFuture<T> delegate) {
        // This creates a forwarding Future that overrides calls to get(...) to check, via the ScopedValue,
        // if the caller is doing a blocking call on a thread from this executor. If so, we detect this as a deadlock
        // and throw an ExecutionException even though it may not be a deadlock if there are more than 1 thread
        // in the pool. Either way, there's bad practice somewhere, either on the client side for doing a blocking call
        // or in the framework's threading model.
        return new SimpleForwardingListenableFuture<>(delegate) {
            @Override
            public T get() throws InterruptedException, ExecutionException {
                checkDeadLockDetector();
                return super.get();
            }

            @Override
            public T get(final long timeout, final TimeUnit unit)
                    throws InterruptedException, ExecutionException, TimeoutException {
                checkDeadLockDetector();
                return super.get(timeout, unit);
            }
        };
    }
}
