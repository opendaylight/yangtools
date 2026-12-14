/*
 * Copyright (c) 2017 Pantheon Technologies, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.model.api.stmt;

import org.eclipse.jdt.annotation.NonNull;
import org.opendaylight.yangtools.yang.common.QName;
import org.opendaylight.yangtools.yang.model.api.LeafSchemaNode;
import org.opendaylight.yangtools.yang.model.api.meta.DataSchemaCompat;
import org.opendaylight.yangtools.yang.model.api.meta.EffectiveDataNode.InSchemaTree;
import org.opendaylight.yangtools.yang.model.api.meta.StatementDefinition;
import org.opendaylight.yangtools.yang.model.api.meta.TypeDefinitionCompat;

/**
 * Effective representation of a {@code leaf} statement.
 */
public non-sealed interface LeafEffectiveStatement extends InSchemaTree<@NonNull LeafStatement>,
        DescriptionEffectiveStatement.OptionalIn<QName, @NonNull LeafStatement>,
        ReferenceEffectiveStatement.OptionalIn<QName, @NonNull LeafStatement>,
        TypeEffectiveStatement.MandatoryIn<QName, @NonNull LeafStatement>,
        UnitsEffectiveStatement.OptionalIn<QName, @NonNull LeafStatement>,
        DataSchemaCompat<QName, @NonNull LeafStatement>,
        TypeDefinitionCompat.WithQNameArgument<@NonNull LeafStatement> {
    @Override
    default StatementDefinition<QName, @NonNull LeafStatement, ?> statementDefinition() {
        return LeafStatement.DEF;
    }

    @Override
    LeafSchemaNode toDataSchemaNode();
}
