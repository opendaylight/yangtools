/*
 * Copyright (c) 2021 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.model.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.opendaylight.yangtools.yang.common.QName;
import org.opendaylight.yangtools.yang.common.YangDataName;
import org.opendaylight.yangtools.yang.model.api.EffectiveModelContext;
import org.opendaylight.yangtools.yang.model.api.source.SourceIdentifier;
import org.opendaylight.yangtools.yang.model.spi.source.StringYangTextSource;
import org.opendaylight.yangtools.yang.model.spi.source.URLYangTextSource;
import org.opendaylight.yangtools.yang.parser.api.YangParserConfiguration;
import org.opendaylight.yangtools.yang.test.util.YangParserTestUtils;

class YT1734Test {
    private static final QName FOO = QName.create("foo", "foo");

    private static EffectiveModelContext context;

    private final SchemaInferenceStack stack = SchemaInferenceStack.of(context);

    @BeforeAll
    static void beforeClass() {
        context = YangParserTestUtils.parseYangSources(YangParserConfiguration.DEFAULT, null,
            new URLYangTextSource(YT1734Test.class.getResource("/ietf-yang-structure-ext.yang")),
            new StringYangTextSource(new SourceIdentifier("foo"), """

                """));
    }

    @Test
    void testEnterStructure() {
        assertNotNull(stack.enterStructure(FOO));
    }

    @Test
    void testEnterYangDataNegative() {
        Exception ex = assertThrows(IllegalArgumentException.class,
            () -> stack.enterYangData(new YangDataName(RESTCONF, "bad-name")));
        assertEquals("yang-data bad-name not present in " + RESTCONF, ex.getMessage());
        ex = assertThrows(IllegalArgumentException.class,
            () -> stack.enterYangData(new YangDataName(BAD_MODULE, "whatever")));
        assertEquals("Module for " + BAD_MODULE + " not found", ex.getMessage());

        assertNotNull(stack.enterGrouping(QName.create(RESTCONF, "errors")));
        ex = assertThrows(IllegalStateException.class,
            () -> stack.enterYangData(new YangDataName(RESTCONF, "yang-api")));
        assertEquals("Cannot lookup yang-data in a non-empty stack", ex.getMessage());
    }
}
