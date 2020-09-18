/*
 * Copyright (c) 2025 PANTHEON.tech, s.r.o. and others. All rights reserved.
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

import java.util.Optional;
import org.eclipse.jdt.annotation.NonNull;
import org.junit.jupiter.api.Test;
import org.opendaylight.yangtools.rfc8791.model.api.StructureEffectiveStatement;
import org.opendaylight.yangtools.yang.common.QName;
import org.opendaylight.yangtools.yang.common.QNameModule;
import org.opendaylight.yangtools.yang.model.api.ContainerSchemaNode;

class YangStructureExtensionTest {
    private static final QNameModule EXAMPLE_MODULE_FOO = QNameModule.of("foo");
    private static final QName EXAMPLE_FOO_DATA = QName.create(EXAMPLE_MODULE_FOO, "foo-data");

    private static final @NonNull String FOO_SOURCE = """
        module foo {
          yang-version 1.1;
          namespace foo;
          prefix foo;

          import ietf-yang-structure-ext { prefix sx; }

          sx:structure foo-data {
            container foo-con {
              config false;
            }
          }
        }""";

    @Test
    void testConfigStatementBeingIgnoredInStructure() {
        final var modelContext = assertEffectiveModel(FOO_SOURCE);

        final var foo = modelContext.findModuleStatement(EXAMPLE_MODULE_FOO).orElseThrow();
        final var structureNode = foo.findFirstEffectiveSubstatement(StructureEffectiveStatement.class).orElseThrow();
        assertEquals(EXAMPLE_FOO_DATA, structureNode.argument());

        final var fooCont = assertInstanceOf(ContainerSchemaNode.class,
            structureNode.toDataNodeContainer().dataChildByName(QName.create(EXAMPLE_MODULE_FOO,"foo-con")));
        assertNotNull(fooCont);
        assertEquals(Optional.empty(), fooCont.effectiveConfig());
    }
}
