/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.databind;

import com.google.errorprone.annotations.DoNotCall;
import com.google.errorprone.annotations.DoNotMock;
import com.google.errorprone.annotations.InlineMe;
import org.eclipse.jdt.annotation.NonNullByDefault;

/**
 * The {@link DatabindContract} of a {@link DatabindProvider} having a constant {@link DatabindContext}.
 *
 * @since 16.2.0
 */
@NonNullByDefault
@DoNotMock("Use a ImmutableDatabindProvider instead")
public interface ConstantDatabindProvider extends DatabindContract, DatabindProvider {
    @Override
    DatabindContext databind();

    @Override
    default Class<? extends ConstantDatabindProvider> databindContract() {
        return ConstantDatabindProvider.class;
    }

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
}
