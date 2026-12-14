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
import org.opendaylight.yangtools.yang.model.api.ListSchemaNode;
import org.opendaylight.yangtools.yang.model.api.meta.DataCompat;
import org.opendaylight.yangtools.yang.model.api.meta.EffectiveDataNode.InSchemaTree;
import org.opendaylight.yangtools.yang.model.api.meta.EffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.meta.StatementDefinition;

/**
 * {@link EffectiveStatement} representation of a {@code list} statement as defined by
 * <a href="https://www.rfc-editor.org/rfc/rfc7950#section-7.8">RFC7950</a>.
 */
public non-sealed interface ListEffectiveStatement extends InSchemaTree<@NonNull ListStatement>,
        DataTreeAwareEffectiveStatement<QName, @NonNull ListStatement>,
        DescriptionEffectiveStatement.OptionalIn<QName, @NonNull ListStatement>,
        KeyEffectiveStatement.OptionalIn<QName, @NonNull ListStatement>,
        MaxElementsEffectiveStatement.OptionalIn<QName, @NonNull ListStatement>,
        MinElementsEffectiveStatement.OptionalIn<QName, @NonNull ListStatement>,
        OrderedByEffectiveStatement.OptionalIn<QName, @NonNull ListStatement>,
        ReferenceEffectiveStatement.OptionalIn<QName, @NonNull ListStatement>,
        TypedefEffectiveStatement.MultipleIn<QName, @NonNull ListStatement>, DataCompat<QName, @NonNull ListStatement> {
    @Override
    default StatementDefinition<QName, @NonNull ListStatement, ?> statementDefinition() {
        return ListStatement.DEF;
    }

    @Override
    ListSchemaNode toDataNodeContainer();

    @Override
    ListSchemaNode toDataSchemaNode();
}
