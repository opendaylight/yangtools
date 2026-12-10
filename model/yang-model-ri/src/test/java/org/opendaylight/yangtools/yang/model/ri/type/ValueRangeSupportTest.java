/*
 * Copyright (c) 2016 Cisco Systems, Inc. and others.  All rights reserved.
 * Copyright (c) 2026 PANTHEON.tech, s.r.o.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.model.ri.type;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.math.BigInteger;
import org.junit.jupiter.api.Test;
import org.opendaylight.yangtools.yang.common.Decimal64;
import org.opendaylight.yangtools.yang.common.Uint64;

class ValueRangeSupportTest {
    @Test
    void testConverterToShort() {
        final Short shortNum = 20;
        final var support = ValueRangeSupport.ofClass(Short.class);
        assertEquals(shortNum, support.valueOf(shortNum));

        final byte byteNum = 20;
        assertEquals(shortNum, support.valueOf(byteNum));

        final int intNum = 20;
        assertEquals(shortNum, support.valueOf(intNum));
    }

    @Test
    void testConverterToInteger() {
        final Integer intNum = 20;
        final byte byteNum = 20;
        final var support = ValueRangeSupport.ofClass(Integer.class);
        assertEquals(intNum, support.valueOf(byteNum));
    }

    @Test
    void testConverterToLong() {
        final Long longNum = 20L;
        final var support = ValueRangeSupport.ofClass(Long.class);
        assertEquals(longNum, support.valueOf(longNum));

        final byte byteNum = 20;
        assertEquals(longNum, support.valueOf(byteNum));

        final BigInteger bigIntNum = new BigInteger("20");
        assertEquals(longNum, support.valueOf(bigIntNum));
    }

    @Test
    void testConverterToBigDecimal() {
        final Decimal64 bigDecNum = Decimal64.valueOf("20.0");
        final var support = ValueRangeSupport.ofClass(Decimal64.class);
        assertEquals(bigDecNum, support.valueOf(bigDecNum));

        int intNum = 20;
        assertEquals(bigDecNum, support.valueOf(intNum));

        double doubleNum = 20.0;
        assertEquals(bigDecNum, support.valueOf(doubleNum));
    }

    @Test
    void testConverterToUint64() {
        final Uint64 bigIntNum = Uint64.valueOf("20");
        final var support = ValueRangeSupport.ofClass(Uint64.class);
        assertEquals(bigIntNum, support.valueOf(bigIntNum));

        final int intNum = 20;
        assertEquals(bigIntNum, support.valueOf(intNum));

        final BigDecimal bigDecNum = new BigDecimal(20.0);
        assertEquals(bigIntNum, support.valueOf(bigDecNum));
    }
}
