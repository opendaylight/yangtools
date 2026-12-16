/*
 * Copyright (c) 2021 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.model.util;

import static org.junit.Assert.assertSame;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.opendaylight.yangtools.yang.common.QName;
import org.opendaylight.yangtools.yang.common.UnresolvedQName.Unqualified;
import org.opendaylight.yangtools.yang.model.api.EffectiveModelContext;
import org.opendaylight.yangtools.yang.model.api.stmt.LeafEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.ListEffectiveStatement;
import org.opendaylight.yangtools.yang.test.util.YangParserTestUtils;

class YT1734Test {
    private static final EffectiveModelContext MODEL_CONTEXT =
        YangParserTestUtils.parseYangResourceDirectory("/yt1734");
    private static final QName ADDRESS_BOOK = QName.create("urn:test.example.address.book", "address-book");
    private static final QName COUNTY = QName.create("urn:test.augment.address.book", "county");

    private final SchemaInferenceStack stack = SchemaInferenceStack.of(MODEL_CONTEXT);

    @Test
    void enterStructureFindsAddressBook() {
        final var addressBook = stack.enterStructure(ADDRESS_BOOK);
        assertNotNull(addressBook);
        assertFalse(stack.isEmpty());
        assertSame(addressBook, stack.currentStatement());
        final var module = stack.currentModule();
        assertNotNull(module);
        assertEquals(Unqualified.of("odl-example-address-book"), module.argument());
        // FIXME: should be true
        assertFalse(stack.inInstantiatedContext());
    }

    @Test
    void enterStructureFailsWhenNotEmpty() {
        assertNotNull(stack.enterStructure(ADDRESS_BOOK));

        final var ex = assertThrows(IllegalStateException.class, () -> stack.enterStructure(ADDRESS_BOOK));
        assertEquals("Cannot lookup structure in a non-empty stack", ex.getMessage());
    }

    @Test
    void enterStructureFailsWhenBadModule() {
        final var ex = assertThrows(IllegalArgumentException.class,
            () -> stack.enterStructure(QName.create("bad", "address-book")));
        assertEquals("Module for QNameModule{ns=bad} not found", ex.getMessage());
    }

    @Test
    void enterStructureFailsWhenBadName() {
        final var ex = assertThrows(IllegalArgumentException.class,
            () -> stack.enterStructure(QName.create(ADDRESS_BOOK, "bad")));
        assertEquals("structure bad not present in QNameModule{ns=urn:test.example.address.book}", ex.getMessage());
    }

    @Test
    void addressBookFindsData() {
        final var addressBook = stack.enterStructure(ADDRESS_BOOK);
        assertNotNull(addressBook);
        final var address = assertInstanceOf(ListEffectiveStatement.class,
            stack.enterDataTree(QName.create(ADDRESS_BOOK, "address")));
        final var last = assertInstanceOf(LeafEffectiveStatement.class,
            stack.enterDataTree(QName.create(ADDRESS_BOOK, "last")));
        assertSame(last, stack.exitToDataTree());
        final var county = assertInstanceOf(LeafEffectiveStatement.class, stack.enterDataTree(COUNTY));
        assertSame(county, stack.exitToDataTree());
        assertSame(address, stack.exitToDataTree());
        assertSame(addressBook, stack.exit());
    }

    @Test
    void toSchemaNodeIdentifierFailsInStructure() {
        assertNotNull(stack.enterStructure(ADDRESS_BOOK));
        final var ex = assertThrows(IllegalStateException.class, stack::toSchemaNodeIdentifier);
        assertEquals("""
            Cannot convert uninstantiated context SchemaInferenceStack{path=[StructureEffectiveStatementImpl{argument=\
            (urn:test.example.address.book)address-book}]}""", ex.getMessage());
    }

    @Test
    void toSchemaTreeInferenceFailsInStructure() {
        assertNotNull(stack.enterStructure(ADDRESS_BOOK));
        final var ex = assertThrows(IllegalStateException.class, stack::toSchemaTreeInference);
        assertEquals("""
            Cannot convert uninstantiated context SchemaInferenceStack{path=[StructureEffectiveStatementImpl{argument=\
            (urn:test.example.address.book)address-book}]}""", ex.getMessage());
    }
}
