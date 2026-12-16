/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.mdsal.binding.test.model;

import static org.junit.Assert.assertSame;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.opendaylight.yang.gen.v1.urn.test.example.error.info.norev.ExampleErrorInfo;
import org.opendaylight.yang.gen.v1.urn.test.example.error.info.norev.ExampleErrorInfoBuilder;
import org.opendaylight.yangtools.binding.lib.AbstractAugmentable;
import org.opendaylight.yangtools.yang.common.Uint32;

class YT1731Test {
    @Test
    void exampleErrorInfoIsGenerated() {
        final var exampleErrorInfo = new ExampleErrorInfoBuilder().setErrorCode(Uint32.TEN).build();
        assertInstanceOf(AbstractAugmentable.class, exampleErrorInfo);
        assertSame(ExampleErrorInfo.class, exampleErrorInfo.implementedInterface());
        assertEquals(Uint32.TEN, exampleErrorInfo.getErrorCode());
        assertEquals(Map.of(), exampleErrorInfo.augmentations());
    }
}
