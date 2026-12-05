/*
 * Copyright (c) 2017 Pantheon Technologies, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.model.api.stmt;

import com.google.common.base.VerifyException;
import org.eclipse.jdt.annotation.NonNull;
import org.eclipse.jdt.annotation.NonNullByDefault;
import org.opendaylight.yangtools.yang.common.RevisionUnion;
import org.opendaylight.yangtools.yang.common.UnresolvedQName.Unqualified;
import org.opendaylight.yangtools.yang.model.api.Submodule;
import org.opendaylight.yangtools.yang.model.api.meta.DataContainerCompat;
import org.opendaylight.yangtools.yang.model.api.meta.StatementDefinition;

/**
 * Representation of {@code submodule} statement.
 */
public non-sealed interface SubmoduleEffectiveStatement
    extends DataTreeAwareEffectiveStatement<Unqualified, @NonNull SubmoduleStatement>,
            RootEffectiveStatement<@NonNull SubmoduleStatement>,
            TypedefEffectiveStatement.MultipleIn<Unqualified, @NonNull SubmoduleStatement>,
            DataContainerCompat<Unqualified, @NonNull SubmoduleStatement> {
    @Override
    default StatementDefinition<Unqualified, @NonNull SubmoduleStatement, ?> statementDefinition() {
        return SubmoduleStatement.DEF;
    }

    @Override
    Submodule toDataNodeContainer();

    @Override
    @NonNullByDefault
    default RevisionUnion effectiveRevision() {
        return findNewestRevisionStatement().<RevisionUnion>map(RevisionEffectiveStatement::argument)
            .orElseGet(RevisionUnion::none);
    }

    /**
     * Return this statement's {@code belongs-to} substatement.
     *
     * @implSpec
     *      Default implementation uses {@link #findFirstEffectiveSubstatement(Class)} and throws a
     *      {@link VerifyException} if a matching substatement is not found.
     * @return A {@link BelongsToEffectiveStatement}
     */
    default @NonNull BelongsToEffectiveStatement belongsTo() {
        return DefaultMethodHelpers.verifySubstatement(this, BelongsToEffectiveStatement.class);
    }
}
