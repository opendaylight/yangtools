/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.model.export;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import com.google.common.io.ByteSource;
import com.google.common.io.CharSource;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.opendaylight.yangtools.yang.model.api.source.SourceIdentifier;
import org.opendaylight.yangtools.yang.model.api.source.SourceRepresentation;
import org.opendaylight.yangtools.yang.model.api.source.TextRepresentation;
import org.opendaylight.yangtools.yang.model.api.source.YangTextSource;
import org.opendaylight.yangtools.yang.model.api.source.YinTextSource;
import org.opendaylight.yangtools.yang.model.api.stmt.ModuleEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.SubmoduleEffectiveStatement;
import org.opendaylight.yangtools.yang.test.util.YangParserTestUtils;

class SourceExporterTest {
    private static ModuleEffectiveStatement FOO;
    private static SubmoduleEffectiveStatement BAR;

    @BeforeAll
    static void beforeAll() {
        final var modelContext = YangParserTestUtils.parseYang("""
            module foo {
              namespace foo;
              prefix foo;

              include bar;
            }""", """
            submodule bar {
              belongs-to foo { prefix foo; }
            }""");
        FOO = assertThat(modelContext.getModuleStatements()).hasSize(1).values().element(0).actual();
        BAR = assertThat(FOO.submodules()).hasSize(1).element(0).actual();
    }

    @ParameterizedTest
    @MethodSource
    void exportModuleTextMatches(final SourceExporter<?> exporter,
            final Class<? extends TextRepresentation<?>> representation, final String expected) {
        final var source = exporter.exportModule(FOO);
        assertEquals(new SourceIdentifier("foo"), source.sourceId());
        assertSource(representation, source, expected);
    }

    private static Stream<Arguments> exportModuleTextMatches() {
        return Stream.of(
            arguments(SourceExporter.toYangText(), YangTextSource.class, """
                module foo {
                  namespace foo;
                  prefix foo;
                  include bar;
                }
                """),
            arguments(SourceExporter.toYinText(), YinTextSource.class, """
                <?xml version="1.0" encoding="UTF-8"?><module xmlns="urn:ietf:params:xml:ns:yang:yin:1" name="foo" \
                xmlns:foo="foo">
                    <namespace uri="foo"/>
                    <prefix value="foo"/>
                    <include module="bar"/>
                </module>
                """));
    }

    @ParameterizedTest
    @MethodSource
    void exportSubmoduleTextMatches(final SourceExporter<?> exporter,
            final Class<? extends TextRepresentation<?>> representation, final String expected) {
        final var source = exporter.exportSubmodule(BAR, FOO);
        assertEquals(new SourceIdentifier("bar"), source.sourceId());
        assertSource(representation, source, expected);
    }

    private static Stream<Arguments> exportSubmoduleTextMatches() {
        return Stream.of(
            arguments(SourceExporter.toYangText(), YangTextSource.class, """
                submodule bar {
                  belongs-to foo {
                    prefix foo;
                  }
                }
                """),
            arguments(SourceExporter.toYinText(), YinTextSource.class, """
                <?xml version="1.0" encoding="UTF-8"?><submodule xmlns="urn:ietf:params:xml:ns:yang:yin:1" name="bar" \
                xmlns:foo="foo">
                    <belongs-to module="foo">
                        <prefix value="foo"/>
                    </belongs-to>
                </submodule>
                """));
    }

    private static void assertSource(final Class<? extends TextRepresentation<?>> representation,
                final SourceRepresentation source, final String expected) {
        assertEquals(representation, source.textRepresentation());
        final var charSource = switch (assertInstanceOf(representation, source)) {
            case ByteSource bs -> bs.asCharSource(StandardCharsets.UTF_8);
            case CharSource cs -> cs;
            default -> throw new AssertionError("unexpected source " + source);
        };
        assertEquals(expected, assertDoesNotThrow(charSource::read));
    }
}
