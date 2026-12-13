/*
 * Copyright (c) 2016 Cisco Systems, Inc. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.model.api.stmt;

import org.eclipse.jdt.annotation.NonNull;
import org.opendaylight.yangtools.yang.common.QName;
import org.opendaylight.yangtools.yang.common.YangConstants;
import org.opendaylight.yangtools.yang.model.api.meta.DeclaredDataNode;
import org.opendaylight.yangtools.yang.model.api.meta.StatementDefinition;

/**
 * The "anydata" statement defines an interior node in the schema tree. It takes one argument, which is an identifier,
 * followed by a block of substatements that holds detailed anydata information.
 *
 * <p>The "anydata" statement is used to represent an unknown set of nodes that can be modeled with YANG, except anyxml,
 * but for which the data model is not known at module design time.  It is possible, though not required, for the data
 * model for anydata content to become known through protocol signaling or other means that are outside the scope
 * of this document.
 */
public non-sealed interface AnydataStatement extends DeclaredDataNode.InSchemaTree, ConfigStatement.OptionalIn<QName>,
        MandatoryStatement.OptionalIn<QName>, MustStatement.MultipleIn<QName> {
    /**
     * The definition of {@code anydata} statement.
     *
     * @since 15.0.0
     */
    @NonNull StatementDefinition<QName, @NonNull AnydataStatement, @NonNull AnydataEffectiveStatement> DEF =
        StatementDefinition.of(AnydataStatement.class, AnydataEffectiveStatement.class,
            YangConstants.RFC6020_YIN_MODULE, "anydata", YangArgumentDefinitions.NAME_AS_QNAME);

    @Override
    default StatementDefinition<QName, ?, ?> statementDefinition() {
        return DEF;
    }
}
