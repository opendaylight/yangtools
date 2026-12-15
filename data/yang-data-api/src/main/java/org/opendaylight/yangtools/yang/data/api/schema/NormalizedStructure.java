/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.data.api.schema;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.opendaylight.yangtools.concepts.Mutable;
import org.opendaylight.yangtools.concepts.PrettyTree;
import org.opendaylight.yangtools.yang.common.QName;
import org.opendaylight.yangtools.yang.data.api.YangInstanceIdentifier.NodeIdentifier;

/**
 * The contents of a {@code yang-data} template instance, as defined in
 * <a href="https://www.rfc-editor.org/info/rfc8791/#section-4">RFC8791</a>'s {@code ietf-yang-structure-ext} module.
 *
 * @since 17.0.0
 */
@NonNullByDefault
public non-sealed interface NormalizedStructure extends DataContainer {
    @Override
    default Class<NormalizedStructure> contract() {
        return NormalizedStructure.class;
    }

    @Override
    QName name();

    @Override
    default PrettyTree prettyTree() {
        return new NormalizedStructurePrettyTree(this);
    }

    /**
     * A builder of {@link NormalizedStructure}s.
     */
    interface Builder extends Mutable {
        /**
         * Add a {@link DataContainerChild} as a child node.
         *
         * @param child the {@link DataContainerChild}
         * @return this builder
         */
        Builder withChild(DataContainerChild child);

        /**
         * Remove a child node based on its name.
         *
         * @param childName child {@link NodeIdentifier}
         * @return this builder
         */
        Builder withoutChild(NodeIdentifier childName);

        /**
         * {@return a built {@link NormalizedStructure}}
         *
         * @throws IllegalStateException if this builder does not have sufficient state
         */
        NormalizedStructure build();
    }

    /**
     * A factory for concrete {@link Builder}s.
     */
    interface BuilderFactory {
        /**
         * Return a new {@link Builder} for specified {@link QName} name.
         *
         * @apiNote
         *     We choose to require {@link QName} here and not set it separately in order to support
         *     schema-aware factories: the name is enough to establish the context in which to validate the instance.
         *
         * @param name the {@link QName}
         * @return A new {@link Builder}
         */
        Builder newStructureBuilder(QName name);

        /**
         * Return a new {@link Builder} for specified {@link QName} name.
         *
         * @apiNote
         *     We choose to require {@link QName} here and not set it separately in order to support
         *     schema-aware factories: the name is enough to establish the context in which to validate the instance.
         *
         * @param name the {@link QName}
         * @param sizeHint hint as to the number of children, negative values are ignored
         * @return A new {@link Builder}
         */
        Builder newStructureBuilder(QName name, int sizeHint);
    }
}
