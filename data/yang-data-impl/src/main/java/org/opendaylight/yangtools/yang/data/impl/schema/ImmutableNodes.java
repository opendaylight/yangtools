/*
 * Copyright (c) 2014 Cisco Systems, Inc. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.data.impl.schema;

import static org.opendaylight.yangtools.yang.data.spi.node.ImmutableNodes.newContainerBuilder;

import java.io.IOException;
import org.eclipse.jdt.annotation.NonNull;
import org.opendaylight.yangtools.yang.data.api.YangInstanceIdentifier;
import org.opendaylight.yangtools.yang.data.api.YangInstanceIdentifier.NodeIdentifier;
import org.opendaylight.yangtools.yang.data.api.YangInstanceIdentifier.NodeWithValue;
import org.opendaylight.yangtools.yang.data.api.schema.NormalizedNode;
import org.opendaylight.yangtools.yang.data.api.schema.stream.YangInstanceIdentifierWriter;
import org.opendaylight.yangtools.yang.model.api.EffectiveModelContext;
import org.opendaylight.yangtools.yang.model.api.SchemaContext;

/**
 * Utility methods producing immutable implementations of various {@link NormalizedNode}s.
 *
 * @deprecated Use {@link org.opendaylight.yangtools.yang.data.spi.node.ImmutableNodes} instead.
 */
@Deprecated(since = "12.0.0", forRemoval = true)
public final class ImmutableNodes {
    // FIXME: YANGTOOLS-1074: we do not want this name
    private static final NodeIdentifier SCHEMACONTEXT_NAME = NodeIdentifier.create(SchemaContext.NAME);

    private ImmutableNodes() {
        // Hidden on purpose
    }

    /**
     * Convert YangInstanceIdentifier into a normalized node structure.
     *
     * @param ctx schema context to used during serialization
     * @param id instance identifier to convert to node structure starting from root
     * @return serialized normalized node for provided instance Id
     * @throws NullPointerException if any argument is null
     * @throws IllegalArgumentException if the identifier cannot be converted
     */
    @Deprecated(since = "12.0.0", forRemoval = true)
    public static @NonNull NormalizedNode fromInstanceId(final EffectiveModelContext ctx,
            final YangInstanceIdentifier id) {
        if (id.isEmpty()) {
            return newContainerBuilder().withNodeIdentifier(SCHEMACONTEXT_NAME).build();
        }

        final var result = new NormalizationResultHolder();
        try (var writer = ImmutableNormalizedNodeStreamWriter.from(result)) {
            try (var iidWriter = YangInstanceIdentifierWriter.open(writer, ctx, id)) {
                // leaf-list entry nodes are special: they require a value and we can derive it from our instance
                // identitifier
                final var lastArg = id.getLastPathArgument();
                if (lastArg instanceof NodeWithValue<?> withValue) {
                    writer.scalarValue(withValue.getValue());
                }
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Failed to convert " + id, e);
        }
        return result.getResult().data();
    }
}
