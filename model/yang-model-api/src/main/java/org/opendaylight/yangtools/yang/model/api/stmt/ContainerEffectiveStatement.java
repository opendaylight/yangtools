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
import org.opendaylight.yangtools.yang.model.api.ContainerSchemaNode;
import org.opendaylight.yangtools.yang.model.api.meta.DataCompat;
import org.opendaylight.yangtools.yang.model.api.meta.EffectiveDataNode.InSchemaTree;
import org.opendaylight.yangtools.yang.model.api.meta.StatementDefinition;

/**
 * Effective representation of a {@code container} statement.
 */
public non-sealed interface ContainerEffectiveStatement extends InSchemaTree<@NonNull ContainerStatement>,
        DataTreeAwareEffectiveStatement<QName, @NonNull ContainerStatement>,
        DescriptionEffectiveStatement.OptionalIn<QName, @NonNull ContainerStatement>,
        PresenceEffectiveStatement.OptionalIn<QName, @NonNull ContainerStatement>,
        ReferenceEffectiveStatement.OptionalIn<QName, @NonNull ContainerStatement>,
        TypedefEffectiveStatement.MultipleIn<QName, @NonNull ContainerStatement>,
        DataCompat<QName, @NonNull ContainerStatement> {
    @Override
    default StatementDefinition<QName, @NonNull ContainerStatement, ?> statementDefinition() {
        return ContainerStatement.DEF;
    }

    @Override
    ContainerSchemaNode toDataNodeContainer();

    @Override
    ContainerSchemaNode toDataSchemaNode();
}
