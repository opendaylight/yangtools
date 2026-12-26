/*
 * Copyright (c) 2014 Cisco Systems, Inc. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.model.repo.spi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.google.common.collect.ImmutableMultimap;
import java.util.HashMap;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.opendaylight.yangtools.yang.common.UnresolvedQName.Unqualified;
import org.opendaylight.yangtools.yang.model.api.source.SourceDependency.BelongsTo;
import org.opendaylight.yangtools.yang.model.api.source.SourceIdentifier;
import org.opendaylight.yangtools.yang.model.spi.source.SourceInfo;
import org.opendaylight.yangtools.yang.model.spi.source.URLYangTextSource;
import org.opendaylight.yangtools.yang.model.spi.source.YangTextToIRSourceTransformer;
import org.opendaylight.yangtools.yang.source.ir.dagger.YangIRSourceModule;

class DependencyResolverTest {
    private static final YangTextToIRSourceTransformer TEXT_TO_IR = YangIRSourceModule.provideTextToIR();

    @Test
    void testModulesWithoutRevisionAndImport() throws Exception {
        final var resolved = resolveResources("/no-revision/imported.yang", "/no-revision/imported@2012-12-12.yang",
            "/no-revision/top@2012-10-10.yang");
        assertThat(resolved.resolvedSources()).containsExactlyInAnyOrder(
            new SourceIdentifier("top", "2012-10-10"),
            new SourceIdentifier("imported"),
            new SourceIdentifier("imported", "2012-12-12"));
        assertEquals(List.of(), resolved.unresolvedSources());
        assertEquals(ImmutableMultimap.of(), resolved.unsatisfiedImports());
    }

    @Test
    void testSubmoduleNoModule() throws Exception {
        // Subfoo does not have parent in reactor
        final var resolved = resolveResources("/dep/subfoo.yang", "/dep/bar.yang", "/dep/baz.yang");
        assertThat(resolved.resolvedSources()).containsExactlyInAnyOrder(
            new SourceIdentifier("bar", "2013-07-03"),
            new SourceIdentifier("baz", "2013-02-27"));
        assertThat(resolved.unresolvedSources()).containsExactlyInAnyOrder(
            new SourceIdentifier("subfoo", "2013-02-27"));

        final var unsatisfied = resolved.unsatisfiedImports();
        assertEquals(1, unsatisfied.size());

        assertThat(unsatisfied.get(new SourceIdentifier("subfoo", "2013-02-27")))
            .hasSize(1)
            .first().satisfies(item -> {
                final var belongsTo = assertInstanceOf(BelongsTo.class, item);
                assertEquals(Unqualified.of("foo"), belongsTo.name());
                assertEquals(Unqualified.of("f"), belongsTo.prefix());
                final var sourceRef = belongsTo.sourceRef();
                assertNotNull(sourceRef);
                assertEquals("subfoo:4:5", sourceRef.toString());
            });
    }

    @Test
    void testSubmodule() throws Exception {
        final var resolved = resolveResources("/dep/subfoo.yang", "/dep/foo.yang", "/dep/bar.yang", "/dep/baz.yang");
        assertThat(resolved.resolvedSources()).containsExactlyInAnyOrder(
            new SourceIdentifier("bar", "2013-07-03"),
            new SourceIdentifier("baz", "2013-02-27"),
            new SourceIdentifier("foo", "2013-02-27"),
            new SourceIdentifier("subfoo", "2013-02-27"));
        assertEquals(List.of(), resolved.unresolvedSources());
        assertEquals(ImmutableMultimap.of(), resolved.unsatisfiedImports());
    }

    private static SourceLinkage resolveResources(final String... resourceNames) throws Exception {
        final var map = new HashMap<SourceIdentifier, SourceInfo>();
        for (var resourceName : resourceNames) {
            final var info = TEXT_TO_IR.transformSource(
                new URLYangTextSource(DependencyResolverTest.class.getResource(resourceName)))
                .extractSourceInfo();
            map.put(info.sourceId(), info);
        }
        return RevisionSourceLinker.INSTANCE.link(map);
    }
}
