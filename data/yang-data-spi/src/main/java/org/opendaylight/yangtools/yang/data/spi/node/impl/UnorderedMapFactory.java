/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.data.spi.node.impl;

import java.util.HashMap;
import java.util.Map;

final class UnorderedMapFactory extends MapFactory {
    @Override
    <K, V> HashMap<K, V> newHashMap() {
        return new HashMap<>(DEFAULT_CAPACITY);
    }

    @Override
    <K, V> HashMap<K, V> newHashMap(final Map<K, V> map) {
        return new HashMap<>(map);
    }

    @Override
    <K, V> HashMap<K, V> newHashMapImpl(final int size) {
        return HashMap.newHashMap(size);
    }
}