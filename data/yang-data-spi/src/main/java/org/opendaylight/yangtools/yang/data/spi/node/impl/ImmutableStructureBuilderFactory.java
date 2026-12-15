/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.data.spi.node.impl;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.opendaylight.yangtools.yang.common.QName;
import org.opendaylight.yangtools.yang.data.api.schema.NormalizedStructure;

/**
 * A {@link NormalizedStructure} producing builders which produce immutable on-heap
 * {@link NormalizedStructure} instances.
 *
 * @since 17.0.0
 */
@NonNullByDefault
public final class ImmutableStructureBuilderFactory implements NormalizedStructure.BuilderFactory {
    /**
     * Default constructor.
     */
    public ImmutableStructureBuilderFactory() {
        // Nothing else
    }

    @Override
    public NormalizedStructure.Builder newStructureBuilder(final QName name) {
        return new ImmutableStructureBuilder(name);
    }

    @Override
    public NormalizedStructure.Builder newStructureBuilder(final QName name, final int sizeHint) {
        return sizeHint >= 0 ? new ImmutableStructureBuilder(name, sizeHint) : newStructureBuilder(name);
    }
}
