/*
 * Copyright (c) 2017 Pantheon Technologies, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.model.api.stmt;

import com.google.common.annotations.Beta;
import java.util.Collection;
import java.util.Optional;
import org.eclipse.jdt.annotation.NonNull;
import org.eclipse.jdt.annotation.NonNullByDefault;
import org.eclipse.jdt.annotation.Nullable;
import org.opendaylight.yangtools.yang.common.Revision;
import org.opendaylight.yangtools.yang.model.api.meta.DeclaredStatement;
import org.opendaylight.yangtools.yang.model.api.meta.EffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.meta.StatementDefinition;

/**
 * Effective representation of a {@code revision} statement.
 */
public interface RevisionEffectiveStatement
        extends DescriptionEffectiveStatement.OptionalIn<Revision, @NonNull RevisionStatement>,
                ReferenceEffectiveStatement.OptionalIn<Revision, @NonNull RevisionStatement> {
    /**
     * An {@link EffectiveStatement} that is a parent of multiple {@link RevisionEffectiveStatement}s.
     *
     * @param <A> Argument type
     * @param <D> Class representing declared version of this statement.
     * @since 16.2.0
     */
    @Beta
    interface MultipleIn<A, D extends DeclaredStatement<A>> extends EffectiveStatement<A, D> {
        /**
         * {@return all {@code RevisionEffectiveStatement} substatements}
         */
        default @NonNull Collection<? extends @NonNull RevisionEffectiveStatement> revisionStatements() {
            return filterEffectiveStatements(RevisionEffectiveStatement.class);
        }

        /**
         * {@return the newest {@code RevisionEffectiveStatement}}
         */
        default @Nullable RevisionEffectiveStatement newestRevisionStatement() {
            return findNewestRevisionStatement().orElse(null);
        }

        /**
         * {@return the newest {@code RevisionEffectiveStatement}, or empty if not present}
         */
        @NonNullByDefault
        default Optional<RevisionEffectiveStatement> findNewestRevisionStatement() {
            return streamEffectiveSubstatements(RevisionEffectiveStatement.class)
                .sorted((left, right) -> Revision.compare(right.argument(), left.argument()))
                .findFirst();
        }
    }

    @Override
    default StatementDefinition<Revision, @NonNull RevisionStatement, ?> statementDefinition() {
        return RevisionStatement.DEF;
    }
}
