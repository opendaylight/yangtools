/*
 * Copyright (c) 2024 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.common;

import org.eclipse.jdt.annotation.NonNullByDefault;

/**
 * A YANG-defined number. Can be either {@link Decimal64} or one of {@link YangInteger} types.
 *
 * @param <T> YangNumber type
 * @since 15.1.0
 */
// FIXME: abstract class extends java.lang.Number, but
//        - we need to differentiate lossy and lossless conversions
//        - watch Valhalla closely:
//          - https://www.youtube.com/watch?v=LN0XKkjugIk
//          - java.lang.Numerical from https://github.com/openjdk/valhalla/compare/lworld...type-classes
@NonNullByDefault
public sealed interface YangNumber<T extends Number & YangNumber<T>> extends CanonicalValue<T>
        permits YangInteger, Decimal64 {
    /**
     * {@return the {@link YangNumber} class implemented by this object}
     *
     * @since 16.2.0
     */
    Class<T> numberClass();
}
