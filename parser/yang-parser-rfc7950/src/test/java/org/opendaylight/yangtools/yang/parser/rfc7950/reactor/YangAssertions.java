/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.parser.rfc7950.reactor;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import java.util.ServiceLoader;
import org.eclipse.jdt.annotation.NonNullByDefault;
import org.eclipse.jdt.annotation.Nullable;
import org.opendaylight.yangtools.yang.common.Revision;
import org.opendaylight.yangtools.yang.common.UnresolvedQName.Unqualified;
import org.opendaylight.yangtools.yang.model.api.EffectiveModelContext;
import org.opendaylight.yangtools.yang.model.api.source.SourceIdentifier;
import org.opendaylight.yangtools.yang.model.spi.source.StringYangTextSource;
import org.opendaylight.yangtools.yang.model.spi.source.YangIRSource;
import org.opendaylight.yangtools.yang.model.spi.source.YangTextToIRSourceTransformer;
import org.opendaylight.yangtools.yang.parser.stmt.reactor.CrossSourceStatementReactor.BuildAction;

/**
 * Utility assertions around parser behaviour when assembling a set of YANG text sources.
 *
 * @since 16.2.0
 */
@NonNullByDefault
public final class YangAssertions {
    private static final YangTextToIRSourceTransformer TEXT_TO_IR =
        ServiceLoader.load(YangTextToIRSourceTransformer.class).findFirst().orElseThrow();

    private YangAssertions() {
        // hidden on purpose
    }

    public static YangIRSource assertTextBody(final String body) {
        final var tmp = newSource(body, "ineffable", "method argument");
        return assertDoesNotThrow(() -> TEXT_TO_IR.transformSource(tmp));
    }

    public static YangIRSource assertTextSource(final String name, final @Nullable String revision,
            final String body) {
        final var textSource = assertTextBody(body);
        final var sourceId = textSource.sourceId();
        assertEquals(Unqualified.of(name), sourceId.name());
        if (revision != null) {
            assertEquals(Revision.of(revision), sourceId.revision());
        } else {
            assertNull(sourceId.revision());
        }
        return textSource;
    }

    public static EffectiveModelContext assertEffectiveModel(final String... yangTexts) {
        final var buildAction = newBuild(List.of(yangTexts));
        return assertDoesNotThrow(buildAction::buildEffective);
    }

    private static BuildAction newBuild(final List<String> sources) {
        final var buildAction = RFC7950Reactors.defaultReactor().newBuild(TEXT_TO_IR);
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
