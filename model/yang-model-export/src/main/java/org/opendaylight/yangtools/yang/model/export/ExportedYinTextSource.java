/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.model.export;

import static java.util.Objects.requireNonNull;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import javax.xml.stream.XMLStreamException;
import org.eclipse.jdt.annotation.NonNullByDefault;
import org.eclipse.jdt.annotation.Nullable;
import org.opendaylight.yangtools.yang.model.api.source.SourceIdentifier;
import org.opendaylight.yangtools.yang.model.api.source.YinTextSource;
import org.opendaylight.yangtools.yang.model.api.stmt.RootEffectiveStatement;

@NonNullByDefault
final class ExportedYinTextSource extends YinTextSource {
    @FunctionalInterface
    interface BodyStream {

        void writeTo(OutputStream out) throws XMLStreamException;
    }

    private final SourceIdentifier sourceId;
    private final BodyStream bodyStream;

    ExportedYinTextSource(final RootEffectiveStatement<?> stmt, final BodyStream bodyStream) {
        sourceId = new SourceIdentifier(stmt);
        this.bodyStream = requireNonNull(bodyStream);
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
    public InputStream openStream() throws IOException {
        // FIXME: do not emit the entire stream at once
        final var bos = new ByteArrayOutputStream();
        try {
            bodyStream.writeTo(bos);
        } catch (XMLStreamException e) {
            throw new IOException("Failed to export source", e);
        }
        return new ByteArrayInputStream(bos.toByteArray());
    }
}
