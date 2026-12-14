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
import org.opendaylight.yangtools.yang.model.api.LeafListSchemaNode;
import org.opendaylight.yangtools.yang.model.api.meta.DataSchemaCompat;
import org.opendaylight.yangtools.yang.model.api.meta.EffectiveDataNode.InSchemaTree;
import org.opendaylight.yangtools.yang.model.api.meta.EffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.meta.StatementDefinition;
import org.opendaylight.yangtools.yang.model.api.meta.TypeDefinitionCompat;

/**
 * {@link EffectiveStatement} representation of a {@code leaf-list} statement as defined by
 * <a href="https://www.rfc-editor.org/rfc/rfc7950#section-7.7">RFC7950</a>.
 */
public non-sealed interface LeafListEffectiveStatement extends InSchemaTree<@NonNull LeafListStatement>,
        DescriptionEffectiveStatement.OptionalIn<QName, @NonNull LeafListStatement>,
        MaxElementsEffectiveStatement.OptionalIn<QName, @NonNull LeafListStatement>,
        MinElementsEffectiveStatement.OptionalIn<QName, @NonNull LeafListStatement>,
        OrderedByEffectiveStatement.OptionalIn<QName, @NonNull LeafListStatement>,
        ReferenceEffectiveStatement.OptionalIn<QName, @NonNull LeafListStatement>,
        TypeEffectiveStatement.MandatoryIn<QName, @NonNull LeafListStatement>,
        UnitsEffectiveStatement.OptionalIn<QName, @NonNull LeafListStatement>,
        DataSchemaCompat<QName, @NonNull LeafListStatement>,
        TypeDefinitionCompat.WithQNameArgument<@NonNull LeafListStatement> {
    @Override
    default StatementDefinition<QName, @NonNull LeafListStatement, ?> statementDefinition() {
        return LeafListStatement.DEF;
    }

    @Override
    LeafListSchemaNode toDataSchemaNode();
}
