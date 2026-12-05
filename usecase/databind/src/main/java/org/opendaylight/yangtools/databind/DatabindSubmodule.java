/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.databind;

import static java.util.Objects.requireNonNull;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.opendaylight.yangtools.yang.model.api.source.YangTextSource;
import org.opendaylight.yangtools.yang.model.api.source.YinTextSource;
import org.opendaylight.yangtools.yang.model.api.stmt.ModuleEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.SubmoduleEffectiveStatement;
import org.opendaylight.yangtools.yang.model.export.SourceExporter;

@NonNullByDefault
record DatabindSubmodule(
        ModuleEffectiveStatement parent,
        SubmoduleEffectiveStatement statement) implements DatabindSource.OfSubmodule {
    DatabindSubmodule {
        requireNonNull(parent);
        requireNonNull(statement);
    }

    @Override
    public YangTextSource asYangTextSource() {
        return SourceExporter.toYangText().exportSubmodule(statement, parent);
    }

    @Override
    public YinTextSource asYinTextSource() {
        return SourceExporter.toYinText().exportSubmodule(statement, parent);
    }
}
