/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others. All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.rfc8791.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.opendaylight.yangtools.rfc8791.testlib.Assertions.assertEffectiveModel;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.opendaylight.yangtools.rfc8791.model.api.StructureEffectiveStatement;
import org.opendaylight.yangtools.yang.common.QName;
import org.opendaylight.yangtools.yang.model.api.ContainerSchemaNode;

/**
 * Various tests around {@code sx:structure} interplay with YANG.
 */
class StructureTest {
    private static final QName FOO_SX = QName.create("foo", "foo-sx");

    @Test
    void configStatementIsIgnored() {
        final var modelContext = assertEffectiveModel("""
            module foo {
              namespace foo;
              prefix foo;

              import ietf-yang-structure-ext { prefix sx; }

              sx:structure foo-sx {
                container foo-cont {
                  config false;
                }
              }
            }""");

        final var foo = modelContext.lookupModule(FOO_SX.getModule());
        assertNotNull(foo);
        final var structureNode = foo.findFirstEffectiveSubstatement(StructureEffectiveStatement.class).orElseThrow();
        assertEquals(FOO_SX, structureNode.argument());

        final var fooCont = assertInstanceOf(ContainerSchemaNode.class,
            structureNode.toDataNodeContainer().dataChildByName(QName.create(FOO_SX, "foo-cont")));
        assertNotNull(fooCont);
        assertEquals(Optional.empty(), fooCont.effectiveConfig());
        assertEquals(List.of(), fooCont.asEffectiveStatement().effectiveSubstatements());
    }
}
