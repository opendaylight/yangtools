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
import org.opendaylight.yangtools.yang.model.api.AnyxmlSchemaNode;
import org.opendaylight.yangtools.yang.model.api.meta.DataSchemaCompat;
import org.opendaylight.yangtools.yang.model.api.meta.EffectiveDataNode.InSchemaTree;
import org.opendaylight.yangtools.yang.model.api.meta.StatementDefinition;

/**
 * Effective representation of a {@code anyxml} statement.
 */
public non-sealed interface AnyxmlEffectiveStatement extends InSchemaTree<@NonNull AnyxmlStatement>,
        DescriptionEffectiveStatement.OptionalIn<QName, @NonNull AnyxmlStatement>,
        ReferenceEffectiveStatement.OptionalIn<QName, @NonNull AnyxmlStatement>,
        DataSchemaCompat<QName, @NonNull AnyxmlStatement> {
    @Override
    default StatementDefinition<QName, @NonNull AnyxmlStatement, ?> statementDefinition() {
        return AnyxmlStatement.DEF;
    }

    @Override
    AnyxmlSchemaNode toDataSchemaNode();
}
