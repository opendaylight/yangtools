/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.rfc8791.parser;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.opendaylight.yangtools.rfc8791.testlib.Assertions.assertEffectiveModel;
import static org.opendaylight.yangtools.rfc8791.testlib.Assertions.newBuild;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.opendaylight.yangtools.rfc8791.model.api.AugmentStructureEffectiveStatement;
import org.opendaylight.yangtools.rfc8791.model.api.StructureEffectiveStatement;
import org.opendaylight.yangtools.yang.common.QName;
import org.opendaylight.yangtools.yang.model.api.stmt.CaseEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.ChoiceEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.ContainerEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.FeatureSet;
import org.opendaylight.yangtools.yang.model.api.stmt.ListEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.ModuleEffectiveStatement;

/**
 * Various tests around {@code sx:augment-structure} integration.
 */
class AugmentStructureTest {
    private static final QName FOO = QName.create("foo", "foo");

    @Test
    void augmentStructureResolves() {
        final var foo = assertFoo("""
            module foo {
              namespace foo;
              prefix foo;

              import ietf-yang-structure-ext { prefix sx; }

              sx:structure foo-sx;

              sx:augment-structure /foo-sx;
            }""");
        assertThat(foo.effectiveSubstatements()).hasSize(5);
    }

    @Test
    void augmentContainerResolves() {
        final var foo = assertFoo("""
            module foo {
              namespace foo;
              prefix foo;

              import ietf-yang-structure-ext { prefix sx; }

              sx:structure foo-sx {
                container cont;
              }

              sx:augment-structure /foo-sx/cont;
            }""");
        assertThat(foo.effectiveSubstatements()).hasSize(5);
    }

    @Test
    void augmentIncrementalResolves() {
        final var foo = assertFoo("""
            module foo {
              namespace foo;
              prefix foo;

              import ietf-yang-structure-ext { prefix sx; }

              sx:augment-structure /foo-sx/cont {
                list lst;
              }

              sx:augment-structure /foo-sx {
                container cont;
              }

              sx:structure foo-sx;
            }""");
        assertThat(foo.effectiveSubstatements()).hasSize(6);
    }

    @Test
    void augmentAcrossModulesResolves() {
        final var foo = assertFoo("""
            module foo {
              namespace foo;
              prefix foo;

              import ietf-yang-structure-ext { prefix sx; }

              sx:structure foo-sx;
            }""", """
            module bar {
              namespace bar;
              prefix bar;

              import ietf-yang-structure-ext { prefix sx; }
              import foo { prefix foo; }

              sx:augment-structure /foo:foo-sx {
                container cont;
              }
            }""", """
            module baz {
              namespace baz;
              prefix baz;

              import ietf-yang-structure-ext { prefix sx; }
              import foo { prefix foo; }
              import bar { prefix bar; }

              sx:augment-structure /foo:foo-sx/bar:cont {
                list lst;
              }
            }""");
        final var fooSx = foo.findFirstEffectiveSubstatement(StructureEffectiveStatement.class).orElseThrow();
        assertEquals(QName.create("foo", "foo-sx"), fooSx.argument());
        final var fooSxStatements = List.copyOf(assertThat(fooSx.effectiveSubstatements()).hasSize(2).actual());

        final var cont = assertInstanceOf(ContainerEffectiveStatement.class, fooSxStatements.getFirst());
        assertEquals(QName.create("bar", "cont"), cont.argument());
        final var contStatements = List.copyOf(assertThat(cont.effectiveSubstatements()).hasSize(2).actual());
        assertInstanceOf(AugmentStructureEffectiveStatement.class, contStatements.getLast());

        final var lst = assertInstanceOf(ListEffectiveStatement.class, contStatements.getFirst());
        assertEquals(QName.create("baz", "lst"), lst.argument());
        assertThat(lst.effectiveSubstatements()).isEmpty();

        final var barAug = assertInstanceOf(AugmentStructureEffectiveStatement.class, fooSxStatements.getLast());
        assertThat(barAug.effectiveSubstatements()).hasSize(1);

        final var bazAug = assertInstanceOf(AugmentStructureEffectiveStatement.class, contStatements.getLast());
        assertThat(bazAug.effectiveSubstatements()).hasSize(1);
    }

    @Test
    void augmentOfConditionalResolves() {
        final var buildAction = newBuild(List.of("""
            module foo {
              namespace foo;
              prefix foo;

              import ietf-yang-structure-ext { prefix sx; }

              feature foo-feat;

              sx:structure foo-sx {
                container cont {
                  if-feature foo-feat;
                }
              }

              sx:augment-structure /foo-sx/cont;
            }"""))
            .setSupportedFeatures(FeatureSet.of());
        final var foo = assertDoesNotThrow(buildAction::buildEffective).lookupModule(FOO.getModule());
        assertNotNull(foo);
        assertThat(foo.effectiveSubstatements()).hasSize(4);
    }

    @Test
    void augmentOfChoiceResolves() {
        final var foo = assertFoo("""
            module foo {
              namespace foo;
              prefix foo;

              import ietf-yang-structure-ext { prefix sx; }

              sx:structure foo-sx {
                choice foo-choice;
              }

              sx:augment-structure /foo-sx/foo-choice {
                container cont;
              }
            }""");
        assertThat(foo.effectiveSubstatements()).hasSize(5);
        final var fooSx = foo.findFirstEffectiveSubstatement(StructureEffectiveStatement.class).orElseThrow();
        assertEquals(QName.create(FOO, "foo-sx"), fooSx.argument());

        assertThat(fooSx.effectiveSubstatements()).hasSize(1).element(0)
            .isInstanceOfSatisfying(ChoiceEffectiveStatement.class, fooChoice -> {
                assertEquals(QName.create(FOO, "foo-choice"), fooChoice.argument());
                final var stmts = List.copyOf(assertThat(fooChoice.effectiveSubstatements()).hasSize(2).actual());
                final var contCase = assertInstanceOf(CaseEffectiveStatement.class, stmts.getFirst());
                assertEquals(QName.create(FOO, "cont"), contCase.argument());
                assertThat(contCase.effectiveSubstatements()).hasSize(1).element(0)
                    .isInstanceOf(ContainerEffectiveStatement.class);

                assertInstanceOf(AugmentStructureEffectiveStatement.class, stmts.getLast());
            });

        final var aug = foo.findFirstEffectiveSubstatement(AugmentStructureEffectiveStatement.class).orElseThrow();
        assertThat(aug.effectiveSubstatements()).hasSize(1).element(0)
            .isInstanceOfSatisfying(CaseEffectiveStatement.class, contCase -> {
                assertEquals(QName.create(FOO, "cont"), contCase.argument());
            });
    }

    private static ModuleEffectiveStatement assertFoo(final String... yangTexts) {
        final var foo = assertEffectiveModel(yangTexts).lookupModule(FOO.getModule());
        assertNotNull(foo);
        return foo;
    }
}
