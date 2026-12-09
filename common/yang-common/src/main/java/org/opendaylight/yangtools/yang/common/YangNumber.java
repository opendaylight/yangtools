/*
 * Copyright (c) 2024 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.common;

import com.google.common.annotations.Beta;
import org.eclipse.jdt.annotation.NonNullByDefault;

/**
 * A YANG-defined number. Can be either {@link Decimal64} or one of {@link YangInteger} types.
 *
 * @param <T> YangNumber type
 * @since 15.1.0
 */
// FIXME: abstract class extends java.lang.Number, but
//        - we would want to ditch the Decimal64.intValue() baggage
// FIXME: abstract value class once we have non-preview version of JEP-401 available
//        - https://www.youtube.com/watch?v=LN0XKkjugIk
//        - java.lang.Numerical from https://github.com/openjdk/valhalla/compare/lworld...type-classes
//        - for YangInt types we can add 'java.lang.Number asNumber()'
@Beta
@NonNullByDefault
public sealed interface YangNumber<T extends YangNumber<T>> extends CanonicalValue<T> permits YangInteger, Decimal64 {
    /**
     * {@return the {@link YangNumber} class implemented by this object}
     *
     * @since 16.2.0
     */
    Class<T> numberClass();
}
