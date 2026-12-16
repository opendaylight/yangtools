/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.binding.runtime.api;

import org.opendaylight.yangtools.binding.model.StructureArchetype;
import org.opendaylight.yangtools.rfc8791.model.api.StructureEffectiveStatement;

/**
 * A {@link RuntimeType} associated with a statement with similar semantics as {@code sx:structure} statement.
 *
 * @since 17.0.0
 */
public non-sealed interface StructureRuntimeType extends ContainerLikeRuntimeType {
    @Override
    StructureArchetype javaType();

    @Override
    StructureEffectiveStatement statement();
}
