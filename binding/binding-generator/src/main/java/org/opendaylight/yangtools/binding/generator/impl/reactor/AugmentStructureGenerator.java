/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.binding.generator.impl.reactor;

import com.google.common.collect.Iterables;
import java.util.List;
import org.eclipse.jdt.annotation.NonNull;
import org.eclipse.jdt.annotation.NonNullByDefault;
import org.opendaylight.yangtools.binding.model.AugmentationArchetype;
import org.opendaylight.yangtools.binding.model.GetterMethod;
import org.opendaylight.yangtools.binding.model.GroupingArchetype;
import org.opendaylight.yangtools.binding.model.TypeName;
import org.opendaylight.yangtools.binding.model.TypeObjectArchetype;
import org.opendaylight.yangtools.binding.runtime.api.AugmentRuntimeType;
import org.opendaylight.yangtools.rfc8791.model.api.AugmentStructureEffectiveStatement;
import org.opendaylight.yangtools.yang.common.QName;
import org.opendaylight.yangtools.yang.model.util.SchemaInferenceStack;

/**
 * An {@link AugmentationGenerator} corresponding to a {@code augment-structure} statement.
 *
 * @since 17.0.0
 */
final class AugmentStructureGenerator extends AugmentationGenerator<AugmentStructureEffectiveStatement> {
    @NonNullByDefault
    AugmentStructureGenerator(final AugmentStructureEffectiveStatement statement,
            final CompositeGenerator<?, ?> parent) {
        super(statement, parent);
    }

    @Override
    void pushToInference(final SchemaInferenceStack inferenceStack) {
        final var argument = statement().argument();
        inferenceStack.enterStructure(argument.structure());
        final var descendant = argument.descendant();
        if (descendant != null) {
            inferenceStack.enterSchemaTree(descendant);
        }
    }

    @Override
    Iterable<QName> argumentAsQNames() {
        final var argument = statement().argument();
        final var first = List.of(argument.structure());
        final var descendant = argument.descendant();
        return descendant == null ? first : Iterables.concat(first, descendant.getNodeIdentifiers());
    }

    @Override
    AugmentationArchetype createTypeImpl(final TypeName typeName, final AugmentStructureEffectiveStatement statement,
            final List<@NonNull GroupingArchetype> groupings, final List<@NonNull TypeObjectArchetype<?>> typeObjects,
            final List<@NonNull GetterMethod> getters) {
        throw new UnsupportedOperationException("FIXME: implement this");
    }

    @Override
    CompositeRuntimeTypeBuilder<AugmentStructureEffectiveStatement, AugmentRuntimeType> createBuilder(
            final AugmentStructureEffectiveStatement statement) {
        throw new UnsupportedOperationException("FIXME: implement this");
    }
}
