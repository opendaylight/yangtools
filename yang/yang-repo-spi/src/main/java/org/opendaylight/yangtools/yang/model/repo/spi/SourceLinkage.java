/*
 * Copyright (c) 2014 Cisco Systems, Inc. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.model.repo.spi;

import static java.util.Objects.requireNonNull;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMultimap;
import java.util.Map;
import org.opendaylight.yangtools.yang.model.api.source.SourceDependency;
import org.opendaylight.yangtools.yang.model.api.source.SourceIdentifier;
import org.opendaylight.yangtools.yang.parser.api.ImportResolutionMode;

/**
 * The result of a single resolution attempt. Given a set of schema source identifiers and their corresponding
 * dependency information, the {@link #of(ImportResolutionMode, Map)} method creates a view of how consistent
 * the dependencies are. In particular, this detects whether any import/include/belongs-to statements are unsatisfied.
 */
// FIXME: improve this class to track and expose how wildcard imports were resolved.
//        That information will allow us to track "damage" to dependency resolution
//        as new models are added to a schema context.
final class SourceLinkage {
    private final ImmutableList<SourceIdentifier> resolvedSources;
    private final ImmutableList<SourceIdentifier> unresolvedSources;
    private final ImmutableMultimap<SourceIdentifier, SourceDependency> unsatisfiedImports;

    SourceLinkage(final ImmutableList<SourceIdentifier> resolvedSources,
            final ImmutableList<SourceIdentifier> unresolvedSources,
            final ImmutableMultimap<SourceIdentifier, SourceDependency> unsatisfiedImports) {
        this.resolvedSources = requireNonNull(resolvedSources);
        this.unresolvedSources = requireNonNull(unresolvedSources);
        this.unsatisfiedImports = requireNonNull(unsatisfiedImports);
    }

    /**
     * {@return collection of sources which have been resolved}
     */
    ImmutableList<SourceIdentifier> resolvedSources() {
        return resolvedSources;
    }

    /**
     * {@return core collection of sources which have not been resolved due to missing dependencies}
     */
    ImmutableList<SourceIdentifier> unresolvedSources() {
        return unresolvedSources;
    }

    /**
     * Detailed information about which imports were missing. The key in the map is the source identifier of module
     * which was issuing an import, the values are imports which were unsatisfied.
     *
     * <p>Note that this map contains only imports which are missing from the reactor, not transitive failures.
     * Examples:
     * <ul>
     *   <li>if A imports B, B imports C, and both A and B are in the reactor, only {@code B->C} will be reported</li>
     *   <li>if A imports B and C, B imports C, and both A and B are in the reactor, {@code A->C} and {@code B->C} will
     *       be reported</li>
     * </ul>
     */
    ImmutableMultimap<SourceIdentifier, SourceDependency> unsatisfiedImports() {
        return unsatisfiedImports;
    }
}
