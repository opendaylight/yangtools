/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.rfc8791.testlib;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

import java.util.List;
import org.eclipse.jdt.annotation.NonNullByDefault;
import org.opendaylight.yangtools.rfc8791.parser.Rfc8791ParserExtension;
import org.opendaylight.yangtools.yang.model.api.EffectiveModelContext;
import org.opendaylight.yangtools.yang.model.api.source.SourceIdentifier;
import org.opendaylight.yangtools.yang.model.api.source.YangTextSource;
import org.opendaylight.yangtools.yang.model.spi.source.StringYangTextSource;
import org.opendaylight.yangtools.yang.model.spi.source.URLYangTextSource;
import org.opendaylight.yangtools.yang.parser.api.YangParserConfiguration;
import org.opendaylight.yangtools.yang.parser.rfc7950.reactor.RFC7950Reactors;
import org.opendaylight.yangtools.yang.parser.spi.meta.InferenceException;
import org.opendaylight.yangtools.yang.parser.spi.meta.ModelProcessingPhase;
import org.opendaylight.yangtools.yang.parser.spi.meta.SomeModifiersUnresolvedException;
import org.opendaylight.yangtools.yang.parser.spi.source.SourceException;
import org.opendaylight.yangtools.yang.parser.stmt.reactor.CrossSourceStatementReactor;
import org.opendaylight.yangtools.yang.source.ir.dagger.YangIRSourceModule;

/**
 * Assertion library for RFC8791.
 */
@NonNullByDefault
public final class Assertions {
    private static final CrossSourceStatementReactor REACTOR = RFC7950Reactors.vanillaReactorBuilder()
        .addAllSupports(ModelProcessingPhase.STATEMENT_DEFINITION,
            new Rfc8791ParserExtension().configureBundle(YangParserConfiguration.DEFAULT))
        .build();
    private static final YangTextSource SX_SOURCE =
        new URLYangTextSource(Assertions.class.getResource("/ietf-yang-structure-ext@2020-06-17.yang"));

    private Assertions() {
        // hidden on purpose
    }

    public static EffectiveModelContext assertEffectiveModel(final String... yangTexts) {
        final var buildAction = newBuild(List.of(yangTexts));
        return assertDoesNotThrow(buildAction::buildEffective);
    }

    public static <X extends Exception> X assertThrows(final Class<X> expected, final String... yangTexts) {
        final var buildAction = newBuild(List.of(yangTexts));
        final var re = assertThrowsExactly(SomeModifiersUnresolvedException.class, () -> buildAction.buildEffective());
        return assertInstanceOf(expected, re.getCause());
    }

    public static InferenceException assertThrowsInference(final String... yangTexts) {
        return assertThrows(InferenceException.class, yangTexts);
    }

    public static SourceException assertThrowsSource(final String... yangTexts) {
        return assertThrows(SourceException.class, yangTexts);
    }

    public static CrossSourceStatementReactor.BuildAction.WithYang<YangTextSource> newBuild() {
        return REACTOR.newBuild(YangIRSourceModule.provideTextToIR()).addLibSource(SX_SOURCE);
    }

    public static CrossSourceStatementReactor.BuildAction.WithYang<YangTextSource> newBuild(
            final List<String> sources) {
        final var buildAction = newBuild();
        for (int i = 0; i < sources.size(); ++i) {
            final var source = newSource(sources.get(i), "test" + i, "test " + i);
            assertDoesNotThrow(() -> buildAction.addSource(source));
        }
        return buildAction;
    }

    private static StringYangTextSource newSource(final String body, final String name, final String symbolicName) {
        return new StringYangTextSource(new SourceIdentifier(name), body, symbolicName);
    }
}
