/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.data.spi.node.impl;

import static java.util.Objects.requireNonNull;

import java.util.HashMap;
import org.eclipse.jdt.annotation.NonNullByDefault;
import org.opendaylight.yangtools.util.ImmutableOffsetMap;
import org.opendaylight.yangtools.yang.common.QName;
import org.opendaylight.yangtools.yang.data.api.YangInstanceIdentifier.NodeIdentifier;
import org.opendaylight.yangtools.yang.data.api.schema.DataContainerChild;
import org.opendaylight.yangtools.yang.data.api.schema.NormalizedStructure;

/**
 * A {@link NormalizedStructure.Builder} producing immutable on-heap {@link NormalizedStructure} instances.
 *
 * @since 17.0.0
 */
@NonNullByDefault
final class ImmutableStructureBuilder implements NormalizedStructure.Builder {
    private final HashMap<NodeIdentifier, DataContainerChild> children;
    private final QName name;

    ImmutableStructureBuilder(final QName name) {
        this.name = requireNonNull(name);
        children = MapFactory.INSTANCE.newHashMap();
    }

    ImmutableStructureBuilder(final QName name, final int size) {
        this.name = requireNonNull(name);
        children = MapFactory.INSTANCE.newHashMap(size);
    }

    @Override
    public NormalizedStructure.Builder withChild(final DataContainerChild child) {
        children.put(child.name(), child);
        return this;
    }

    @Override
    public NormalizedStructure.Builder withoutChild(final NodeIdentifier childName) {
        children.remove(requireNonNull(childName));
        return this;
    }

    @Override
    public NormalizedStructure build() {
        return new ImmutableStructure(name, ImmutableOffsetMap.unorderedCopyOf(children));
    }
}
