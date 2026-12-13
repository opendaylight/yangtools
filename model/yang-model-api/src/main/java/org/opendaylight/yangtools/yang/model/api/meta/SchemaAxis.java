/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.model.api.meta;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.opendaylight.yangtools.concepts.Immutable;
import org.opendaylight.yangtools.yang.model.api.stmt.SchemaNodeIdentifier;

/**
 * A YANG axis implying some form of addressability. YANG language defines such an axis via its use of
 * {@code schem node identifier} over the {@code schema tree}.
 *
 * @see SchemaNodeIdentifier
 * @since 16.2.0
 */
@NonNullByDefault
public interface SchemaAxis<A extends SchemaAxis<A>> extends Immutable {
    /**
     * {@return this axis class}
     */
    Class<A> axisClass();

    /**
     * {@return this axis absolute path class}
     */
    Class<? extends SchemaAxisPath<A>> pathClass();
}
