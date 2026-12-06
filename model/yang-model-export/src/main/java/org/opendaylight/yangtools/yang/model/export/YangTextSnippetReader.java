/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.model.export;

import static java.util.Objects.requireNonNull;

import com.google.errorprone.annotations.concurrent.GuardedBy;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.util.Iterator;
import java.util.Objects;
import org.eclipse.jdt.annotation.NonNull;
import org.eclipse.jdt.annotation.NonNullByDefault;

final class YangTextSnippetReader extends Reader {
    @GuardedBy("lock")
    private Iterator<@NonNull String> it;
    @GuardedBy("lock")
    private String src;
    @GuardedBy("lock")
    private int begin;
    @GuardedBy("lock")
    private int avail;

    @NonNullByDefault
    YangTextSnippetReader(final Iterator<String> it) {
        this.it = requireNonNull(it);
    }

    @Override
    public void close() {
        synchronized (lock) {
            it = null;
            src = null;
            begin = 0;
            avail = 0;
        }
    }

    @GuardedBy("lock")
    private void ensureOpen() throws IOException {
        if (it == null) {
            throw new IOException("stream closed");
        }
    }

    @GuardedBy("lock")
    private boolean ensureSrc() {
        while (true) {
            if (avail == 0) {
                src = null;
                begin = 0;
            }
            if (src != null) {
                return true;
            }
            if (!it.hasNext()) {
                return false;
            }
            final var str = it.next();
            src = str;
            begin = 0;
            avail = str.length();
        }
    }

    @Override
    public boolean ready() throws IOException {
        synchronized (lock) {
            ensureOpen();
            return true;
        }
    }

    @Override
    public int read(final char[] cbuf, final int off, final int len) throws IOException {
        synchronized (lock) {
            ensureOpen();
            Objects.checkFromIndexSize(off, len, cbuf.length);
            return len == 0 ? 0 : readImpl(cbuf, off, len);
        }
    }

    @GuardedBy("lock")
    private int readImpl(final char[] dst, final int off, final int len) throws IOException {
        // initial seek to have something rea
        if (!ensureSrc()) {
            return -1;
        }

        int dstBegin = off;
        int remain = len;
        int ret = 0;

        do {
            final var toRead = Math.min(remain, avail);
            final var end = begin + toRead;
            src.getChars(begin, end, dst, dstBegin);
            begin = end;
            avail -= toRead;
            remain -= toRead;
            dstBegin += toRead;
            ret += toRead;
        } while (remain != 0 && ensureSrc());

        return ret;
    }

    @Override
    public long skip(final long value) throws IOException {
        synchronized (lock) {
            ensureOpen();
            if (value < 0) {
                throw new IllegalArgumentException("skip value is negative");
            }
            return skipImpl(value);
        }
    }

    @GuardedBy("lock")
    private long skipImpl(final long len) throws IOException {
        long remain = len;
        long ret = 0;
        while (ensureSrc() && remain != 0) {
            final var toSkip = Math.min(avail, remain);
            begin += toSkip;
            avail -= toSkip;
            remain -= toSkip;
        }
        return ret;
    }

    @Override
    public long transferTo(final Writer out) throws IOException {
        synchronized (lock) {
            ensureOpen();
            return transferToImpl(out);
        }
    }

    @GuardedBy("lock")
    private long transferToImpl(final Writer out) throws IOException {
        long ret = 0;
        while (ensureSrc()) {
            out.write(src, begin, avail);
            ret += avail;
            avail = 0;
        }
        return ret;
    }
}
