/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.model.export;

import static java.util.Objects.requireNonNull;

import java.io.Reader;
import java.io.StringReader;
import org.eclipse.jdt.annotation.NonNullByDefault;
import org.eclipse.jdt.annotation.Nullable;
import org.opendaylight.yangtools.yang.model.api.source.SourceIdentifier;
import org.opendaylight.yangtools.yang.model.api.source.YangTextSource;

@NonNullByDefault
final class ExportedYangTextSource extends YangTextSource {
    private final SourceIdentifier sourceId;
    private final YangTextSnippet snippet;

    ExportedYangTextSource(final SourceIdentifier sourceId, final YangTextSnippet snippet) {
        this.sourceId = requireNonNull(sourceId);
        this.snippet = requireNonNull(snippet);
    }

    @Override
    public SourceIdentifier sourceId() {
        return sourceId;
    }

    @Override
    public @Nullable String symbolicName() {
        return null;
    }

    @Override
    public Reader openStream() {
        // FIXME: improve this by implementing a Reader which funnels from Iterator<String>
        return new StringReader(snippet.toString());
    }
}
