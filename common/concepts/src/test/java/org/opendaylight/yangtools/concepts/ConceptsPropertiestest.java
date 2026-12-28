/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.concepts;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.opendaylight.yangtools.concepts.spring.ConceptsProperties;

class ConceptsPropertiestest {
    @Test
    void prettyTreeIndentIsConsistent() {
        assertEquals(Integer.toString(PrettyTreeIndent.DEFAULT_INDENT), ConceptsProperties.DEFAULT_PRETTY_TREE_INDENT);
    }
}
