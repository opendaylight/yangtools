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
import org.opendaylight.yang.gen.v1.urn.test.example.address.book.norev.AddressBook;
import org.opendaylight.yang.gen.v1.urn.test.example.address.book.norev.AddressBookBuilder;
import org.opendaylight.yang.gen.v1.urn.test.example.address.book.norev.address.book.AddressBuilder;
import org.opendaylight.yang.gen.v1.urn.test.example.error.info.norev.ExampleErrorInfo;
import org.opendaylight.yang.gen.v1.urn.test.example.error.info.norev.ExampleErrorInfoBuilder;
import org.opendaylight.yangtools.binding.Structure;
import org.opendaylight.yangtools.binding.lib.AbstractAugmentable;
import org.opendaylight.yangtools.binding.util.BindingMap;
import org.opendaylight.yangtools.yang.common.Uint32;

class YT1731Test {
    @Test
    void exampleErrorInfoIsGenerated() {
        final var exampleErrorInfo = new ExampleErrorInfoBuilder().setErrorCode(Uint32.TEN).build();
        assertInstanceOf(Structure.class, exampleErrorInfo);
        assertSame(ExampleErrorInfo.class, exampleErrorInfo.implementedInterface());
        assertInstanceOf(AbstractAugmentable.class, exampleErrorInfo);
        assertEquals(Uint32.TEN, exampleErrorInfo.getErrorCode());
        assertEquals(Map.of(), exampleErrorInfo.augmentations());
        assertEquals("ExampleErrorInfo{errorCode=10}", exampleErrorInfo.toString());
    }

    @Test
    void addressBookIsGenerated() {
        final var addressBook = new AddressBookBuilder()
            .setAddress(BindingMap.ordered(
                new AddressBuilder()
                    .setFirst("Ron")
                    .setLast("Obvious")
                    .setCity("Neaps End")
                    // FIXME: YANGTOOLS-1731: add augmentation
                    .build(),
                new AddressBuilder()
                    .setFirst("Luigi")
                    .setLast("Vercotti")
                    .setCity("London")
                    // FIXME: YANGTOOLS-1731: add augmentation
                    .build()))
            .build();
        assertInstanceOf(Structure.class, addressBook);
        assertSame(AddressBook.class, addressBook.implementedInterface());
        assertEquals(Map.of(), addressBook.augmentations());
        assertEquals("""
            AddressBook{address={AddressKey{last=Obvious, first=Ron}=Address{city=Neaps End, first=Ron, last=Obvious}, \
            AddressKey{last=Vercotti, first=Luigi}=Address{city=London, first=Luigi, last=Vercotti}}}""",
            addressBook.toString());
    }
}
