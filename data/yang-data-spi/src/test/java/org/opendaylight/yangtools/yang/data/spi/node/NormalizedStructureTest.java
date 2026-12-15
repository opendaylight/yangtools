/*
 * Copyright (c) 2026 PANTHEON.tech s.r.o. All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.data.spi.node;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doReturn;

import com.google.common.testing.EqualsTester;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.opendaylight.yangtools.yang.data.api.YangInstanceIdentifier.NodeIdentifier;
import org.opendaylight.yangtools.yang.data.api.schema.NormalizedStructure;

@ExtendWith(MockitoExtension.class)
class NormalizedStructureTest extends AbstractPrettyTreeTest {
    @Mock
    private NormalizedStructure mockStructure;

    @Test
    void nullNameThrows() {
        assertThrows(NullPointerException.class, () -> ImmutableNodes.newStructureBuilder(null));
    }

    @Test
    void hintCanBeNegative() {
        assertNotNull(ImmutableNodes.structureBuilderFactory().newStructureBuilder(ROOT_QNAME, -42));
    }

    @Test
    void hintCanBeNonNegative() {
        assertNotNull(ImmutableNodes.structureBuilderFactory().newStructureBuilder(ROOT_QNAME, 0));
    }

    @Test
    void hashCodeIsPredictable() {
        assertEquals(957347517, newMapNodeStructure().hashCode());
    }

    @Test
    void emptySizeIsEmptyToString() {
        final var structure = ImmutableNodes.newStructureBuilder(ROOT_QNAME).build();
        assertTrue(structure.isEmpty());
        assertEquals(0, structure.size());
        assertEquals("""
            ImmutableStructure{name=(urn:opendaylight:controller:sal:dom:store:test?revision=2014-03-13)root, body=[]}\
            """, structure.toString());
    }

    @Test
    void nonEmptySizeIsEmptyToString() {
        final var structure = newMapNodeStructure();
        assertFalse(structure.isEmpty());
        assertEquals(1, structure.size());
        assertEquals("""
            ImmutableStructure{name=(urn:opendaylight:controller:sal:dom:store:test?revision=2014-03-13)root, body=[\
            ImmutableSystemMapNode{name=(urn:opendaylight:controller:sal:dom:store:test?revision=2014-03-13)list-a, \
            body=UnmodifiableCollection{[ImmutableMapEntryNode{name=(urn:opendaylight:controller:sal:dom:store:test?\
            revision=2014-03-13)list-a[{(urn:opendaylight:controller:sal:dom:store:test?revision=2014-03-13)leaf-a=bar}\
            ], body=[ImmutableLeafNode{name=(urn:opendaylight:controller:sal:dom:store:test?revision=2014-03-13)leaf-a\
            , body=bar}, ImmutableSystemMapNode{name=(urn:opendaylight:controller:sal:dom:store:test?revision=\
            2014-03-13)list-b, body=UnmodifiableCollection{[ImmutableMapEntryNode{\
            name=(urn:opendaylight:controller:sal:dom:store:test?revision=2014-03-13)list-b[{\
            (urn:opendaylight:controller:sal:dom:store:test?revision=2014-03-13)leaf-b=two}], body=[\
            ImmutableLeafNode{name=(urn:opendaylight:controller:sal:dom:store:test?revision=2014-03-13)leaf-b, \
            body=two}]}, ImmutableMapEntryNode{name=(urn:opendaylight:controller:sal:dom:store:test?revision=\
            2014-03-13)list-b[{(urn:opendaylight:controller:sal:dom:store:test?revision=2014-03-13)leaf-b=one}], body=[\
            ImmutableLeafNode{name=(urn:opendaylight:controller:sal:dom:store:test?revision=2014-03-13)leaf-b, \
            body=one}]}]}}]}, ImmutableMapEntryNode{name=(urn:opendaylight:controller:sal:dom:store:test?revision=\
            2014-03-13)list-a[{(urn:opendaylight:controller:sal:dom:store:test?revision=2014-03-13)leaf-a=foo}], body=[\
            ImmutableLeafNode{name=(urn:opendaylight:controller:sal:dom:store:test?revision=2014-03-13)leaf-a, body=foo\
            }]}]}}]}""", structure.toString());
    }

    @Test
    void equalityWorks() {
        final var structure = newMapNodeStructure();
        new EqualsTester().addEqualityGroup(structure, newMapNodeStructure()).testEquals();

        doReturn(ROOT_QNAME).when(mockStructure).name();
        doReturn(1).when(mockStructure).size();
        doReturn(structure.body().iterator().next()).when(mockStructure).childByArg(new NodeIdentifier(LIST_A_QNAME));
        // inverse to reduce the need for mocking
        assertEquals(structure, mockStructure);
    }

    @Test
    void withoutChildRemovesKnown() {
        final var mapNode = createMapNode();
        final var structure = ImmutableNodes.newStructureBuilder(ROOT_QNAME)
            .withChild(mapNode)
            .withoutChild(mapNode.name())
            .build();
        assertEquals(0, structure.size());
    }

    @Test
    void withoutChildIgnoresUnknown() {
        final var mapNode = createMapNode();
        assertEquals(newMapNodeStructure(), ImmutableNodes.newStructureBuilder(ROOT_QNAME)
            .withChild(mapNode)
            .withoutChild(new NodeIdentifier(ANY_DATA_QNAME))
            .build());
    }

    @Test
    void childByArgWorks() {
        final var structure = newMapNodeStructure();
        assertEquals(createMapNode(), structure.childByArg(new NodeIdentifier(LIST_A_QNAME)));
        assertNull(structure.childByArg(new NodeIdentifier(ROOT_QNAME)));
    }

    @Test
    void mapNodePrettyTreePrintsTree() {
        assertEquals("""
            normalizedStructure (urn:opendaylight:controller:sal:dom:store:test@2014-03-13)root = {
                systemMapNode list-a = {
                    mapEntryNode list-a = {
                        leafNode leaf-a = "bar"
                        systemMapNode list-b = {
                            mapEntryNode list-b = {
                                leafNode leaf-b = "two"
                            }
                            mapEntryNode list-b = {
                                leafNode leaf-b = "one"
                            }
                        }
                    }
                    mapEntryNode list-a = {
                        leafNode leaf-a = "foo"
                    }
                }
            }""", newMapNodeStructure().prettyTree().get());
    }

    private static NormalizedStructure newMapNodeStructure() {
        return ImmutableNodes.newStructureBuilder(ROOT_QNAME).withChild(createMapNode()).build();
    }
}
