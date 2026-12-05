/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.model.export;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.opendaylight.yangtools.yang.model.api.source.SourceIdentifier;
import org.opendaylight.yangtools.yang.model.api.source.YangTextSource;
import org.opendaylight.yangtools.yang.model.api.stmt.ModuleEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.SubmoduleEffectiveStatement;

@NonNullByDefault
final class YangTextSourceExporter extends SourceExporter<YangTextSource> {

    static final YangTextSourceExporter INSTANCE = new YangTextSourceExporter();

    private static final DeclaredStatementFormatter FORMATTER = DeclaredStatementFormatter.builder()
        .retainDefaultStatements()
        .build();

    private YangTextSourceExporter() {
        super(YangTextSource.class);
    }

    @Override
    public ExportedYangTextSource exportModule(final ModuleEffectiveStatement module) {
        return new ExportedYangTextSource(new SourceIdentifier(module),
            FORMATTER.toYangTextSnippet(module, module.requireDeclared()));
    }

    @Override
    public ExportedYangTextSource exportSubmodule(final SubmoduleEffectiveStatement submodule,
            final ModuleEffectiveStatement parent) {
        return new ExportedYangTextSource(new SourceIdentifier(submodule),
            FORMATTER.toYangTextSnippet(submodule, submodule.requireDeclared()));
    }
}
