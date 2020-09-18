/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.rfc8791.parser;

import com.google.common.collect.ImmutableList;
import java.util.Collection;
import java.util.stream.Stream;
import org.eclipse.jdt.annotation.NonNull;
import org.opendaylight.yangtools.rfc8791.model.api.AugmentStructureArgument;
import org.opendaylight.yangtools.rfc8791.model.api.AugmentStructureEffectiveStatement;
import org.opendaylight.yangtools.rfc8791.model.api.AugmentStructureStatement;
import org.opendaylight.yangtools.yang.common.Empty;
import org.opendaylight.yangtools.yang.model.api.meta.DeclarationReference;
import org.opendaylight.yangtools.yang.model.api.meta.DeclaredStatement;
import org.opendaylight.yangtools.yang.model.api.meta.EffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.AnydataStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.AnyxmlStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.CaseStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.ChoiceStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.ContainerStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.DescriptionStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.GroupingStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.LeafListStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.LeafStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.ListStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.ReferenceStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.SchemaNodeIdentifier;
import org.opendaylight.yangtools.yang.model.api.stmt.StatusStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.TypedefStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.UsesStatement;
import org.opendaylight.yangtools.yang.model.spi.meta.SubstatementIndexingException;
import org.opendaylight.yangtools.yang.parser.api.YangParserConfiguration;
import org.opendaylight.yangtools.yang.parser.spi.ParserNamespaces;
import org.opendaylight.yangtools.yang.parser.spi.meta.AbstractStatementSupport;
import org.opendaylight.yangtools.yang.parser.spi.meta.BoundStmtCtx;
import org.opendaylight.yangtools.yang.parser.spi.meta.CommonStmtCtx;
import org.opendaylight.yangtools.yang.parser.spi.meta.EffectiveStmtCtx;
import org.opendaylight.yangtools.yang.parser.spi.meta.EffectiveStmtCtx.Current;
import org.opendaylight.yangtools.yang.parser.spi.meta.IdentifierBinding;
import org.opendaylight.yangtools.yang.parser.spi.meta.InferenceException;
import org.opendaylight.yangtools.yang.parser.spi.meta.ModelActionBuilder.InferenceAction;
import org.opendaylight.yangtools.yang.parser.spi.meta.ModelActionBuilder.InferenceContext;
import org.opendaylight.yangtools.yang.parser.spi.meta.ModelActionBuilder.Prerequisite;
import org.opendaylight.yangtools.yang.parser.spi.meta.ModelProcessingPhase;
import org.opendaylight.yangtools.yang.parser.spi.meta.NamespaceBehaviour;
import org.opendaylight.yangtools.yang.parser.spi.meta.StmtContext;
import org.opendaylight.yangtools.yang.parser.spi.meta.StmtContext.Mutable;
import org.opendaylight.yangtools.yang.parser.spi.meta.SubstatementValidator;
import org.opendaylight.yangtools.yang.parser.spi.meta.UserNamespace;
import org.opendaylight.yangtools.yang.parser.spi.source.SourceException;

public final class AugmentStructureStatementSupport
        extends AbstractStatementSupport<AugmentStructureArgument, @NonNull AugmentStructureStatement,
                                         AugmentStructureEffectiveStatement> {
    /**
     * Helper namespace for attaching target information to augmentation statements. This is then used to ensure that
     * the effective augment has correct implicit statements created.
     */
    static final @NonNull UserNamespace<Empty, Mutable<?, ?, ?>> IMPLICIT_HANDLING_NAMESPACE =
        UserNamespace.of("augment-implicit-handling");
    static final @NonNull NamespaceBehaviour<?, ?> IMPLICIT_HANDLING_BEHAVIOUR =
        NamespaceBehaviour.statementLocal(IMPLICIT_HANDLING_NAMESPACE);

    private AugmentStructureStatementSupport(final YangParserConfiguration config,
            final SubstatementValidator validator) {
        super(AugmentStructureStatement.DEF, StatementPolicy.reject(), SubtreePolicy.structure(), config, validator);
    }

    static AugmentStructureStatementSupport rfc6020(final YangParserConfiguration config) {
        return new AugmentStructureStatementSupport(config,
            SubstatementValidator.builder(AugmentStructureStatement.DEF)
                .addOptional(StatusStatement.DEF)
                .addOptional(DescriptionStatement.DEF)
                .addOptional(ReferenceStatement.DEF)
                .addAny(TypedefStatement.DEF)
                .addAny(GroupingStatement.DEF)
                .addAny(ContainerStatement.DEF)
                .addAny(LeafStatement.DEF)
                .addAny(LeafListStatement.DEF)
                .addAny(ListStatement.DEF)
                .addAny(ChoiceStatement.DEF)
                .addAny(AnyxmlStatement.DEF)
                .addAny(UsesStatement.DEF)
                .addAny(CaseStatement.DEF)
                .build());
    }

    static AugmentStructureStatementSupport rfc7950(final YangParserConfiguration config) {
        return new AugmentStructureStatementSupport(config,
            SubstatementValidator.builder(AugmentStructureStatement.DEF)
                .addOptional(StatusStatement.DEF)
                .addOptional(DescriptionStatement.DEF)
                .addOptional(ReferenceStatement.DEF)
                .addAny(TypedefStatement.DEF)
                .addAny(GroupingStatement.DEF)
                .addAny(ContainerStatement.DEF)
                .addAny(LeafStatement.DEF)
                .addAny(LeafListStatement.DEF)
                .addAny(ListStatement.DEF)
                .addAny(ChoiceStatement.DEF)
                .addAny(AnydataStatement.DEF)
                .addAny(AnyxmlStatement.DEF)
                .addAny(UsesStatement.DEF)
                .addAny(CaseStatement.DEF)
                .build());
    }

    @Override
    public AugmentStructureArgument parseArgumentValue(final CommonStmtCtx stmt, final IdentifierBinding binding,
            final String rawArgument) {
        final var steps = binding.parseAbsoluteSchemaNodeid(stmt, rawArgument).getNodeIdentifiers();
        final var size = steps.size();
        final var descendant = size == 1 ? null : SchemaNodeIdentifier.Descendant.of(steps.subList(1, size));
        return new AugmentStructureArgument(steps.getFirst(), descendant);
    }

    @Override
    public void onStatementDefinitionDeclared(final Mutable<AugmentStructureArgument, AugmentStructureStatement,
            AugmentStructureEffectiveStatement> stmt) {
        if (stmt.coerceParentContext().getParentContext() != null) {
            throw new SourceException(stmt, "Structure augmentation may only be used as a top-level statement");
        }

        final var argument = stmt.getArgument();
        final var descendant = argument.descendant();
        if (descendant == null) {
            // target is the structure itself, hook directly to modify it
            final var augmentAction = stmt.newInferenceAction(ModelProcessingPhase.EFFECTIVE_MODEL);
            augmentAction.requiresCtx(stmt, ModelProcessingPhase.EFFECTIVE_MODEL);
            augmentAction.apply(new AugmentStructureInference.ToStructure(stmt,
                augmentAction.mutatesEffectiveCtx(stmt, StructureStatementSupport.NAMESPACE, argument.structure())));
            return;
        }

        // Resolve the structure reference first
        final var lookupAction = stmt.newInferenceAction(ModelProcessingPhase.FULL_DECLARATION);
        final var structureReq = lookupAction.requiresCtx(stmt, StructureStatementSupport.NAMESPACE,
            argument.structure(), ModelProcessingPhase.FULL_DECLARATION);
        lookupAction.apply(new InferenceAction() {
            @Override
            public void apply(final InferenceContext ctx) {
                final var structure = structureReq.resolve(ctx);

                // target is the structure itself, hook directly to modify it
                final var augmentAction = stmt.newInferenceAction(ModelProcessingPhase.EFFECTIVE_MODEL);
                augmentAction.requiresCtx(stmt, ModelProcessingPhase.EFFECTIVE_MODEL);
                augmentAction.apply(new AugmentStructureInference.ToSchemaNode(stmt,
                    augmentAction.mutatesEffectiveCtxPath(structure, ParserNamespaces.schemaTree(),
                        descendant.getNodeIdentifiers())));
            }

            @Override
            public void prerequisiteFailed(final Collection<? extends Prerequisite<?>> failed) {
                throw new InferenceException(stmt, "Augment structure '%s' not found", stmt.getArgument().structure());
            }
        });
    }

    @Override
    protected AugmentStructureStatement createDeclared(final BoundStmtCtx<AugmentStructureArgument> ctx,
            final ImmutableList<DeclaredStatement<?>> substatements) {
        return new AugmentStructureStatementImpl(ctx, substatements);
    }

    @Override
    protected AugmentStructureStatement attachDeclarationReference(final AugmentStructureStatement stmt,
            final DeclarationReference reference) {
        return new RefAugmentStructureStatement(stmt, reference);
    }

    @Override
    protected Stream<? extends StmtContext<?, ?, ?>> statementsToBuild(
            final Current<AugmentStructureArgument, @NonNull AugmentStructureStatement> stmt,
            final Stream<? extends StmtContext<?, ?, ?>> substatements) {
        // Pick up the marker left by onFullDefinitionDeclared() inference action. If it is present we need to pass our
        // children through target's implicit wrapping.
        final var implicitDef = stmt.namespaceItem(IMPLICIT_HANDLING_NAMESPACE, Empty.value());
        return implicitDef == null ? substatements
            : substatements.map(subCtx -> implicitDef.wrapWithImplicit(subCtx));
    }

    @Override
    protected AugmentStructureEffectiveStatement createEffective(
            final EffectiveStmtCtx.Current<AugmentStructureArgument, AugmentStructureStatement> stmt,
            final ImmutableList<? extends EffectiveStatement<?, ?>> substatements) {
        try {
            return new AugmentStructureEffectiveStatementImpl(stmt.declared(), stmt.getArgument(), substatements);
        } catch (SubstatementIndexingException e) {
            throw new SourceException(e.getMessage(), stmt, e);
        }
    }
}
