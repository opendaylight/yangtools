/*
 * Copyright (c) 2013 Cisco Systems, Inc. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.binding.model.api;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.opendaylight.yangtools.binding.model.ReturnType;
import org.opendaylight.yangtools.binding.model.impl.ConcreteTypeImpl;

/**
 * This interface represents a Java type which is expected to be available via  {@code binding-spec} dependencies. This
 * includes all classes therein, but also {@code yang-common}'s {@code Decimal64}.
 *
 * <p>These types support binding and unbinding additional {@link Restrictions} via their {@link RestrictedType}
 * specialization.
 */
// FIXME: promote to binding.model under 'ScalarType'
@NonNullByDefault
public sealed interface ConcreteType extends ReturnType.OfLeaf permits Decimal64Type, ConcreteTypeImpl, RestrictedType {
    /**
     * {@return this type's equivalent with specified {@link Restrictions}}
     *
     * @param newRestrictions the restrictions to apply
     */
    RestrictedType withRestrictions(Restrictions newRestrictions);
}
