/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.data.api.schema;

import static java.util.Objects.requireNonNull;

import java.io.IOException;
import org.eclipse.jdt.annotation.NonNullByDefault;

@NonNullByDefault
final class NormalizedStructurePrettyTree extends NormalizedDataPrettyTree {
    private final NormalizedStructure structure;

    NormalizedStructurePrettyTree(final NormalizedStructure structure) {
        this.structure = requireNonNull(structure);
    }

    @Override
    void appendToImpl(final Appendable sb, final int depth) throws IOException {
        appendQualified(sb, depth, null, structure.name(), structure);
    }
}
