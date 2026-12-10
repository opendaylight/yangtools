/*
 * Copyright (c) 2015 Pantheon Technologies s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.model.ri.type;

import com.google.common.collect.ImmutableMap;
import java.util.function.Function;
import org.opendaylight.yangtools.yang.common.Decimal64;
import org.opendaylight.yangtools.yang.common.Uint16;
import org.opendaylight.yangtools.yang.common.Uint32;
import org.opendaylight.yangtools.yang.common.Uint64;
import org.opendaylight.yangtools.yang.common.Uint8;

final class NumberUtil {
    private static final ImmutableMap<Class<? extends Number>, Function<Number, Number>> CONVERTERS;

    static {
        final ImmutableMap.Builder<Class<? extends Number>, Function<Number, Number>> b = ImmutableMap.builder();
        b.put(Byte.class, input -> input instanceof Byte val ? val : Byte.valueOf(input.toString()));
        b.put(Short.class, input ->
            switch (input) {
                case Short val -> val;
                case Byte val -> val.shortValue();
                default -> Short.valueOf(input.toString());
            });
        b.put(Integer.class, input ->
            switch (input) {
                case Integer val -> val;
                case Short val -> val.intValue();
                case Byte val -> val.intValue();
                default -> Integer.valueOf(input.toString());
            });
        b.put(Long.class, input ->
            switch (input) {
                case Long val -> val;
                case Integer val -> val.longValue();
                case Short val -> val.longValue();
                case Byte val -> val.longValue();
                default -> Long.valueOf(input.toString());
            });
        b.put(Decimal64.class, input -> {
            if (input instanceof Decimal64) {
                return input;
            }
            if (input instanceof Byte || input instanceof Short || input instanceof Integer || input instanceof Long) {
                // FIXME: this is not right, as we need to know fraction-digits
                return Decimal64.valueOf(1, input.longValue());
            }

            return Decimal64.valueOf(input.toString());
        });
        b.put(Uint8.class, input -> {
            if (input instanceof Uint8) {
                return input;
            }
            // FIXME: revise this
            if (input instanceof Byte || input instanceof Short || input instanceof Integer || input instanceof Long
                    || input instanceof Uint16 || input instanceof Uint32 || input instanceof Uint64) {
                return Uint8.valueOf(input.longValue());
            }

            return Uint8.valueOf(input.toString());
        });
        b.put(Uint16.class, input -> {
            if (input instanceof Uint16) {
                return input;
            }
            // FIXME: revise this
            if (input instanceof Byte || input instanceof Short || input instanceof Integer || input instanceof Long
                    || input instanceof Uint8 || input instanceof Uint32 || input instanceof Uint64) {
                return Uint16.valueOf(input.longValue());
            }

            return Uint16.valueOf(input.toString());
        });
        b.put(Uint32.class, input -> {
            if (input instanceof Uint32) {
                return input;
            }
            // FIXME: revise this
            if (input instanceof Byte || input instanceof Short || input instanceof Integer || input instanceof Long
                    || input instanceof Uint8 || input instanceof Uint16 || input instanceof Uint64) {
                return Uint32.valueOf(input.longValue());
            }

            return Uint32.valueOf(input.toString());
        });
        b.put(Uint64.class, input -> {
            if (input instanceof Uint64) {
                return input;
            }
            // FIXME: revise this
            if (input instanceof Byte || input instanceof Short || input instanceof Integer || input instanceof Long
                    || input instanceof Uint8 || input instanceof Uint16 || input instanceof Uint32) {
                return Uint64.valueOf(input.longValue());
            }

            return Uint64.valueOf(input.toString());
        });
        CONVERTERS = b.build();
    }

    private NumberUtil() {
        // Hidden on purpose
    }

    @SuppressWarnings("unchecked")
    static <T extends Number> Function<Number, T> converterTo(final Class<T> clazz) {
        return (Function<Number, T>) CONVERTERS.get(clazz);
    }
}
