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
import org.slf4j.LoggerFactory;

// FIXME: This mechanism was introduced by YANGTOOLS-984. A single global setting is an ugly overkill and should be
//        handled on a per-device basis when we generate the XML/JSON document.
//        Original report does not mention concrete devices and there is nothing in RFC6020/RFC7950 which would
//        make a recommendation on the order in which nodes are emitted.
//        Replacement mechanism should allow for something like four settings:
//        - unordered, which is the default
//        - namespace-ordered, i.e. children with the same namespace as the parent node are emitted first and then
//          children from other namespaces are emitted in QName.getModule() natural order
//        - fully-ordered, i.e. namespace-ordered and children are emitted in QName.getLocalName() natural order
//        - schema-ordered, i.e. namespace-ordered and children in the same namespace are emitted in the order in which
//          they appear in the parent EffectiveStatement
abstract sealed class MapFactory permits OrderedMapFactory, UnorderedMapFactory {
    static final int DEFAULT_CAPACITY = 4;

    static final MapFactory INSTANCE;

    static {
        final var useLinkedHashMap = Boolean.getBoolean(
            "org.opendaylight.yangtools.yang.data.impl.schema.builder.retain-child-order");
        if (useLinkedHashMap) {
            LoggerFactory.getLogger(MapFactory.class)
                .info("Initial immutable DataContainerNodes are retaining child insertion order");
            INSTANCE = new OrderedMapFactory();
        } else {
            INSTANCE = new UnorderedMapFactory();
        }
    }

    abstract <K, V> HashMap<K, V> newHashMap();

    abstract <K, V> HashMap<K, V> newHashMap(Map<K, V> map);

    final <K, V> HashMap<K, V> newHashMap(final int sizeHint) {
        return sizeHint >= 0 ? newHashMapImpl(sizeHint) : newHashMap();
    }

    abstract <K, V> HashMap<K, V> newHashMapImpl(int size);
}