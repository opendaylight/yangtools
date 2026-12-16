/*
 * Copyright (c) 2021 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.binding.generator.impl.rt;

import java.util.List;
import org.opendaylight.yangtools.binding.model.AugmentationArchetype;
import org.opendaylight.yangtools.binding.runtime.api.AugmentRuntimeType;
import org.opendaylight.yangtools.binding.runtime.api.RuntimeType;
import org.opendaylight.yangtools.rfc8791.model.api.AugmentStructureEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.AugmentEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.SchemaTreeAwareEffectiveStatement;

public final class DefaultAugmentRuntimeType
        extends AbstractCompositeRuntimeType<SchemaTreeAwareEffectiveStatement<?, ?>>
        implements AugmentRuntimeType {
    public DefaultAugmentRuntimeType(final AugmentationArchetype bindingType, final AugmentEffectiveStatement statement,
            final List<RuntimeType> children) {
        super(bindingType, statement, children);
    }

    public DefaultAugmentRuntimeType(final AugmentationArchetype bindingType,
            final AugmentStructureEffectiveStatement statement, final List<RuntimeType> children) {
        super(bindingType, statement, children);
    }

    @Override
    public AugmentationArchetype javaType() {
        return (AugmentationArchetype) super.javaType();
    }
}
