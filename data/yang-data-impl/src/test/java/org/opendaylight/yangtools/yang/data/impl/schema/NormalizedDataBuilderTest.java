/*
 * Copyright (c) 2016 Cisco Systems, Inc. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.data.impl.schema;

import org.junit.jupiter.api.Test;
import org.opendaylight.yangtools.yang.common.QName;
import org.opendaylight.yangtools.yang.common.XMLNamespace;
import org.opendaylight.yangtools.yang.data.api.YangInstanceIdentifier.NodeIdentifier;
import org.opendaylight.yangtools.yang.data.api.YangInstanceIdentifier.NodeIdentifierWithPredicates;
import org.opendaylight.yangtools.yang.data.api.YangInstanceIdentifier.NodeWithValue;
import org.opendaylight.yangtools.yang.data.spi.node.ImmutableNodes;

class NormalizedDataBuilderTest {
    @Test
    void testSchemaUnaware() {
        // Container
        final var builder = ImmutableNodes.newContainerBuilder()
            .withNodeIdentifier(getNodeIdentifier("container"))
            .withChild(ImmutableNodes.leafNode(getNodeIdentifier("leaf"), "String"))
            .withChild(ImmutableNodes.<Integer>newSystemLeafSetBuilder()
                .withNodeIdentifier(getNodeIdentifier("leaf"))
                .withChildValue(1)
                .withChild(ImmutableNodes.leafSetEntry(getNodeWithValueIdentifier("leaf", 3)))
                .build())
            .withChild(ImmutableNodes.newSystemMapBuilder()
                .withNodeIdentifier(getNodeIdentifier("list"))
                .withChild(ImmutableNodes.newMapEntryBuilder()
                    .withChild(ImmutableNodes.leafNode(getNodeIdentifier("uint32InList"), 1))
                    .withChild(ImmutableNodes.newContainerBuilder()
                        .withNodeIdentifier(getNodeIdentifier("containerInList"))
                        .build())
                    .withNodeIdentifier(NodeIdentifierWithPredicates.of(getNodeIdentifier("list").getNodeType(),
                        getNodeIdentifier("uint32InList").getNodeType(), 1))
                    .build())
                .build())
            .withChild(ImmutableNodes.leafNode(getNodeIdentifier("augmentUint32"), 11));

        // This works without schema (adding child from augment as a direct child)
        builder.withChild(ImmutableNodes.leafNode(getNodeIdentifier("augmentUint32"), 11));
    }

    private static <T> NodeWithValue<T> getNodeWithValueIdentifier(final String localName, final T value) {
        return new NodeWithValue<>(getQName(localName), value);
    }

    private static QName getQName(final String localName) {
        return QName.create(XMLNamespace.of("namespace"), localName);
    }

    private static NodeIdentifier getNodeIdentifier(final String localName) {
        return new NodeIdentifier(getQName(localName));
    }
}
