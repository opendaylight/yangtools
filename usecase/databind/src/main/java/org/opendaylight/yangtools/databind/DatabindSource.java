/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.databind;

import java.util.List;
import org.eclipse.jdt.annotation.NonNullByDefault;
import org.opendaylight.yangtools.yang.model.api.source.YangTextSource;
import org.opendaylight.yangtools.yang.model.api.source.YinTextSource;
import org.opendaylight.yangtools.yang.model.api.stmt.ModuleEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.RootEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.SubmoduleEffectiveStatement;
import org.opendaylight.yangtools.yang.model.export.DeclaredStatementFormatter;
import org.opendaylight.yangtools.yang.model.export.YinExportUtils;

/**
 * A projection of a file participating in a {@link DatabindContext}.
 *
 * @since 16.2.0
 */
@NonNullByDefault
public sealed interface DatabindSource {
    /**
     * A {@link DatabindSource} corresponding to a {@code module}.
     */
    sealed interface OfModule extends DatabindSource permits DatabindModule {
        @Override
        ModuleEffectiveStatement statement();

        /**
         * {@return databind sources for all subcmodules belonging to this module}
         */
        List<OfSubmodule> submodules();
    }

    /**
     * A {@link DatabindSource} corresponding to a {@code submodule}.
     */
    sealed interface OfSubmodule extends DatabindSource permits DatabindSubmodule {
        @Override
        SubmoduleEffectiveStatement statement();
    }

    /**
     * {@return the file's root effective statement}
     */
    RootEffectiveStatement<?> statement();

    /**
     * {@return a {@link YangTextSource} containing all semantically-significant statements}
     *
     * @see DeclaredStatementFormatter
     */
    YangTextSource asYangTextSource();

    /**
     * {@return a {@link YinTextSource} containing all semantically-significant statements}
     *
     * @see YinExportUtils
     */
    YinTextSource asYinTextSource();
}
