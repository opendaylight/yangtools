/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.data.spi.node.impl;

import static java.util.Objects.requireNonNull;

import com.google.common.base.MoreObjects;
import java.util.Collection;
import java.util.Map;
import org.eclipse.jdt.annotation.NonNull;
import org.eclipse.jdt.annotation.Nullable;
import org.opendaylight.yangtools.yang.common.QName;
import org.opendaylight.yangtools.yang.data.api.YangInstanceIdentifier.NodeIdentifier;
import org.opendaylight.yangtools.yang.data.api.schema.DataContainerChild;
import org.opendaylight.yangtools.yang.data.api.schema.NormalizedStructure;
import org.opendaylight.yangtools.yang.data.spi.node.LazyLeafOperations;
import org.opendaylight.yangtools.yang.data.spi.node.LazyValues;

/**
 * Immutable on-heap implementation of {@link NormalizedStructure}.
 */
final class ImmutableStructure implements NormalizedStructure {
    private final @NonNull QName name;
    private final Map<NodeIdentifier, Object> children;

    ImmutableStructure(final QName name, final Map<NodeIdentifier, Object> children) {
        this.name = requireNonNull(name);
        this.children = requireNonNull(children);
    }

    @Override
    public QName name() {
        return name;
    }

    @Override
    public @Nullable DataContainerChild childByArg(final NodeIdentifier key) {
        return LazyLeafOperations.getChild(children, key);
    }

    @Override
    public Collection<DataContainerChild> body() {
        return new LazyValues(children);
    }

    @Override
    public int size() {
        return children.size();
    }

    @Override
    public int hashCode() {
        return 31 * name.hashCode() + children.hashCode();
    }

    @Override
    public boolean equals(final Object obj) {
        return this == obj || obj instanceof NormalizedStructure other && name.equals(other.name())
            && bodyEquals(other);
    }

    private boolean bodyEquals(final NormalizedStructure other) {
        return other instanceof ImmutableStructure immutable ? children.equals(immutable.children)
            : ImmutableNormalizedNodeMethods.bodyEquals(this, other);
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this).add("name", name).add("body", body()).toString();
    }
}
