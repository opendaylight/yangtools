/*
 * Copyright (c) 2013 Cisco Systems, Inc. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.data.spi.node.impl;

import static java.util.Objects.requireNonNull;

import java.util.Collection;
import java.util.Map;
import org.eclipse.jdt.annotation.NonNull;
import org.eclipse.jdt.annotation.Nullable;
import org.opendaylight.yangtools.util.ModifiableMapPhase;
import org.opendaylight.yangtools.util.UnmodifiableMapPhase;
import org.opendaylight.yangtools.yang.data.api.YangInstanceIdentifier.NodeIdentifier;
import org.opendaylight.yangtools.yang.data.api.YangInstanceIdentifier.PathArgument;
import org.opendaylight.yangtools.yang.data.api.schema.DataContainerChild;
import org.opendaylight.yangtools.yang.data.api.schema.DataContainerNode;
import org.opendaylight.yangtools.yang.data.api.schema.builder.DataContainerNodeBuilder;
import org.opendaylight.yangtools.yang.data.api.schema.builder.NormalizedNodeContainerBuilder;
import org.opendaylight.yangtools.yang.data.spi.node.CloneableMap;
import org.opendaylight.yangtools.yang.data.spi.node.LazyLeafOperations;

abstract class AbstractImmutableDataContainerNodeBuilder<I extends PathArgument, R extends DataContainerNode>
        implements DataContainerNodeBuilder<I, R> {
    private Map<NodeIdentifier, Object> value;
    private I nodeIdentifier;

    /*
     * Tracks whether the builder is dirty, e.g. whether the value map has been used
     * to construct a child. If it has, we detect this condition before any further
     * modification and create a new value map with same contents. This way we do not
     * force a map copy if the builder is not reused.
     */
    private boolean dirty;

    AbstractImmutableDataContainerNodeBuilder() {
        value = MapFactory.INSTANCE.newHashMap();
        dirty = false;
        nodeIdentifier = null;
    }

    AbstractImmutableDataContainerNodeBuilder(final int sizeHint) {
        final var factory = MapFactory.INSTANCE;
        value = sizeHint >= 0 ? factory.newHashMap(sizeHint) : factory.newHashMap();
        dirty = false;
        nodeIdentifier = null;
    }

    AbstractImmutableDataContainerNodeBuilder(final @NonNull I name, final @NonNull Map<NodeIdentifier, Object> value) {
        nodeIdentifier = requireNonNull(name);
        /*
         * This quite awkward. What we actually want to be saying here is: give me a copy-on-write view of your
         * children. The API involved in that could be a bit hairy, so we do the next best thing and rely on the fact
         * that the returned object implements a specific interface, which leaks the functionality we need.
         *
         * The awkwardness now lives in callers.
         */
        this.value = requireNonNull(value);
        dirty = true;
    }

    protected final I getNodeIdentifier() {
        return nodeIdentifier;
    }

    protected final @Nullable DataContainerChild getChild(final NodeIdentifier child) {
        return LazyLeafOperations.getChild(value, child);
    }

    protected final Map<NodeIdentifier, Object> buildValue() {
        if (value instanceof ModifiableMapPhase<NodeIdentifier, Object> modifiable) {
            return modifiable.toUnmodifiableMap();
        }

        dirty = true;
        return value;
    }

    private void checkDirty() {
        if (dirty) {
            value = switch (value) {
                case UnmodifiableMapPhase<NodeIdentifier, Object> ump -> ump.toModifiableMap();
                case CloneableMap<NodeIdentifier, Object> cm -> cm.createMutableClone();
                default -> MapFactory.INSTANCE.newHashMap(value);
            };
            dirty = false;
        }
    }

    @Override
    public DataContainerNodeBuilder<I, R> withValue(final Collection<DataContainerChild> withValue) {
        // TODO Replace or putAll ?
        for (var dataContainerChild : withValue) {
            withChild(dataContainerChild);
        }
        return this;
    }

    @Override
    public DataContainerNodeBuilder<I, R> withChild(final DataContainerChild child) {
        checkDirty();
        LazyLeafOperations.putChild(value, child);
        return this;
    }

    @Override
    public DataContainerNodeBuilder<I, R> withoutChild(final PathArgument key) {
        checkDirty();
        value.remove(key);
        return this;
    }

    @Override
    public DataContainerNodeBuilder<I, R> withNodeIdentifier(final I withNodeIdentifier) {
        nodeIdentifier = withNodeIdentifier;
        return this;
    }

    @Override
    public DataContainerNodeBuilder<I, R> addChild(final DataContainerChild child) {
        return withChild(child);
    }

    @Override
    public NormalizedNodeContainerBuilder<I, PathArgument, DataContainerChild, R> removeChild(final PathArgument key) {
        return withoutChild(key);
    }
}
