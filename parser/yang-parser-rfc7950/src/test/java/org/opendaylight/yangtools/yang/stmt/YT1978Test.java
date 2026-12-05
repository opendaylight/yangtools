/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.stmt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.opendaylight.yangtools.yang.parser.rfc7950.reactor.YangAssertions.assertEffectiveModel;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.junit.jupiter.api.Test;
import org.opendaylight.yangtools.yang.common.QName;
import org.opendaylight.yangtools.yang.common.RevisionUnion;

@NonNullByDefault
class YT1978Test {
    private static final QName FOO = QName.create("foo", "3456-11-11", "foo");
    private static final QName BAR = QName.create("foo", "bar");
    // FIXME: should be 5678-11-11
    private static final QName BAZ = QName.create("foo", "4567-08-08", "baz");

    @Test
    void submoduleReportsNewestRevision() {
        final var modelContext = assertEffectiveModel("""
            module foo {
              yang-version 1;
              namespace foo;
              prefix foo;

              revision 2345-08-08;
              revision 3456-11-11;

              include bar;
              include baz { revision-date 5678-11-11; }
            }""", """
            submodule bar {
              belongs-to foo { prefix foo; }
              yang-version 1;
            }""", """
            submodule baz {
              belongs-to foo { prefix foo; }
              yang-version 1;

              revision 4567-08-08;
              revision 5678-11-11;

              include bar;
            }""");

        final var foo = assertThat(modelContext.findModuleStatements("foo")).hasSize(1).element(0).actual();
        assertEquals(FOO.unbind(), foo.argument());
        assertEquals(FOO.getModule(), foo.localQNameModule());
        final var fooRev = foo.newestRevisionStatement();
        assertNotNull(fooRev);
        assertEquals(FOO.getModule().revision(), fooRev.argument());
        assertEquals(FOO.getModule().revisionUnion(), foo.effectiveRevision());
        final var fooLegacy = foo.toDataNodeContainer();
        assertEquals(FOO.getLocalName(), fooLegacy.getName());
        assertEquals(FOO.getModule(), fooLegacy.getQNameModule());

        final var barAndBaz = assertThat(foo.submodules()).hasSize(2);
        final var bar = barAndBaz.element(0).actual();
        assertEquals(BAR.unbind(), bar.argument());
        assertNull(bar.newestRevisionStatement());
        assertEquals(BAR.getModule().revisionUnion(), bar.effectiveRevision());
        final var barLegacy = bar.toDataNodeContainer();
        assertEquals(BAR.getLocalName(), barLegacy.getName());
        assertEquals(BAR.getModule(), barLegacy.getQNameModule());

        final var baz = barAndBaz.element(1).actual();
        assertEquals(BAZ.unbind(), baz.argument());
        final var bazRev = baz.newestRevisionStatement();
        assertNotNull(bazRev);
        assertEquals(RevisionUnion.of("5678-11-11"), bazRev.argument());
        assertEquals(RevisionUnion.of("5678-11-11"), baz.effectiveRevision());
        final var bazLegacy = baz.toDataNodeContainer();
        assertEquals(BAZ.getLocalName(), bazLegacy.getName());
        assertEquals(BAZ.getModule(), bazLegacy.getQNameModule());
    }
}
