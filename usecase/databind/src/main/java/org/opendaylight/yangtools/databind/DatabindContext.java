/*
 * Copyright (c) 2022 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.databind;

import static java.util.Objects.requireNonNull;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.List;
import java.util.stream.Stream;
import org.eclipse.jdt.annotation.NonNull;
import org.eclipse.jdt.annotation.NonNullByDefault;
import org.eclipse.jdt.annotation.Nullable;
import org.opendaylight.yangtools.yang.common.RevisionUnion;
import org.opendaylight.yangtools.yang.common.UnresolvedQName.Unqualified;
import org.opendaylight.yangtools.yang.data.api.schema.MountPointContext;
import org.opendaylight.yangtools.yang.data.api.schema.NormalizedNode;
import org.opendaylight.yangtools.yang.data.codec.gson.JSONCodecFactory;
import org.opendaylight.yangtools.yang.data.codec.gson.JSONCodecFactorySupplier;
import org.opendaylight.yangtools.yang.data.codec.xml.XmlCodecFactory;
import org.opendaylight.yangtools.yang.data.spi.node.ImmutableNodes;
import org.opendaylight.yangtools.yang.data.util.DataSchemaContextTree;
import org.opendaylight.yangtools.yang.model.api.EffectiveModelContext;
import org.opendaylight.yangtools.yang.model.api.source.SourceIdentifier;
import org.opendaylight.yangtools.yang.model.api.stmt.ModuleEffectiveStatement;

/**
 * An immutable context holding a consistent view of things related to data bind operations.
 *
 * @since 15.0.0
 */
public final class DatabindContext {
    private static final VarHandle JSON_CODECS;
    private static final VarHandle XML_CODECS;
    private static final VarHandle SCHEMA_TREE;

    static {
        final var lookup = MethodHandles.lookup();
        try {
            JSON_CODECS = lookup.findVarHandle(DatabindContext.class, "jsonCodecs", JSONCodecFactory.class);
            XML_CODECS = lookup.findVarHandle(DatabindContext.class, "xmlCodecs", XmlCodecFactory.class);
            SCHEMA_TREE = lookup.findVarHandle(DatabindContext.class, "schemaTree", DataSchemaContextTree.class);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private final @NonNull MountPointContext mountContext;
    private final NormalizedNode.@NonNull BuilderFactory builderFactory;

    @SuppressFBWarnings(value = "UUF_UNUSED_FIELD", justification = "https://github.com/spotbugs/spotbugs/issues/2749")
    private volatile DataSchemaContextTree schemaTree;
    @SuppressFBWarnings(value = "UUF_UNUSED_FIELD", justification = "https://github.com/spotbugs/spotbugs/issues/2749")
    private volatile JSONCodecFactory jsonCodecs;
    @SuppressFBWarnings(value = "UUF_UNUSED_FIELD", justification = "https://github.com/spotbugs/spotbugs/issues/2749")
    private volatile XmlCodecFactory xmlCodecs;

    @NonNullByDefault
    private DatabindContext(final MountPointContext mountContext, final NormalizedNode.BuilderFactory builderFactory) {
        this.mountContext = requireNonNull(mountContext);
        this.builderFactory = requireNonNull(builderFactory);
    }

    /**
     * Returns a {@link DatabindContext} backed by an {@link EffectiveModelContext}.
     *
     * @param modelContext the model context
     * @return a {@link DatabindContext} backed by an {@link EffectiveModelContext}
     */
    @NonNullByDefault
    public static DatabindContext ofModel(final EffectiveModelContext modelContext) {
        return ofMountPoint(MountPointContext.of(modelContext));
    }

    /**
     * Returns a {@link DatabindContext} backed by an {@link EffectiveModelContext} and a
     * {@link NormalizedNode.BuilderFactory}.
     *
     * @param modelContext the model context
     * @param builderFactory the builder factory
     * @return a {@link DatabindContext} backed by an {@link EffectiveModelContext}
     */
    @NonNullByDefault
    public static DatabindContext ofModel(final EffectiveModelContext modelContext,
            final NormalizedNode.BuilderFactory builderFactory) {
        return ofMountPoint(MountPointContext.of(modelContext), builderFactory);
    }

    /**
     * Returns a {@link DatabindContext} backed by a {@link MountPointContext} and
     * {@link ImmutableNodes#builderFactory()}.
     *
     * @param mountContext the mount context
     * @return a {@link DatabindContext} backed by a {@link MountPointContext}
     */
    @NonNullByDefault
    public static DatabindContext ofMountPoint(final MountPointContext mountContext) {
        return ofMountPoint(mountContext, ImmutableNodes.builderFactory());
    }

    /**
     * Returns a {@link DatabindContext} backed by a {@link MountPointContext}.
     *
     * @param mountContext the mount context
     * @param builderFactory the builder factory
     * @return a {@link DatabindContext} backed by a {@link MountPointContext}
     */
    @NonNullByDefault
    public static DatabindContext ofMountPoint(final MountPointContext mountContext,
            final NormalizedNode.BuilderFactory builderFactory) {
        return new DatabindContext(mountContext, builderFactory);
    }

    /**
     * {@return the {@link EffectiveModelContext}}
     */
    public @NonNull EffectiveModelContext modelContext() {
        return mountContext.modelContext();
    }

    /**
     * {@return the {@link MountPointContext}}
     */
    public @NonNull MountPointContext mountContext() {
        return mountContext;
    }

    /**
     * {@return the {@link NormalizedNode.BuilderFactory}}
     */
    public NormalizedNode.@NonNull BuilderFactory builderFactory() {
        return builderFactory;
    }

    /**
     * {@return the {@link DataSchemaContextTree}}
     */
    public @NonNull DataSchemaContextTree schemaTree() {
        final var existing = (DataSchemaContextTree) SCHEMA_TREE.getAcquire(this);
        return existing != null ? existing : createSchemaTree();
    }

    private @NonNull DataSchemaContextTree createSchemaTree() {
        final var created = DataSchemaContextTree.from(modelContext());
        final var witness = (DataSchemaContextTree) SCHEMA_TREE.compareAndExchangeRelease(this, null, created);
        return witness != null ? witness : created;
    }

    /**
     * {@return the {@link JSONCodecFactory}}
     */
    public @NonNull JSONCodecFactory jsonCodecs() {
        final var existing = (JSONCodecFactory) JSON_CODECS.getAcquire(this);
        return existing != null ? existing : createJsonCodecs();
    }

    private @NonNull JSONCodecFactory createJsonCodecs() {
        final var created = JSONCodecFactorySupplier.RFC7951.getShared(mountContext.modelContext());
        final var witness = (JSONCodecFactory) JSON_CODECS.compareAndExchangeRelease(this, null, created);
        return witness != null ? witness : created;
    }

    /**
     * {@return the {@link XmlCodecFactory}}
     */
    public @NonNull XmlCodecFactory xmlCodecs() {
        final var existing = (XmlCodecFactory) XML_CODECS.getAcquire(this);
        return existing != null ? existing : createXmlCodecs();
    }

    private @NonNull XmlCodecFactory createXmlCodecs() {
        final var created = XmlCodecFactory.create(mountContext);
        final var witness = (XmlCodecFactory) XML_CODECS.compareAndExchangeRelease(this, null, created);
        return witness != null ? witness : created;
    }

    /**
     * {@return a module {@link DatabindSource}s matching a {@link SourceIdentifier}, or {@code null} if not found}
     *
     * @param sourceId the {@link SourceIdentifier}
     * @since 16.2.0
     */
    @NonNullByDefault
    public DatabindSource.@Nullable OfModule moduleSource(final SourceIdentifier sourceId) {
        return moduleSource(sourceId.name(), RevisionUnion.of(sourceId.revision()));
    }

    /**
     * {@return a module {@link DatabindSource}s matching a name and a {@link RevisionUnion}}
     *
     * @param name module name
     * @param revision module {@link RevisionUnion}
     * @since 16.2.0
     */
    public DatabindSource.@Nullable OfModule moduleSource(final @NonNull Unqualified name,
            final @NonNull RevisionUnion revision) {
        for (var module : modelContext().findModuleStatements(name.getLocalName())) {
            if (revision.equals(module.effectiveRevision())) {
                return new DatabindModule(module);
            }
        }
        return null;
    }

    /**
     * {@return all submodule {@link DatabindSource}s matching a {@link SourceIdentifier}}
     *
     * @param sourceId the {@link SourceIdentifier}
     * @since 16.2.0
     */
    @NonNullByDefault
    public List<DatabindSource.OfSubmodule> submoduleSources(final SourceIdentifier sourceId) {
        return submoduleSources(sourceId.name(), RevisionUnion.of(sourceId.revision()));
    }

    /**
     * {@return all submodule {@link DatabindSource}s matching a name and a {@link RevisionUnion}}
     *
     * @param name module name
     * @param revision module {@link RevisionUnion}
     * @since 16.2.0
     */
    @NonNullByDefault
    public List<DatabindSource.OfSubmodule> submoduleSources(final Unqualified name, final RevisionUnion revision) {
        return modelContext().getModuleStatements().values().stream()
            .flatMap(module -> streamSubmodules(module, name, revision))
            .toList();
    }

    /**
     * {@return the set {@link DatabindSource}s matching a {@link SourceIdentifier}}
     *
     * @param sourceId the {@link SourceIdentifier}
     * @since 16.2.0
     */
    @NonNullByDefault
    public List<DatabindSource> allSourcesOf(final SourceIdentifier sourceId) {
        return allSourcesOf(sourceId.name(), RevisionUnion.of(sourceId.revision()));
    }

    /**
     * {@return all {@link DatabindSource}s matching a name and a {@link RevisionUnion}}
     *
     * @param name module name
     * @param revision module {@link RevisionUnion}
     * @since 16.2.0
     */
    @NonNullByDefault
    public List<DatabindSource> allSourcesOf(final Unqualified name, final RevisionUnion revision) {
        // modules are special, as they cannot conflict on name+revision
        final var moduleSource = moduleSource(name, revision);
        return moduleSource != null ? List.of(moduleSource) : List.copyOf(submoduleSources(name, revision));
    }

    @NonNullByDefault
    private static Stream<DatabindSource.OfSubmodule> streamSubmodules(final ModuleEffectiveStatement module,
            final Unqualified name, final RevisionUnion revision) {
        for (var submodule : module.toDataNodeContainer().getSubmodules()) {
            final var stmt = submodule.asEffectiveStatement();
            if (name.equals(stmt.argument()) && revision.equals(stmt.effectiveRevision())) {
                return Stream.of(new DatabindSubmodule(module, stmt));
            }
        }
        return Stream.empty();
    }
}
