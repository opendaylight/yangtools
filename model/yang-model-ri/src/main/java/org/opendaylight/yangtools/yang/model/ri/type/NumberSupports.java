/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.model.ri.type;

import static java.util.Objects.requireNonNull;

import com.google.common.base.Functions;
import com.google.common.base.VerifyException;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.eclipse.jdt.annotation.NonNull;
import org.eclipse.jdt.annotation.Nullable;
import org.opendaylight.yangtools.yang.common.Decimal64;
import org.opendaylight.yangtools.yang.common.Uint16;
import org.opendaylight.yangtools.yang.common.Uint32;
import org.opendaylight.yangtools.yang.common.Uint64;
import org.opendaylight.yangtools.yang.common.Uint8;
import org.opendaylight.yangtools.yang.common.YangNumber;

/**
 * {@link NumberSupport} implementations.
 */
final class NumberSupports {
    private static final Map<Class<?>, NumberSupport<?>> SUPPORTS = Stream.of(
        new NumberSupport<>(Byte.class) {
            @Override
            Byte convertFrom(final Number input) {
                return Byte.valueOf(input.toString());
            }
        },
        new NumberSupport<>(Short.class) {
            @Override
            Short convertFrom(final Number input) {
                return input instanceof Byte val ? val.shortValue() : Short.valueOf(input.toString());
            }
        },
        new NumberSupport<>(Integer.class) {
            @Override
            Integer convertFrom(final Number input) {
                return switch (input) {
                    case Short val -> val.intValue();
                    case Byte val -> val.intValue();
                    default -> Integer.valueOf(input.toString());
                };
            }
        },
        new NumberSupport<>(Long.class) {
            @Override
            Long convertFrom(final Number input) {
                return switch (input) {
                    case Integer val -> val.longValue();
                    case Short val -> val.longValue();
                    case Byte val -> val.longValue();
                    default -> Long.valueOf(input.toString());
                };
            }
        },
        new NumberSupport<>(Decimal64.class) {
            @Override
            Decimal64 convertFrom(final Number input) {
                if (input instanceof Byte || input instanceof Short || input instanceof Integer
                    || input instanceof Long) {
                    // FIXME: this is not right, as we need to know fraction-digits
                    return Decimal64.valueOf(1, input.longValue());
                }
                return Decimal64.valueOf(input.toString());
            }
        },
        new NumberSupport<>(Uint8.class) {
            @Override
            Uint8 convertFrom(final Number input) {
                // FIXME: revise this
                if (input instanceof Byte || input instanceof Short || input instanceof Integer || input instanceof Long
                    || input instanceof Uint16 || input instanceof Uint32 || input instanceof Uint64) {
                    return Uint8.valueOf(input.longValue());
                }
                return Uint8.valueOf(input.toString());
            }
        },
        new NumberSupport<>(Uint16.class) {
            @Override
            Uint16 convertFrom(final Number input) {
                // FIXME: revise this
                if (input instanceof Byte || input instanceof Short || input instanceof Integer || input instanceof Long
                    || input instanceof Uint8 || input instanceof Uint32 || input instanceof Uint64) {
                    return Uint16.valueOf(input.longValue());
                }
                return Uint16.valueOf(input.toString());
            }
        },
        new NumberSupport<>(Uint32.class) {
            @Override
            Uint32 convertFrom(final Number input) {
                // FIXME: revise this
                if (input instanceof Byte || input instanceof Short || input instanceof Integer || input instanceof Long
                    || input instanceof Uint8 || input instanceof Uint16 || input instanceof Uint64) {
                    return Uint32.valueOf(input.longValue());
                }
                return Uint32.valueOf(input.toString());
            }
        },
        new NumberSupport<>(Uint64.class) {
            @Override
            Uint64 convertFrom(final Number input) {
                // FIXME: revise this
                if (input instanceof Byte || input instanceof Short || input instanceof Integer || input instanceof Long
                    || input instanceof Uint8 || input instanceof Uint16 || input instanceof Uint32) {
                    return Uint64.valueOf(input.longValue());
                }

                return Uint64.valueOf(input.toString());
            }
        }).collect(Collectors.toUnmodifiableMap(NumberSupport::numberClass, Functions.identity()));

    static <N extends Number & Comparable<N>> @Nullable NumberSupport<N> supportOf(
            final @NonNull Class<? extends Number> numberClass) {
        @SuppressWarnings("unchecked")
        final var ret = (NumberSupport<N>) SUPPORTS.get(requireNonNull(numberClass));
        if (ret == null) {
            throw new VerifyException("Unsupported " + numberClass);
        }
        return ret;
    }

    static <N extends Number & Comparable<N>> @Nullable NumberSupport<N> supportOf(final @NonNull Number number) {
        return supportOf(number instanceof YangNumber<?> yangNumber
            ? yangNumber.numberClass().asSubclass(Number.class)
            : number.getClass());
    }
}
