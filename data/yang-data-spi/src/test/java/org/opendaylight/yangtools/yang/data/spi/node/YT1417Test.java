/*
 * Copyright (c) 2022 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.data.spi.node;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.Mockito.doReturn;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.opendaylight.yangtools.yang.common.QName;
import org.opendaylight.yangtools.yang.data.api.YangInstanceIdentifier.NodeIdentifier;
import org.opendaylight.yangtools.yang.data.api.YangInstanceIdentifier.NodeWithValue;
import org.opendaylight.yangtools.yang.data.api.schema.ContainerNode;
import org.opendaylight.yangtools.yang.data.api.schema.SystemLeafSetNode;
import org.opendaylight.yangtools.yang.data.api.schema.UserLeafSetNode;

@ExtendWith(MockitoExtension.class)
class YT1417Test {
    private static final QName FOO = QName.create("foo", "foo");
    private static final QName BAR = QName.create("foo", "bar");

    @Mock
    private ContainerNode mockContainer;
    @Mock
    private SystemLeafSetNode<String> mockSystemLeafSet;
    @Mock
    private UserLeafSetNode<String> mockUserLeafSet;

    @Test
    void testContainerNodeEquality() {
        doReturn(new NodeIdentifier(FOO)).when(mockContainer).name();
        doReturn(1).when(mockContainer).size();
        doReturn(ImmutableNodes.leafNode(BAR, "abc")).when(mockContainer).childByArg(new NodeIdentifier(BAR));

        assertEquals(ImmutableNodes.newContainerBuilder()
            .withNodeIdentifier(new NodeIdentifier(FOO))
            .withChild(ImmutableNodes.leafNode(BAR, "abc"))
            .build(), mockContainer);

        // Mismatched identifier
        assertNotEquals(ImmutableNodes.newContainerBuilder()
            .withNodeIdentifier(new NodeIdentifier(BAR))
            .withChild(ImmutableNodes.leafNode(BAR, "abc"))
            .build(), mockContainer);

        // Mismatched child size
        assertNotEquals(ImmutableNodes.newContainerBuilder()
            .withNodeIdentifier(new NodeIdentifier(FOO))
            .withChild(ImmutableNodes.leafNode(FOO, "abc"))
            .withChild(ImmutableNodes.leafNode(BAR, "abc"))
            .build(), mockContainer);

        // Mismatched child
        doReturn(null).when(mockContainer).childByArg(new NodeIdentifier(FOO));
        assertNotEquals(ImmutableNodes.newContainerBuilder()
            .withNodeIdentifier(new NodeIdentifier(FOO))
            .withChild(ImmutableNodes.leafNode(FOO, "abc"))
            .build(), mockContainer);
    }

    @Test
    void testSystemLeafSetNodeEquality() {
        doReturn(new NodeIdentifier(FOO)).when(mockSystemLeafSet).name();
        doReturn(1).when(mockSystemLeafSet).size();
        doReturn(ImmutableNodes.leafSetEntry(FOO, "abc")).when(mockSystemLeafSet)
            .childByArg(new NodeWithValue<>(FOO, "abc"));

        assertEquals(ImmutableNodes.newSystemLeafSetBuilder()
            .withNodeIdentifier(new NodeIdentifier(FOO))
            .withChild(ImmutableNodes.leafSetEntry(FOO, "abc"))
            .build(), mockSystemLeafSet);

        // Mismatched identifier
        assertNotEquals(ImmutableNodes.newSystemLeafSetBuilder()
            .withNodeIdentifier(new NodeIdentifier(BAR))
            .withChild(ImmutableNodes.leafSetEntry(BAR, "abc"))
            .build(), mockSystemLeafSet);

        // Mismatched child size
        assertNotEquals(ImmutableNodes.newSystemLeafSetBuilder()
            .withNodeIdentifier(new NodeIdentifier(FOO))
            .withChild(ImmutableNodes.leafSetEntry(FOO, "abc"))
            .withChild(ImmutableNodes.leafSetEntry(FOO, "def"))
            .build(), mockSystemLeafSet);

        // Mismatched child
        doReturn(null).when(mockSystemLeafSet).childByArg(new NodeWithValue<>(FOO, "def"));
        assertNotEquals(ImmutableNodes.newSystemLeafSetBuilder()
            .withNodeIdentifier(new NodeIdentifier(FOO))
            .withChild(ImmutableNodes.leafSetEntry(FOO, "def"))
            .build(), mockSystemLeafSet);
    }

    @Test
    void testUserLeafSetNodeEquality() {
        doReturn(new NodeIdentifier(FOO)).when(mockUserLeafSet).name();
        doReturn(List.of(
            ImmutableNodes.leafSetEntry(FOO, "abc"),
            ImmutableNodes.leafSetEntry(FOO, "def"))).when(mockUserLeafSet).body();

        assertEquals(ImmutableNodes.newUserLeafSetBuilder()
            .withNodeIdentifier(new NodeIdentifier(FOO))
            .withChild(ImmutableNodes.leafSetEntry(FOO, "abc"))
            .withChild(ImmutableNodes.leafSetEntry(FOO, "def"))
            .build(), mockUserLeafSet);

        // Mismatched identifier
        assertNotEquals(ImmutableNodes.newUserLeafSetBuilder()
            .withNodeIdentifier(new NodeIdentifier(BAR))
            .withChild(ImmutableNodes.leafSetEntry(BAR, "abc"))
            .withChild(ImmutableNodes.leafSetEntry(BAR, "def"))
            .build(), mockUserLeafSet);

        // Mismatched child order
        assertNotEquals(ImmutableNodes.newUserLeafSetBuilder()
            .withNodeIdentifier(new NodeIdentifier(FOO))
            .withChild(ImmutableNodes.leafSetEntry(FOO, "def"))
            .withChild(ImmutableNodes.leafSetEntry(FOO, "abc"))
            .build(), mockUserLeafSet);
    }
}
