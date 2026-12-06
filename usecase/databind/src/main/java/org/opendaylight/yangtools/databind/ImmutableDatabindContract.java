/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.databind;

import static java.util.Objects.requireNonNull;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.opendaylight.yangtools.concepts.Immutable;

/**
 * An anonymous {@link ConstantDatabindContract}.
 *
 * @param databind the {@link DatabindContext}
 * @since 16.2.0
 */
@NonNullByDefault
record ImmutableDatabindContract(DatabindContext databind) implements ConstantDatabindContract, Immutable {
    ImmutableDatabindContract {
        requireNonNull(databind);
    }

    @Override
    public Class<ImmutableDatabindContract> databindContract() {
        return ImmutableDatabindContract.class;
    }
}
