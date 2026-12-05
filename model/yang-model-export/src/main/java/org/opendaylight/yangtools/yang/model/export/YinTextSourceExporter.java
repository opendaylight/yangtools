/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.model.export;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.opendaylight.yangtools.yang.model.api.source.YinTextSource;
import org.opendaylight.yangtools.yang.model.api.stmt.ModuleEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.SubmoduleEffectiveStatement;

@NonNullByDefault
final class YinTextSourceExporter extends SourceExporter<YinTextSource> {

    static final YinTextSourceExporter INSTANCE = new YinTextSourceExporter();

    private YinTextSourceExporter() {
        super(YinTextSource.class);
    }

    @Override
    public ExportedYinTextSource exportModule(final ModuleEffectiveStatement module) {
        return new ExportedYinTextSource(module, out -> YinExportUtils.writeModuleAsYinText(module, out));
    }

    @Override
    public ExportedYinTextSource exportSubmodule(final SubmoduleEffectiveStatement submodule,
            final ModuleEffectiveStatement parent) {
        return new ExportedYinTextSource(submodule,
            out -> YinExportUtils.writeSubmoduleAsYinText(parent, submodule, out));
    }
}
