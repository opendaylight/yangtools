/*
 * Copyright (c) 2013 Cisco Systems, Inc. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.binding.model.api;

import java.util.List;
import org.eclipse.jdt.annotation.NonNullByDefault;
import org.opendaylight.yangtools.binding.model.Type;
import org.opendaylight.yangtools.binding.model.TypeName;

/**
 * Represents an instance of simple parameterized type such as {@code List<String>}. The parameterized Type is designed
 * to be used to store information of Java  Generic Type. The array of {@link #getActualTypeArguments()} holds
 * information of all generic parameters defined for Parameterized Type.
 */
@NonNullByDefault
@Deprecated(since = "16.0.0", forRemoval = true)
public sealed interface ParameterizedType extends Type permits ReturnTypeCompat {
    @Deprecated(since = "16.0.0", forRemoval = true)
    @Override
    default TypeName name() {
        return getRawType().name();
    }

    /**
     * {@return list of Types that are defined for Parameterized Type, empty indicates {@code Foo<>}}
     * (for example if ParameterizedType encapsulates java generic Map that specifies two parameters {@code Map<K,V>}
     * and the K is java.lang.Integer and V is defined as GeneratedType the array will contain two Types to store
     * the information of generic parameters.)
     */
    @Deprecated(since = "16.0.0", forRemoval = true)
    // FIXME: rename to typeArguments()
    List<Type> getActualTypeArguments();

    /**
     * {@return the Raw Type definition of Parameterized Type}}
     */
    @Deprecated(since = "16.0.0", forRemoval = true)
    // FIXME: rename to rawType()
    Type getRawType();
}
