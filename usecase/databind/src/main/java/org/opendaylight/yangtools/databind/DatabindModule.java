/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.databind;

import static java.util.Objects.requireNonNull;

import java.util.List;
import org.eclipse.jdt.annotation.NonNullByDefault;
import org.opendaylight.yangtools.yang.model.api.Submodule;
import org.opendaylight.yangtools.yang.model.api.source.YangTextSource;
import org.opendaylight.yangtools.yang.model.api.source.YinTextSource;
import org.opendaylight.yangtools.yang.model.api.stmt.ModuleEffectiveStatement;
import org.opendaylight.yangtools.yang.model.export.SourceExporter;

@NonNullByDefault
record DatabindModule(ModuleEffectiveStatement statement) implements DatabindSource.OfModule {
    DatabindModule {
        requireNonNull(statement);
    }

    @Override
    public YangTextSource asYangTextSource() {
        return SourceExporter.toYangText().exportModule(statement);
    }

    @Override
    public YinTextSource asYinTextSource() {
        return SourceExporter.toYinText().exportModule(statement);
    }

    @Override
    public List<OfSubmodule> submodules() {
        return statement.toDataNodeContainer().getSubmodules().stream().map(this::newSubmodule).toList();
    }

    private OfSubmodule newSubmodule(final Submodule submodule) {
        return new DatabindSubmodule(statement, submodule.asEffectiveStatement());
    }
}
