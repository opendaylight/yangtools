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
import org.opendaylight.yangtools.yang.model.api.stmt.AnydataEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.AnyxmlEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.ContainerEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.DataTreeEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.LeafEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.LeafListEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.ListEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.SchemaNodeIdentifier.Absolute;

/**
 * A {@link DeclaredStatement} representing a {@code data node}, as defined in RFC7950, or a statement that is an
 * equivalent participant in terms of {@code data tree} addressing.
 *
 * @param <P> the {@link DataNodePath} type capable of addressing this data node
 * @since 16.2.0
 */
@Beta
public sealed interface EffectiveDataNode<P extends DataNodePath<P>, D extends DeclaredDataNode<P>>
        extends EffectiveStatement<QName, D> {
    /**
    /**
     * Am {@link EffectiveDataNode} that is part of the {@code schema tree}. These are well-known
     * {@link DataTreeEffectiveStatement}s.
     */
    sealed interface InSchemaTree<D extends DeclaredDataNode.InSchemaTree>
        extends EffectiveDataNode<Absolute, D>, DataTreeEffectiveStatement<D>
        permits AnydataEffectiveStatement, AnyxmlEffectiveStatement, ContainerEffectiveStatement,
                LeafListEffectiveStatement, LeafEffectiveStatement, ListEffectiveStatement {
        @Override
        default Class<@NonNull Absolute> pathClass() {
            return Absolute.class;
        }
    }

    /**
     * A {@link EffectiveDataNode} that is not part of the {@code schema tree}.
     */
    non-sealed interface NonSchemaTree<P extends DataNodePath<P>, D extends DeclaredDataNode.NonSchemaTree<P>>
        extends EffectiveDataNode<P, D> {
        // nothing else
    }

    /**
     * {@return the {@link DataNodePath} type}
     */
    @NonNullByDefault
    Class<P> pathClass();
}
