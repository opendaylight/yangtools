/*
 * Copyright (c) 2025 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.rfc8791.parser;

import static java.util.Objects.requireNonNull;

import java.util.Collection;
import java.util.List;
import org.eclipse.jdt.annotation.NonNull;
import org.opendaylight.yangtools.rfc8791.model.api.AugmentStructureArgument;
import org.opendaylight.yangtools.yang.common.Empty;
import org.opendaylight.yangtools.yang.model.api.meta.EffectiveStatement;
import org.opendaylight.yangtools.yang.parser.spi.meta.InferenceException;
import org.opendaylight.yangtools.yang.parser.spi.meta.ModelActionBuilder.InferenceAction;
import org.opendaylight.yangtools.yang.parser.spi.meta.ModelActionBuilder.InferenceContext;
import org.opendaylight.yangtools.yang.parser.spi.meta.ModelActionBuilder.Prerequisite;
import org.opendaylight.yangtools.yang.parser.spi.meta.StmtContext.Mutable;

/**
 * Inference action, split out of {@link AugmentStructureStatementSupport} for clarity and reuse.
 */
final class AugmentStructureInference implements InferenceAction {
    private final @NonNull Mutable<AugmentStructureArgument, ?, ?> augmentStmt;
    private final @NonNull Prerequisite<Mutable<?, ?, EffectiveStatement<?, ?>>> targetReq;

    private boolean targetUnavailable;

    AugmentStructureInference(final Mutable<AugmentStructureArgument, ?, ?> augmentStmt,
            final Prerequisite<Mutable<?, ?, EffectiveStatement<?, ?>>> targetReq) {
        this.augmentStmt = requireNonNull(augmentStmt);
        this.targetReq = requireNonNull(targetReq);
    }

    @Override
    public void apply(final InferenceContext ctx) {
        if (targetUnavailable) {
            // Target node is not available, no further processing and the augment should not leak into effective world
            augmentStmt.setUnsupported();
            return;
        }

        final var target = targetReq.resolve(ctx);

        // FIXME: this bit
//        if (!isSupportedAugmentTarget(targetNode) || AugmentStatementSupport.isInExtensionBody(targetNode)) {
//            augmentNode.setUnsupported();
//            return;
//        }
//
        // We are targeting a context which is creating implicit nodes. In order to keep things consistent, we will
        // need to circle back when creating effective statements.
        if (target.hasImplicitParentSupport()) {
            augmentStmt.addToNs(AugmentStructureStatementSupport.IMPLICIT_HANDLING_NAMESPACE, Empty.value(), target);
        }

        // FIXME: this bit
//        AugmentStrategy.apply(strategyResolver, augmentNode, targetNode);

        target.addEffectiveSubstatement(augmentStmt.replicaAsChildOf(target));
    }

    @Override
    public void prerequisiteFailed(final Collection<? extends Prerequisite<?>> failed) {
        throw new InferenceException(augmentStmt, "Augment structure target'%s' not found", augmentStmt.getArgument());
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
