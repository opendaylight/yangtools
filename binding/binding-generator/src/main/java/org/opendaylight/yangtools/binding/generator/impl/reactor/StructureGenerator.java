/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.binding.generator.impl.reactor;

import java.util.List;
import org.eclipse.jdt.annotation.NonNull;
import org.eclipse.jdt.annotation.NonNullByDefault;
import org.opendaylight.yangtools.binding.contract.StatementNamespace;
import org.opendaylight.yangtools.binding.generator.impl.rt.DefaultStructureRuntimeType;
import org.opendaylight.yangtools.binding.model.Archetype;
import org.opendaylight.yangtools.binding.model.GetterMethod;
import org.opendaylight.yangtools.binding.model.GroupingArchetype;
import org.opendaylight.yangtools.binding.model.StructureArchetype;
import org.opendaylight.yangtools.binding.model.TypeName;
import org.opendaylight.yangtools.binding.runtime.api.AugmentRuntimeType;
import org.opendaylight.yangtools.binding.runtime.api.RuntimeType;
import org.opendaylight.yangtools.binding.runtime.api.StructureRuntimeType;
import org.opendaylight.yangtools.rfc8791.model.api.StructureEffectiveStatement;
import org.opendaylight.yangtools.yang.model.util.SchemaInferenceStack;

/**
 * Generator corresponding to a {@code sx:structure} statement.
 */
final class StructureGenerator extends AugmentableGenerator<StructureEffectiveStatement, StructureRuntimeType> {
    @NonNullByDefault
    StructureGenerator(final StructureEffectiveStatement statement, final CompositeGenerator<?, ?> parent) {
        super(statement, parent);
    }

    @Override
    StatementNamespace namespace() {
        return StatementNamespace.STRUCTURE;
    }

    @Override
    void pushToInference(final SchemaInferenceStack inferenceStack) {
        inferenceStack.enterStructure(getQName());
    }

    @Override
    StructureArchetype createTypeImpl(final TypeName typeName, final StructureEffectiveStatement statement,
            final List<@NonNull GroupingArchetype> groupings) {
        return StructureArchetype.of(typeName, statement, groupings, collectTypeObjects(), collectGetters());
    }

    @Override
    CompositeRuntimeTypeBuilder<StructureEffectiveStatement, StructureRuntimeType> createBuilder(
            final StructureEffectiveStatement statement) {
        return new CompositeRuntimeTypeBuilder<>(statement) {
            @Override
            StructureRuntimeType build(final Archetype type, final StructureEffectiveStatement statement,
                    final List<RuntimeType> children, final List<AugmentRuntimeType> augments) {
                return new DefaultStructureRuntimeType((StructureArchetype) type, statement, children, augments);
            }
        };
    }

    @Override
    GetterMethod asGetterMethod() {
        // is not a part of any structure
        return null;
    }
}
