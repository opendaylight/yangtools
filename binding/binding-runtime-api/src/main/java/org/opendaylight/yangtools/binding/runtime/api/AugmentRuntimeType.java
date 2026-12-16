/*
 * Copyright (c) 2021 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.binding.runtime.api;

import org.opendaylight.yangtools.binding.model.AugmentationArchetype;
import org.opendaylight.yangtools.rfc8791.model.api.AugmentStructureEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.AugmentEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.SchemaTreeAwareEffectiveStatement;

/**
 * A {@link RuntimeType} associated with an {@code augment} or an {@code sx:augment-structure} statement.
 */
public non-sealed interface AugmentRuntimeType extends CompositeRuntimeType, DataRuntimeType {
    @Override
    AugmentationArchetype javaType();

    /**
     * {@inheritDoc}
     *
     * <p>Returned statement can be either an {@link AugmentEffectiveStatement} or
     * an {@link AugmentStructureEffectiveStatement}.
     *
     * @see AugmentationArchetype#statement()
     */
    @Override
    SchemaTreeAwareEffectiveStatement<?, ?> statement();
}
