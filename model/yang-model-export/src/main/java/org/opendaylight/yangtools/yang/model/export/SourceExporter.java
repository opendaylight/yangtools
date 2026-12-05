/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.model.export;

import static java.util.Objects.requireNonNull;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.opendaylight.yangtools.yang.model.api.source.SourceRepresentation;
import org.opendaylight.yangtools.yang.model.api.source.YangTextSource;
import org.opendaylight.yangtools.yang.model.api.source.YinTextSource;
import org.opendaylight.yangtools.yang.model.api.stmt.ModuleEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.SubmoduleEffectiveStatement;


/**
 * An entity capable of exporting semantically-significant parts of a {@code module} or a {@code submodule} into the
 * corresponding SourceRepresentation.
 *
 * @since 16.2.0
 */
@NonNullByDefault
public abstract sealed class SourceExporter<S extends SourceRepresentation>
        permits YangTextSourceExporter, YinTextSourceExporter {
    private final Class<S> representation;

    SourceExporter(final Class<S> representation) {
        this.representation = requireNonNull(representation);
    }

    /**
     * {@return a {@link SourceExporter} producing {@link YangTextSource}s}
     */
    public static SourceExporter<YangTextSource> toYangText() {
        return YangTextSourceExporter.INSTANCE;
    }

    /**
     * {@return a {@link SourceExporter} producing {@link YinTextSource}s}
     */
    public static SourceExporter<YinTextSource> toYinText() {
        return YinTextSourceExporter.INSTANCE;
    }

    /**
     * {@return the {@code SourceRepresentation} produced by this exporter}
     */
    public final Class<S> representation() {
        return representation;
    }

    public abstract S exportModule(ModuleEffectiveStatement module);

    public abstract S exportSubmodule(SubmoduleEffectiveStatement submodule, ModuleEffectiveStatement parent);

    @Override
    public final String toString() {
        return getClass().getSimpleName();
    }
}
