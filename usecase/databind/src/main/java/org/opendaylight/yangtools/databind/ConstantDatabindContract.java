/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.databind;

import com.google.common.annotations.Beta;
import com.google.errorprone.annotations.DoNotCall;
import com.google.errorprone.annotations.DoNotMock;
import com.google.errorprone.annotations.InlineMe;
import org.eclipse.jdt.annotation.NonNullByDefault;

/**
 * The {@link DatabindContract} of having a constant {@link DatabindContext}. Implements {@link DatabindProvider} for
 * convenience.
 *
 * @since 16.2.0
 */
@Beta
@DoNotMock
@NonNullByDefault
public interface ConstantDatabindContract extends DatabindContract, DatabindProvider {
    @Override
    DatabindContext databind();

    @Override
    Class<? extends ConstantDatabindContract> databindContract();

    /**
     * {@return always the same {@link DatabindContext}}
     *
     * @deprecated Use {@link #databind()} instead
     * @see #databind()
     */
    @Override
    @DoNotCall
    @Deprecated
    @InlineMe(replacement = "this.databind()")
    default DatabindContext currentDatabind() {
        return databind();
    }

    /**
     * {@return a {@link DatabindContract} promising a constant {@link DatabindContext}}
     *
     * @param databind the {@link DatabindContext}
     */
    static ConstantDatabindContract of(final DatabindContext databind) {
        return new ImmutableDatabindContract(databind);
    }
}
