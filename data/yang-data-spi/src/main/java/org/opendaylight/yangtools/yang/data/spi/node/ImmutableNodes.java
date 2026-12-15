/*
 * Copyright (c) 2023 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.data.spi.node;

import org.eclipse.jdt.annotation.NonNull;
import org.eclipse.jdt.annotation.NonNullByDefault;
import org.opendaylight.yangtools.yang.common.QName;
import org.opendaylight.yangtools.yang.common.YangDataName;
import org.opendaylight.yangtools.yang.data.api.YangInstanceIdentifier.NodeIdentifier;
import org.opendaylight.yangtools.yang.data.api.YangInstanceIdentifier.NodeWithValue;
import org.opendaylight.yangtools.yang.data.api.schema.AnydataNode;
import org.opendaylight.yangtools.yang.data.api.schema.AnyxmlNode;
import org.opendaylight.yangtools.yang.data.api.schema.ChoiceNode;
import org.opendaylight.yangtools.yang.data.api.schema.ContainerNode;
import org.opendaylight.yangtools.yang.data.api.schema.LeafNode;
import org.opendaylight.yangtools.yang.data.api.schema.LeafSetEntryNode;
import org.opendaylight.yangtools.yang.data.api.schema.MapEntryNode;
import org.opendaylight.yangtools.yang.data.api.schema.NormalizedNode;
import org.opendaylight.yangtools.yang.data.api.schema.NormalizedStructure;
import org.opendaylight.yangtools.yang.data.api.schema.NormalizedYangData;
import org.opendaylight.yangtools.yang.data.api.schema.SystemLeafSetNode;
import org.opendaylight.yangtools.yang.data.api.schema.SystemMapNode;
import org.opendaylight.yangtools.yang.data.api.schema.UnkeyedListEntryNode;
import org.opendaylight.yangtools.yang.data.api.schema.UnkeyedListNode;
import org.opendaylight.yangtools.yang.data.api.schema.UserLeafSetNode;
import org.opendaylight.yangtools.yang.data.api.schema.UserMapNode;
import org.opendaylight.yangtools.yang.data.spi.node.impl.ImmutableBuilderFactory;
import org.opendaylight.yangtools.yang.data.spi.node.impl.ImmutableLeafNode;
import org.opendaylight.yangtools.yang.data.spi.node.impl.ImmutableLeafSetEntryNode;
import org.opendaylight.yangtools.yang.data.spi.node.impl.ImmutableStructureBuilderFactory;
import org.opendaylight.yangtools.yang.data.spi.node.impl.ImmutableYangDataBuilderFactory;

/**
 * Utilities for creating immutable implementations of various {@link NormalizedNode}s.
 */
public final class ImmutableNodes {
    private static final @NonNull ImmutableBuilderFactory BUILDER_FACTORY = new ImmutableBuilderFactory();
    private static final @NonNull ImmutableStructureBuilderFactory STRUCTURE_BUILDER_FACTORY =
        new ImmutableStructureBuilderFactory();
    private static final @NonNull ImmutableYangDataBuilderFactory YANG_DATA_BUILDER_FACTORY =
        new ImmutableYangDataBuilderFactory();

    private ImmutableNodes() {
        // Hidden on purpose
    }

    /**
     * {@return the {@link NormalizedNode.BuilderFactory} used by this utility class}.
     */
    @NonNullByDefault
    public static NormalizedNode.BuilderFactory builderFactory() {
        return BUILDER_FACTORY;
    }

    /**
     * {@return the {@link NormalizedStructure} used by this utility class}.
     *
     * @since 17.0.0
     */
    @NonNullByDefault
    public static NormalizedStructure.BuilderFactory structureBuilderFactory() {
        return STRUCTURE_BUILDER_FACTORY;
    }

    /**
     * {@return the {@link NormalizedYangData.BuilderFactory} used by this utility class}.
     */
    @NonNullByDefault
    public static NormalizedYangData.BuilderFactory yangDataBuilderFactory() {
        return YANG_DATA_BUILDER_FACTORY;
    }

    /**
     * Construct an immutable {@link LeafNode}.
     *
     * @param <T> Type of leaf node value
     * @param name Name of leaf node
     * @param value Value of leaf node
     * @return Leaf node with supplied name and value
     * @throws NullPointerException if any argument is {@code null}
     */
    public static <T> @NonNull LeafNode<T> leafNode(final NodeIdentifier name, final T value) {
        return ImmutableLeafNode.of(name, value);
    }

    /**
     * Construct an immutable {@link LeafNode}.
     *
     * @param <T> Type of leaf node value
     * @param name Name of leaf node
     * @param value Value of leaf node
     * @return Leaf node with supplied name and value
     * @throws NullPointerException if any argument is {@code null}
     */
    public static <T> @NonNull LeafNode<T> leafNode(final QName name, final T value) {
        return leafNode(NodeIdentifier.create(name), value);
    }

    public static <T> @NonNull LeafSetEntryNode<T> leafSetEntry(final NodeWithValue<T> name) {
        return ImmutableLeafSetEntryNode.of(name);
    }

    public static <T> @NonNull LeafSetEntryNode<T> leafSetEntry(final QName name, final T value) {
        return leafSetEntry(new NodeWithValue<>(name, value));
    }

    public static <T> AnydataNode.@NonNull Builder<T> newAnydataBuilder(final Class<T> objectModel) {
        return BUILDER_FACTORY.newAnydataBuilder(objectModel);
    }

    public static <T> AnyxmlNode.@NonNull Builder<T, AnyxmlNode<T>> newAnyxmlBuilder(final Class<T> objectModel) {
        return BUILDER_FACTORY.newAnyxmlBuilder(objectModel);
    }

    public static ChoiceNode.@NonNull Builder newChoiceBuilder() {
        return BUILDER_FACTORY.newChoiceBuilder();
    }

    public static ContainerNode.@NonNull Builder newContainerBuilder() {
        return BUILDER_FACTORY.newContainerBuilder();
    }

    public static MapEntryNode.@NonNull Builder newMapEntryBuilder() {
        return BUILDER_FACTORY.newMapEntryBuilder();
    }

    public static SystemMapNode.@NonNull Builder newSystemMapBuilder() {
        return BUILDER_FACTORY.newSystemMapBuilder();
    }

    public static UserMapNode.@NonNull Builder newUserMapBuilder() {
        return BUILDER_FACTORY.newUserMapBuilder();
    }

    public static UnkeyedListEntryNode.@NonNull Builder newUnkeyedListEntryBuilder() {
        return BUILDER_FACTORY.newUnkeyedListEntryBuilder();
    }

    public static UnkeyedListNode.@NonNull Builder newUnkeyedListBuilder() {
        return BUILDER_FACTORY.newUnkeyedListBuilder();
    }

    public static <T> LeafNode.@NonNull Builder<T> newLeafBuilder() {
        return BUILDER_FACTORY.newLeafBuilder();
    }

    public static <T> LeafSetEntryNode.@NonNull Builder<T> newLeafSetEntryBuilder() {
        return BUILDER_FACTORY.newLeafSetEntryBuilder();
    }

    public static <T> SystemLeafSetNode.@NonNull Builder<T> newSystemLeafSetBuilder() {
        return BUILDER_FACTORY.newSystemLeafSetBuilder();
    }

    public static <T> UserLeafSetNode.@NonNull Builder<T> newUserLeafSetBuilder() {
        return BUILDER_FACTORY.newUserLeafSetBuilder();
    }

    @NonNullByDefault
    public static NormalizedStructure.Builder newStructureBuilder(final QName name) {
        return STRUCTURE_BUILDER_FACTORY.newStructureBuilder(name);
    }

    @NonNullByDefault
    public static NormalizedYangData.Builder newYangDataBuilder(final YangDataName name) {
        return YANG_DATA_BUILDER_FACTORY.newYangDataBuilder(name);
    }
}
