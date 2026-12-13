/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.model.api.meta;

import com.google.common.annotations.Beta;
import org.eclipse.jdt.annotation.NonNullByDefault;
import org.opendaylight.yangtools.concepts.Immutable;
import org.opendaylight.yangtools.yang.model.api.stmt.SchemaNodeIdentifier;

/**
 * An absolute path targetting, directly or indirectly, a {@code data node}. RFC7950's
 * {@code absolute schema node identifier} is such a path. RFC8791's {@code augment-structure} argument is another.
 *
 * @param <P> {@link DataNodePath} type
 * @see SchemaNodeIdentifier.Absolute
 * @since 16.2.0
 */
@Beta
public interface DataNodePath<P extends DataNodePath<P>> extends Immutable {
    /**
     * {@return this axis class}
     */
    @NonNullByDefault
    Class<P> pathClass();
}
