/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.model.api.meta;

import com.google.common.annotations.Beta;
import org.eclipse.jdt.annotation.NonNull;
import org.eclipse.jdt.annotation.NonNullByDefault;
import org.opendaylight.yangtools.yang.common.QName;
import org.opendaylight.yangtools.yang.model.api.stmt.AnydataStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.AnyxmlStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.ContainerStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.DataDefinitionStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.LeafListStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.LeafStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.ListStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.SchemaNodeIdentifier.Absolute;

/**
 * A {@link DeclaredStatement} representing a {@code data node}, as defined in RFC7950, or a statement that is an
 * equivalent participant in terms of {@code data tree} addressing.
 *
 * <p>{@link DeclaredDataNode.InSchemaTree} represents the set defined in RFC7950, which operates on
 * {@code schema tree}.
 *
 * @param <P> the {@link DataNodePath} type capable of addressing this data node
 * @since 16.2.0
 */
@Beta
public sealed interface DeclaredDataNode<P extends DataNodePath<P>> extends DeclaredStatement<QName> {
    /**
     * A {@link DeclaredDataNode} that is part of the {@code schema tree}. These are well-known
     * {@link DataDefinitionStatement}s.
     */
    sealed interface InSchemaTree extends DeclaredDataNode<Absolute>, DataDefinitionStatement
        permits AnydataStatement, AnyxmlStatement, ContainerStatement, LeafListStatement, LeafStatement, ListStatement {
        @Override
        default Class<@NonNull Absolute> pathClass() {
            return Absolute.class;
        }
    }

    /**
     * A {@link DeclaredDataNode} that is not part of the {@code schema tree}.
     */
    non-sealed interface NonSchemaTree<P extends DataNodePath<P>> extends DeclaredDataNode<P> {
        // nothing else
    }

    /**
     * {@return the {@link DataNodePath} type}
     */
    @NonNullByDefault
    Class<P> pathClass();
}
