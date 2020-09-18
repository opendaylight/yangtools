/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.rfc8791.parser;

import static com.google.common.base.Verify.verify;
import static java.util.Objects.requireNonNull;

import com.google.errorprone.annotations.ForOverride;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import org.eclipse.jdt.annotation.NonNull;
import org.eclipse.jdt.annotation.NonNullByDefault;
import org.opendaylight.yangtools.rfc8791.model.api.AugmentStructureArgument;
import org.opendaylight.yangtools.rfc8791.model.api.StructureStatement;
import org.opendaylight.yangtools.yang.common.Empty;
import org.opendaylight.yangtools.yang.model.api.meta.EffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.meta.StatementDefinition;
import org.opendaylight.yangtools.yang.model.api.stmt.CaseStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.ChoiceStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.ContainerStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.DataDefinitionStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.DescriptionStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.InputStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.ListStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.NotificationStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.OutputStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.ReferenceStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.StatusStatement;
import org.opendaylight.yangtools.yang.parser.spi.ParserNamespaces;
import org.opendaylight.yangtools.yang.parser.spi.meta.CommonStmtCtx;
import org.opendaylight.yangtools.yang.parser.spi.meta.CopyType;
import org.opendaylight.yangtools.yang.parser.spi.meta.InferenceException;
import org.opendaylight.yangtools.yang.parser.spi.meta.ModelActionBuilder.InferenceAction;
import org.opendaylight.yangtools.yang.parser.spi.meta.ModelActionBuilder.InferenceContext;
import org.opendaylight.yangtools.yang.parser.spi.meta.ModelActionBuilder.Prerequisite;
import org.opendaylight.yangtools.yang.parser.spi.meta.StmtContext;
import org.opendaylight.yangtools.yang.parser.spi.meta.StmtContext.Mutable;

/**
 * Inference action, split out of {@link AugmentStructureStatementSupport} for clarity and reuse.
 */
// Note: This class shares a chunk of logic with AugmentInferenceAction, but in a much simplified form. We might be able
//       to share some code if we can come up with a sufficiently useful abstraction in yang.parser.spi, but that does
//       not seem to be worth the hassle right now.
abstract sealed class AugmentStructureInference implements InferenceAction {
    /**
     * Inference targetting a schema tree child of a structure.
     */
    static final class ToSchemaNode extends AugmentStructureInference {
        /**
         * Statements that are valid as {@code augment's target node} as per its definition
         * {@code The target node MUST be either a container, list, choice, case, input, output, or notification node}.
         *
         * @see <a href="https://www.rfc-editor.org/info/rfc6020/#section-7.15">RFC6020, seciton 7.15</a>
         * @see <a href="https://www.rfc-editor.org/info/rfc7950/#section-7.17">RFC7950, seciton 7.17</a>
         */
        // FIXME: 17.0.0: unify this set with what AugmentStatementSupport does. We do not want to go through
        //                ValidationBundles.SUPPORTED_AUGMENT_TARGETS, but rather have this fixed set and
        private static final Set<StatementDefinition<?, ?, ?>> AUGMENT_TARGET = Set.of(
            ContainerStatement.DEF,
            ListStatement.DEF,
            ChoiceStatement.DEF,
            CaseStatement.DEF,
            InputStatement.DEF,
            OutputStatement.DEF,
            NotificationStatement.DEF);

        ToSchemaNode(final Mutable<AugmentStructureArgument, ?, ?> augment,
                final Prerequisite<Mutable<?, ?, EffectiveStatement<?, ?>>> targetReq) {
            super(augment, targetReq);
        }

        @Override
        void validateTarget(final CommonStmtCtx augment, final CommonStmtCtx target) {
            if (!target.producesAnyOf(AUGMENT_TARGET)) {
                throw new InferenceException(augment, "%s is not a valid augment-structure target",
                    target.publicDefinition().humanName());
            }
        }
    }

    /**
     * Inference targetting a structure.
     */
    static final class ToStructure extends AugmentStructureInference {
        ToStructure(final Mutable<AugmentStructureArgument, ?, ?> augment,
                final Prerequisite<Mutable<?, ?, EffectiveStatement<?, ?>>> targetReq) {
            super(augment, targetReq);
        }

        @Override
        void validateTarget(final CommonStmtCtx augment, final CommonStmtCtx target) {
            verify(target.produces(StructureStatement.DEF));
        }
    }

    /**
     * YANG statements that apply to the {@code augment-structure} statement itself, not to the {@code target node}.
     */
    private static final Set<StatementDefinition<?, ?, ?>> NOCOPY_DEF_SET = Set.of(DescriptionStatement.DEF,
        ReferenceStatement.DEF, StatusStatement.DEF);

    private final @NonNull Mutable<AugmentStructureArgument, ?, ?> augment;
    private final @NonNull Prerequisite<Mutable<?, ?, EffectiveStatement<?, ?>>> targetReq;

    private boolean targetUnavailable;

    private AugmentStructureInference(final Mutable<AugmentStructureArgument, ?, ?> augment,
            final Prerequisite<Mutable<?, ?, EffectiveStatement<?, ?>>> targetReq) {
        this.augment = requireNonNull(augment);
        this.targetReq = requireNonNull(targetReq);
    }

    @Override
    public void apply(final InferenceContext ctx) {
        if (targetUnavailable) {
            // Target node is not available, no further processing and the augment should not leak into effective world
            augment.setUnsupported();
            return;
        }

        final var target = targetReq.resolve(ctx);
        validateTarget(augment, target);

        // We are targeting a context which is creating implicit nodes. In order to keep things consistent, we will
        // need to circle back when creating effective statements.
        if (target.hasImplicitParentSupport()) {
            augment.addToNs(AugmentStructureStatementSupport.IMPLICIT_HANDLING_NAMESPACE, Empty.value(), target);
        }

        applyTo(target);
        target.addEffectiveSubstatement(augment.replicaAsChildOf(target));
    }

    @NonNullByDefault
    private void applyTo(final Mutable<?, ?, ?> target) {
        final var declared = augment.declaredSubstatements();
        final var effective = augment.effectiveSubstatements();
        final var buffer = new ArrayList<Mutable<?, ?, ?>>(declared.size() + effective.size());

        for (var stmt : declared) {
            if (needCopy(stmt)) {
                final var copy = copyStatement(target, stmt);
                if (!stmt.isSupportedByFeatures()) {
                    copy.setUnsupported();
                }
                buffer.add(copy);
            }
        }
        for (var stmt : effective) {
            if (needCopy(stmt)) {
                buffer.add(copyStatement(target, stmt));
            }
        }

        target.addEffectiveSubstatements(buffer);
    }

    private boolean needCopy(final StmtContext<?, ?, ?> stmt) {
        // do not copy statements that pertain to the augment-structure itself
        return !stmt.producesAnyOf(NOCOPY_DEF_SET) && !stmt.ignoreCopyFrom(augment);
    }

    private static @NonNull Mutable<?, ?, ?> copyStatement(final @NonNull Mutable<?, ?, ?> target,
            final StmtContext<?, ?, ?> stmt) {
        // data definition statements must not collide on schema tree namespace
        final var dataDef = stmt.tryDeclaring(DataDefinitionStatement.class);
        if (dataDef != null) {
            final var arg = dataDef.getArgument();
            final var existing = target.namespaceItem(ParserNamespaces.schemaTree(), arg);
            if (existing != null) {
                throw new InferenceException(dataDef, """
                    Cannot add %s statement named '%s' because augment-structure target already contains a %s \
                    statement with the same name (originating from %s)""", dataDef.publicDefinition().humanName(),
                    arg.getLocalName(), existing.publicDefinition().humanName(), existing.sourceReference());
            }
        }

        // We always copy statements, but if either the source statement or the augmentation which causes it are not
        // supported to build we also mark the target as such.
        return target.childCopyOf(stmt, CopyType.ADDED_BY_AUGMENTATION);
    }

    @ForOverride
    @NonNullByDefault
    abstract void validateTarget(CommonStmtCtx augment, CommonStmtCtx target);

    @Override
    public void prerequisiteFailed(final Collection<? extends Prerequisite<?>> failed) {
        throw new InferenceException(augment, "Augment structure target'%s' not found", augment.getArgument());
    }

    @Override
    public void prerequisiteUnavailable(final Prerequisite<?> unavail) {
        if (targetReq.equals(unavail)) {
            targetUnavailable = true;
        } else {
            prerequisiteFailed(List.of(unavail));
        }
    }
}
