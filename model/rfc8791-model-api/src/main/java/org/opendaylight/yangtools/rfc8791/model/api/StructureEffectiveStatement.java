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
import org.opendaylight.yangtools.yang.model.api.meta.DataContainerCompat;
import org.opendaylight.yangtools.yang.model.api.meta.EffectiveDataNode;
import org.opendaylight.yangtools.yang.model.api.meta.StatementDefinition;
import org.opendaylight.yangtools.yang.model.api.stmt.DataTreeAwareEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.DescriptionEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.ReferenceEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.TypedefEffectiveStatement;

/**
 * Effective representation of a {@code sx:structure} statement.
 *
 * @since 14.0.21
 */
public interface StructureEffectiveStatement
    extends EffectiveDataNode.NonSchemaTree<AugmentStructureArgument, @NonNull StructureStatement>,
            DataTreeAwareEffectiveStatement<QName, @NonNull StructureStatement>,
            DescriptionEffectiveStatement.OptionalIn<QName, @NonNull StructureStatement>,
            ReferenceEffectiveStatement.OptionalIn<QName, @NonNull StructureStatement>,
            TypedefEffectiveStatement.MultipleIn<QName, @NonNull StructureStatement>,
            DataContainerCompat<QName, @NonNull StructureStatement> {
    @Override
    default Class<@NonNull AugmentStructureArgument> pathClass() {
        return AugmentStructureArgument.class;
    }

    @Override
    default StatementDefinition<QName, @NonNull StructureStatement, ?> statementDefinition() {
        return StructureStatement.DEF;
    }
}
