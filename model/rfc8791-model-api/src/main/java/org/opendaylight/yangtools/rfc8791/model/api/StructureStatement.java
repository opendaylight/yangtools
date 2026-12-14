/*
 * Copyright (c) 2025 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.rfc8791.model.api;

import org.eclipse.jdt.annotation.NonNull;
import org.opendaylight.yangtools.yang.common.QName;
import org.opendaylight.yangtools.yang.model.api.meta.ArgumentDefinition;
import org.opendaylight.yangtools.yang.model.api.meta.DeclaredDataNode;
import org.opendaylight.yangtools.yang.model.api.meta.StatementDefinition;
import org.opendaylight.yangtools.yang.model.api.stmt.DataDefinitionStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.DescriptionStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.GroupingStatementMultipleIn;
import org.opendaylight.yangtools.yang.model.api.stmt.MustStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.ReferenceStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.StatusStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.TypedefStatement;

/**
 * Declared representation of a {@code sx:structure} statement.
 *
 * @since 14.0.21
 */
public interface StructureStatement extends DeclaredDataNode.NonSchemaTree<AugmentStructureArgument>,
        DataDefinitionStatement.MultipleIn<QName>, DescriptionStatement.OptionalIn<QName>,
        GroupingStatementMultipleIn<QName>, MustStatement.MultipleIn<QName>, ReferenceStatement.OptionalIn<QName>,
        StatusStatement.OptionalIn<QName>, TypedefStatement.MultipleIn<QName> {
    /**
     * The definition of {@code sx:structure} statement.
     */
    @NonNull StatementDefinition<QName, @NonNull StructureStatement, @NonNull StructureEffectiveStatement> DEF =
        StatementDefinition.of(StructureStatement.class, StructureEffectiveStatement.class,
            YangDataStructureConstants.RFC8791_MODULE, "structure",
            ArgumentDefinition.of(QName.class, YangDataStructureConstants.RFC8791_MODULE, "name"));

    @Override
    default Class<@NonNull AugmentStructureArgument> pathClass() {
        return AugmentStructureArgument.class;
    }

    @Override
    default StatementDefinition<QName, ?, ?> statementDefinition() {
        return DEF;
    }
}
