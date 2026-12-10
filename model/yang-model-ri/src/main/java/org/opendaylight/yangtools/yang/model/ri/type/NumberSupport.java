/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.model.ri.type;

import static java.util.Objects.requireNonNull;

import com.google.common.collect.Range;
import org.eclipse.jdt.annotation.NonNull;
import org.eclipse.jdt.annotation.NonNullByDefault;
import org.eclipse.jdt.annotation.Nullable;
import org.opendaylight.yangtools.yang.model.api.stmt.ValueRange;

abstract class NumberSupport<T extends Number & Comparable<? super T>> {
    private final Class<T> numberClass;

    NumberSupport(final Class<T> numberClass) {
        this.numberClass = requireNonNull(numberClass);
    }

    final Class<T> numberClass() {
        return numberClass;
    }

    @Nullable T tryValueOf(final @NonNull Number input) {
        return numberClass.isInstance(input) ? numberClass.cast(input) : null;
    }

    @NonNullByDefault
    final T valueOf(final Number input) {
        return numberClass.isInstance(input) ? numberClass.cast(input) : convertFrom(input);
    }

    @NonNullByDefault
    abstract T convertFrom(final Number input);

    final Range<T> rangeOf(final ValueRange range) {
        try {
            return Range.closed(valueOf(range.lowerBound()), valueOf(range.upperBound()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Constraint %s does not fit into range of %s".formatted(range,
                numberClass().getSimpleName()), e);
        }
    }
}
