/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.binding.generator.impl.reactor;

import static com.google.common.base.Verify.verifyNotNull;
import static java.util.Objects.requireNonNull;

import com.google.common.base.VerifyException;
import java.util.Comparator;
import java.util.List;
import org.eclipse.jdt.annotation.NonNull;
import org.eclipse.jdt.annotation.NonNullByDefault;
import org.opendaylight.yangtools.binding.contract.StatementNamespace;
import org.opendaylight.yangtools.binding.generator.impl.reactor.CollisionDomain.Member;
import org.opendaylight.yangtools.binding.model.AugmentationArchetype;
import org.opendaylight.yangtools.binding.model.GetterMethod;
import org.opendaylight.yangtools.binding.model.GroupingArchetype;
import org.opendaylight.yangtools.binding.model.TypeName;
import org.opendaylight.yangtools.binding.model.TypeObjectArchetype;
import org.opendaylight.yangtools.binding.runtime.api.AugmentRuntimeType;
import org.opendaylight.yangtools.binding.runtime.api.CaseRuntimeType;
import org.opendaylight.yangtools.odlext.model.api.AugmentIdentifierEffectiveStatement;
import org.opendaylight.yangtools.odlext.model.api.LegacyAugmentIdentifierEffectiveStatement;
import org.opendaylight.yangtools.yang.common.AbstractQName;
import org.opendaylight.yangtools.yang.common.QName;
import org.opendaylight.yangtools.yang.model.api.meta.EffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.ChoiceEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.SchemaTreeAwareEffectiveStatement;

/**
 * A {@link DataContainerGenerator} producing an {@link AugmentationArchetype}.
 *
 * @since 17.0.0
 */
public abstract sealed class AugmentationGenerator<S extends SchemaTreeAwareEffectiveStatement<?, ?>>
        extends DataContainerGenerator<S, AugmentRuntimeType>
        permits AugmentGenerator, AugmentStructureGenerator {
    /**
     * Comparator comparing target path length. This is useful for quickly determining order the order in which two
     * (or more) {@link AugmentGenerator}s need to be evaluated. This is necessary when augments are layered on
     * top of each other:
     * <pre>
     *   <code>
     *     container foo;
     *
     *     augment /foo/bar {
     *       container baz;
     *     }
     *
     *     augment /foo {
     *       container bar;
     *     }
     *   </code>
     * </pre>
     *
     * <p>Evaluating these in the order of increasing argument component count solves this without having to perform a
     * full analysis.
     *
     * <p>Another problem we are solving here is augmentation target stability, as the declared order in YANG text may
     * change, which does not really change the semantics. If we only relied on length of argument, such a move would
     * result in changing the results of {@link #createMember(CollisionDomain)} and make upgrades rather unpredictable.
     * We solve this by using {@link QName#compareTo(QName)} to determine order.
     */
    static final Comparator<? super AugmentationGenerator<?>> COMPARATOR = (o1, o2) -> {
        final var thisIt = o1.argumentAsQNames().iterator();
        final var otherIt = o2.argumentAsQNames().iterator();

        while (thisIt.hasNext()) {
            if (!otherIt.hasNext()) {
                return 1;
            }

            final int cmp = thisIt.next().compareTo(otherIt.next());
            if (cmp != 0) {
                return cmp;
            }
        }

        return otherIt.hasNext() ? -1 : 0;
    };

    private CompositeGenerator<?, ?> targetGen;

    @NonNullByDefault
    AugmentationGenerator(final S statement, final CompositeGenerator<?, ?> parent) {
        super(statement, parent);
    }

    @Override
    final StatementNamespace namespace() {
        return StatementNamespace.AUGMENT;
    }

    @Override
    final ClassPlacement classPlacement() {
        // if the target is a choice we are NOT creating an explicit augmentation, but we still need a phantom to
        // reserve the appropriate package name
        return targetGenerator() instanceof ChoiceGenerator ? ClassPlacement.PHANTOM : super.classPlacement();
    }

    @Override
    final AbstractQName localName() {
        throw new UnsupportedOperationException();
    }

    @Override
    final Member createMember(final CollisionDomain domain) {
        // odl-codegen-extensions first
        var explicitIdentifier = statement()
            .findFirstEffectiveSubstatementArgument(AugmentIdentifierEffectiveStatement.class);
        if (explicitIdentifier.isEmpty()) {
            // yang-ext fallback
            explicitIdentifier = statement()
                .findFirstEffectiveSubstatementArgument(LegacyAugmentIdentifierEffectiveStatement.class);
        }
        if (explicitIdentifier.isPresent()) {
            return domain.addPrimary(this,
                new CamelCaseNamingStrategy(StatementNamespace.AUGMENT, explicitIdentifier.orElseThrow()));
        }

        final var target = targetGenerator().getMember();
        int offset = 1;
        for (var gen : getParent()) {
            if (gen == this) {
                break;
            }
            if (gen instanceof AugmentationGenerator aug && target.equalRoot(aug.targetGenerator().getMember())) {
                offset++;
            }
        }

        return domain.addSecondary(this, target, String.valueOf(offset), argumentAsQNames());
    }

    // note: return type assumes non-overlap between 'augment' and 'augment-structure' targets
    @NonNullByDefault
    abstract Iterable<QName> argumentAsQNames();

    @Override
    final AugmentationArchetype createTypeImpl(final TypeName typeName, final S statement,
            final List<@NonNull GroupingArchetype> groupings) {
        // FIXME: augment target as well
        return createTypeImpl(typeName, statement, groupings, collectTypeObjects(), collectGetters());
    }

    @NonNullByDefault
    abstract AugmentationArchetype createTypeImpl(TypeName typeName, @NonNull S statement,
        List<GroupingArchetype> groupings, List<TypeObjectArchetype<?>> typeObjects, List<GetterMethod> getters);

    @NonNullByDefault
    abstract @NonNull S effectiveIn(SchemaTreeAwareEffectiveStatement<?, ?> target);

    final void fillRuntimeCasesIn(final @NonNull AugmentResolver resolver, final @NonNull ChoiceEffectiveStatement stmt,
            final List<CaseRuntimeType> toList) {
        toList.addAll(createBuilder(effectiveIn(stmt)).populate(resolver, this).getCaseChilden());
    }

    @NonNullByDefault
    final AugmentRuntimeType runtimeTypeIn(final AugmentResolver resolver, final EffectiveStatement<?, ?> stmt) {
        if (!(stmt instanceof SchemaTreeAwareEffectiveStatement<?, ?> aware)) {
            throw new VerifyException("Unexpected target statement " + stmt);
        }
        return verifyNotNull(createInternalRuntimeType(resolver, effectiveIn(aware)));
    }

    @Override
    abstract CompositeRuntimeTypeBuilder<S, AugmentRuntimeType> createBuilder(S statement);

    @Override
    final GetterMethod asGetterMethod() {
        // Augments are never added as getters, as they are handled via Augmentable mechanics
        return null;
    }

    boolean matchesInstantiated(final SchemaTreeAwareEffectiveStatement<?, ?> statement) {
        return statement().equals(statement);
    }

    final @NonNull CompositeGenerator<?, ?> targetGenerator() {
        final var ret = targetGen;
        if (ret != null) {
            return ret;
        }
        throw new VerifyException("No target for " + this);
    }

    final void setTargetGenerator(final CompositeGenerator<?, ?> targetGenerator) {
        if (targetGen != null) {
            throw new VerifyException("Attempted to relink %s, already have target %s".formatted(this, targetGen));
        }
        targetGen = requireNonNull(targetGenerator);
    }
}
