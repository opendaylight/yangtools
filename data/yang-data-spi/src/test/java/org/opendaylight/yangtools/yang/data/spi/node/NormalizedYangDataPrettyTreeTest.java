/*
 * Copyright (c) 2026 PANTHEON.tech s.r.o. All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.data.spi.node;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.opendaylight.yangtools.yang.common.YangDataName;

class NormalizedYangDataPrettyTreeTest extends AbstractPrettyTreeTest {
    @Test
    void testMapNodePrettyTree() {
        final var yangData = ImmutableNodes.newYangDataBuilder(new YangDataName(ROOT_QNAME.getModule(), "yang data"))
            .setChild(createMapNode())
            .build();

        assertEquals("""
            normalizedYangData (urn:opendaylight:controller:sal:dom:store:test@2014-03-13)yang data = {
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
            }""", yangData.prettyTree().get());
    }
}
