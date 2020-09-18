/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.rfc8791.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.opendaylight.yangtools.rfc8791.testlib.Assertions.assertThrowsSource;

import org.junit.jupiter.api.Test;

/**
 * Tests for various negative outcomes.
 */
class NegativeTest {
    @Test
    void rejectStructureInContainer() {
        final var ex = assertThrowsSource("""
            module bad {
              namespace bad;
              prefix bad;

              import ietf-yang-structure-ext { prefix sx; }

              container cont {
                sx:structure bad-data;
              }
            }""");
        assertEquals("Structure may only be used as a top-level statement [at test 0:8:5]", ex.getMessage());
    }

    @Test
    void rejectAugmentStructureInContainer() {
        final var ex = assertThrowsSource("""
            module bad {
              namespace bad;
              prefix bad;

              import ietf-yang-structure-ext { prefix sx; }

              sx:structure good-data {
                container cont;
              }

              container cont {
                sx:augment-structure /bad:bad;
              }
            }""");
        assertEquals("Structure augmentation may only be used as a top-level statement [at test 0:12:5]",
            ex.getMessage());
    }
}
