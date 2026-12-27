/*
 * Copyright (c) 2021 PANTHEON.tech s.r.o. All rights reserved.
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
final class NormalizedNodePrettyTree extends NormalizedDataPrettyTree {
    private final NormalizedNode node;

    NormalizedNodePrettyTree(final NormalizedNode node) {
        this.node = requireNonNull(node);
    }

    @Override
    void appendToImpl(final Appendable sb, final int depth) throws IOException {
        appendNode(sb, depth, null, node);
    }
}
