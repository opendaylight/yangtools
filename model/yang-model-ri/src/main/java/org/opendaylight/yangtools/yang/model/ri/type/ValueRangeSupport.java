/*
 * Copyright (c) 2015 Pantheon Technologies s.r.o. and others.  All rights reserved.
 * Copyright (c) 2026 PANTHEON.tech, s.r.o.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.model.ri.type;

import static java.util.Objects.requireNonNull;

import com.google.common.base.Functions;
import com.google.common.base.VerifyException;
import com.google.common.collect.ImmutableRangeSet;
import com.google.common.collect.Range;
import com.google.common.collect.RangeSet;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.eclipse.jdt.annotation.NonNull;
import org.eclipse.jdt.annotation.NonNullByDefault;
import org.eclipse.jdt.annotation.Nullable;
import org.opendaylight.yangtools.yang.common.Decimal64;
import org.opendaylight.yangtools.yang.common.Uint16;
import org.opendaylight.yangtools.yang.common.Uint32;
import org.opendaylight.yangtools.yang.common.Uint64;
import org.opendaylight.yangtools.yang.common.Uint8;
import org.opendaylight.yangtools.yang.common.YangNumber;
import org.opendaylight.yangtools.yang.model.api.stmt.ValueRange;
import org.opendaylight.yangtools.yang.model.api.stmt.ValueRanges;

abstract class ValueRangeSupport<T extends Number & Comparable<? super T>> {
    private static final Map<Class<?>, ValueRangeSupport<?>> INSTANCES = Stream.of(
        new ValueRangeSupport<>(Byte.class) {
            @Override
            Byte convertFrom(final Number input) {
                return Byte.valueOf(input.toString());
            }
        },
        new ValueRangeSupport<>(Short.class) {
            @Override
            Short convertFrom(final Number input) {
                return input instanceof Byte val ? val.shortValue() : Short.valueOf(input.toString());
            }
        },
        new ValueRangeSupport<>(Integer.class) {
            @Override
            Integer convertFrom(final Number input) {
                return switch (input) {
                    case Short val -> val.intValue();
                    case Byte val -> val.intValue();
                    default -> Integer.valueOf(input.toString());
                };
            }
        },
        new ValueRangeSupport<>(Long.class) {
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
        new ValueRangeSupport<>(Decimal64.class) {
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
        new ValueRangeSupport<>(Uint8.class) {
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
        new ValueRangeSupport<>(Uint16.class) {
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
        new ValueRangeSupport<>(Uint32.class) {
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
        new ValueRangeSupport<>(Uint64.class) {
            @Override
            Uint64 convertFrom(final Number input) {
                // FIXME: revise this
                if (input instanceof Byte || input instanceof Short || input instanceof Integer || input instanceof Long
                    || input instanceof Uint8 || input instanceof Uint16 || input instanceof Uint32) {
                    return Uint64.valueOf(input.longValue());
                }

                return Uint64.valueOf(input.toString());
            }
        }).collect(Collectors.toUnmodifiableMap(ValueRangeSupport::numberClass, Functions.identity()));

    @NonNullByDefault
    private final Class<T> numberClass;

    @NonNullByDefault
    private ValueRangeSupport(final Class<T> numberClass) {
        this.numberClass = requireNonNull(numberClass);
    }

    @NonNullByDefault
    static <N extends Number & Comparable<N>> ValueRangeSupport<N> ofClass(final Class<? extends Number> numberClass) {
        @SuppressWarnings("unchecked")
        final var ret = (ValueRangeSupport<N>) INSTANCES.get(requireNonNull(numberClass));
        if (ret == null) {
            throw new VerifyException("Unsupported " + numberClass);
        }
        return ret;
    }

    @NonNullByDefault
    static <N extends Number & Comparable<N>> ValueRangeSupport<N> ofValue(final N number) {
        return ofClass(number instanceof YangNumber<?> yangNumber
            ? yangNumber.numberClass().asSubclass(Number.class)
            : number.getClass());
    }

    @NonNullByDefault
    final Class<T> numberClass() {
        return numberClass;
    }

    private @Nullable T tryValueOf(final @NonNull Number input) {
        return numberClass.isInstance(input) ? numberClass.cast(input) : null;
    }

    @NonNullByDefault
    final T valueOf(final Number input) {
        return numberClass.isInstance(input) ? numberClass.cast(input) : convertFrom(input);
    }

    @NonNullByDefault
    abstract T convertFrom(final Number input);

    @NonNullByDefault
    final Range<T> rangeOf(final ValueRange range) {
        try {
            return Range.closed(valueOf(range.lowerBound()), valueOf(range.upperBound()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Constraint %s does not fit into range of %s".formatted(range,
                numberClass().getSimpleName()), e);
        }
    }

    @NonNullByDefault
    final RangeSet<T> rangeSetOf(final ValueRanges ranges) {
        final var builder = ImmutableRangeSet.<T>builder();
        for (var range : ranges) {
            final var lower = tryValueOf(range.lowerBound());
            final var upper = tryValueOf(range.upperBound());
            if (lower == null || upper == null) {
                return newRangeSet(ranges);
            }

            builder.add(Range.closed(lower, upper));
        }

        return builder.build();
    }

    @NonNullByDefault
    private RangeSet<T> newRangeSet(final ValueRanges ranges) {
        final var builder = ImmutableRangeSet.<T>builder();
        for (var range : ranges) {
            builder.add(rangeOf(range));
        }
        return builder.build();
    }
}
