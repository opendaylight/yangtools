/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.binding.generator.impl.rt;

import java.util.List;
import org.opendaylight.yangtools.binding.model.StructureArchetype;
import org.opendaylight.yangtools.binding.runtime.api.AugmentRuntimeType;
import org.opendaylight.yangtools.binding.runtime.api.RuntimeType;
import org.opendaylight.yangtools.binding.runtime.api.StructureRuntimeType;
import org.opendaylight.yangtools.rfc8791.model.api.StructureEffectiveStatement;

public final class DefaultStructureRuntimeType extends AbstractAugmentableRuntimeType<StructureEffectiveStatement>
        implements StructureRuntimeType {
    public DefaultStructureRuntimeType(final StructureArchetype bindingType,
            final StructureEffectiveStatement statement, final List<RuntimeType> children,
            final List<AugmentRuntimeType> augments) {
        super(bindingType, statement, children, augments);
    }

    @Override
    public StructureArchetype javaType() {
        return (StructureArchetype) super.javaType();
    }
}
