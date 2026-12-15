/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.data.spi.node.impl;

import static java.util.Objects.requireNonNull;

import org.eclipse.jdt.annotation.NonNull;
import org.opendaylight.yangtools.yang.common.QName;
import org.opendaylight.yangtools.yang.data.api.YangInstanceIdentifier.NodeIdentifier;
import org.opendaylight.yangtools.yang.data.api.schema.DataContainerChild;
import org.opendaylight.yangtools.yang.data.api.schema.NormalizedStructure;

/**
 * A {@link NormalizedStructure.Builder} producing immutable on-heap {@link NormalizedStructure} instances.
 *
 * @since 17.0.0
 */
final class ImmutableStructureBuilder implements NormalizedStructure.Builder {
    private final @NonNull QName name;

    ImmutableStructureBuilder(final QName name) {
        this.name = requireNonNull(name);
    }

    @Override
    public NormalizedStructure.Builder addChild(final DataContainerChild child) {
        // FIXME: implement this
        return this;
    }

    @Override
    public NormalizedStructure.Builder removeChild(final NodeIdentifier childName) {
        // FIXME: implement this
        return this;
    }

    @Override
    public NormalizedStructure build() {
        // FIXME: implement this
        throw new UnsupportedOperationException();
    }
}
