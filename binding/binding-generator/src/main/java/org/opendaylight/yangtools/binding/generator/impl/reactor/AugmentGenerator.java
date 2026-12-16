/*
 * Copyright (c) 2021 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.binding.generator.impl.reactor;

import static com.google.common.base.Verify.verify;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.function.Function;
import org.eclipse.jdt.annotation.NonNull;
import org.eclipse.jdt.annotation.NonNullByDefault;
import org.opendaylight.yangtools.binding.generator.impl.rt.DefaultAugmentRuntimeType;
import org.opendaylight.yangtools.binding.model.Archetype;
import org.opendaylight.yangtools.binding.model.AugmentationArchetype;
import org.opendaylight.yangtools.binding.model.GetterMethod;
import org.opendaylight.yangtools.binding.model.GroupingArchetype;
import org.opendaylight.yangtools.binding.model.TypeName;
import org.opendaylight.yangtools.binding.model.TypeObjectArchetype;
import org.opendaylight.yangtools.binding.runtime.api.AugmentRuntimeType;
import org.opendaylight.yangtools.binding.runtime.api.RuntimeType;
import org.opendaylight.yangtools.yang.common.QName;
import org.opendaylight.yangtools.yang.model.api.meta.EffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.AugmentEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.SchemaTreeAwareEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.SchemaTreeEffectiveStatement;
import org.opendaylight.yangtools.yang.model.util.SchemaInferenceStack;

/**
 * An {@link AugmentationGenerator} corresponding to a {@code augment} statement. This class is further specialized for
 * the two distinct uses cases served by it.
 */
public abstract sealed class AugmentGenerator extends AugmentationGenerator<AugmentEffectiveStatement>
        permits ModuleAugmentGenerator, UsesAugmentGenerator {
    @NonNullByDefault
    AugmentGenerator(final AugmentEffectiveStatement statement, final CompositeGenerator<?, ?> parent) {
        super(statement, parent);
    }

    @Override
    final void pushToInference(final SchemaInferenceStack dataTree) {
        dataTree.enterSchemaTree(statement().argument());
    }

    @Override
    final List<QName> argumentAsQNames() {
        return statement().argument().getNodeIdentifiers();
    }

    @Override
    final AugmentationArchetype createTypeImpl(final TypeName typeName, final AugmentEffectiveStatement statement,
            final List<@NonNull GroupingArchetype> groupings, final List<@NonNull TypeObjectArchetype<?>> typeObjects,
            final List<@NonNull GetterMethod> getters) {
        return AugmentationArchetype.of(typeName, statement, targetGenerator().typeName(), groupings, typeObjects,
            getters);
    }

    @NonNullByDefault
    abstract TargetAugmentEffectiveStatement effectiveIn(SchemaTreeAwareEffectiveStatement<?, ?> target);

    final @NonNull TargetAugmentEffectiveStatement effectiveIn(
            final @NonNull SchemaTreeAwareEffectiveStatement<?, ?> target,
            final Function<@NonNull QName, @NonNull QName> transform) {
        final var augment = statement();
        final var stmts = augment.effectiveSubstatements();
        final var builder = ImmutableList.<EffectiveStatement<?, ?>>builderWithExpectedSize(stmts.size());
        for (var child : stmts) {
            if (child instanceof SchemaTreeEffectiveStatement<?> schemaTreeChild) {
                final var qname = schemaTreeChild.argument();
                // Note: a match in target may be missing -- for example if it was 'deviate unsupported'
                target.findSchemaTreeNode(transform.apply(qname)).ifPresent(builder::add);
            } else {
                builder.add(child);
            }
        }
        return new TargetAugmentEffectiveStatement(augment, target, builder.build());
    }


    @Override
    CompositeRuntimeTypeBuilder<AugmentEffectiveStatement, AugmentRuntimeType> createBuilder(
            final AugmentEffectiveStatement statement) {
        return new CompositeRuntimeTypeBuilder<>(statement) {
            @Override
            AugmentRuntimeType build(final Archetype type, final AugmentEffectiveStatement statement,
                    final List<RuntimeType> children, final List<AugmentRuntimeType> augments) {
                // 'augment' cannot be targeted by augment
                verify(augments.isEmpty(), "Unexpected augments %s", augments);
                return new DefaultAugmentRuntimeType((AugmentationArchetype) type, statement, children);
            }
        };
    }
}
