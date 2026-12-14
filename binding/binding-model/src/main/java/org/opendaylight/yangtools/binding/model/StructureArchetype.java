/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.binding.model;

import com.google.common.annotations.Beta;
import java.util.List;
import org.eclipse.jdt.annotation.NonNullByDefault;
import org.opendaylight.yangtools.binding.Structure;
import org.opendaylight.yangtools.binding.model.impl.StructureArchetypeImpl;
import org.opendaylight.yangtools.binding.model.impl.TypeMethods;
import org.opendaylight.yangtools.rfc8791.model.api.StructureEffectiveStatement;

/**
 * The {@link AugmentableArchetype} for {@link Structure} specializations.
 *
 * @since 16.2.0
 */
@Beta
@NonNullByDefault
public sealed interface StructureArchetype extends AugmentableArchetype permits StructureArchetypeImpl {
    @Override
    @SuppressWarnings("rawtypes")
    default Class<Structure> contract() {
        return Structure.class;
    }

    @Override
    StructureEffectiveStatement statement();

    static StructureArchetype of(final TypeName typeName, final StructureEffectiveStatement statement,
            final List<GroupingArchetype> groupings, final List<TypeObjectArchetype<?>> typeObjects,
            final List<GetterMethod> getters) {
        return new StructureArchetypeImpl(typeName, statement, TypeMethods.copyList(groupings),
            TypeMethods.copyList(typeObjects), TypeMethods.copyList(getters));
    }
}
