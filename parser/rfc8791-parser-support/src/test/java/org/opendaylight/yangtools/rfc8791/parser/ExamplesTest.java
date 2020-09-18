/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.rfc8791.parser;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.opendaylight.yangtools.rfc8791.testlib.Assertions.assertEffectiveModel;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.opendaylight.yangtools.rfc8791.model.api.AugmentStructureEffectiveStatement;
import org.opendaylight.yangtools.rfc8791.model.api.StructureEffectiveStatement;
import org.opendaylight.yangtools.yang.common.QName;
import org.opendaylight.yangtools.yang.model.api.EffectiveModelContext;
import org.opendaylight.yangtools.yang.model.api.LeafSchemaNode;
import org.opendaylight.yangtools.yang.model.api.ListSchemaNode;
import org.opendaylight.yangtools.yang.model.api.stmt.LeafEffectiveStatement;
import org.opendaylight.yangtools.yang.model.api.stmt.ListEffectiveStatement;

/**
 * Test handling of examples in RFC8791 appendices.
 */
class ExamplesTest {
    private static final QName ADDRESS = QName.create("urn:example:example-module", "address");
    private static final QName COUNTY = QName.create("urn:example:example-module-aug", "county");
    private static final QName ERROR_CODE = QName.create("urn:example:example-error-info", "error-code");

    // see https://www.rfc-editor.org/info/rfc8791/#section-a.1
    private static final String EXAMPLE_MODULE = """
        module example-module {
          yang-version 1.1;
          namespace "urn:example:example-module";
          prefix exm;

          import ietf-yang-structure-ext { prefix sx; }

          sx:structure address-book {
            list address {
              key "last first";
              leaf last {
                type string;
                description "Last name";
              }
              leaf first {
                type string;
                description "First name";
              }
              leaf street {
                type string;
                description "Street name";
              }
              leaf city {
                type string;
                description "City name";
              }
              leaf state {
                type string;
                description "State name";
              }
            }
          }
        }""";
    // see https://www.rfc-editor.org/info/rfc8791/#section-a.2
    private static final String EXAMPLE_MODULE_AUG = """
        module example-module-aug {
          yang-version 1.1;
          namespace "urn:example:example-module-aug";
          prefix exma;

          import ietf-yang-structure-ext { prefix sx; }
          import example-module { prefix exm; }

          sx:augment-structure "/exm:address-book/exm:address" {
            leaf county {
              type string;
              description "County name";
            }
            leaf zipcode {
              type string;
              description "Postal zipcode";
            }
          }
        }""";

    // see https://www.rfc-editor.org/info/rfc8791/#section-a.5
    private static final String EXAMPLE_ERROR_INFO = """
        module example-error-info {
          yang-version 1.1;
          namespace "urn:example:example-error-info";
          prefix exei;

          import ietf-yang-structure-ext { prefix sx; }

          sx:structure my-example-error-info {
            leaf error-code {
              type uint32;
            }
          }
        }""";

    @Test
    void effectiveAppendix1() {
        final var address = assertAddress(assertEffectiveModel(EXAMPLE_MODULE)).toDataNodeContainer();
        assertEquals(5, address.getChildNodes().size());
        assertNotNull(address.dataChildByName(QName.create(ADDRESS, "last")));
        assertNotNull(address.dataChildByName(QName.create(ADDRESS, "first")));
        assertNotNull(address.dataChildByName(QName.create(ADDRESS, "street")));
        assertNotNull(address.dataChildByName(QName.create(ADDRESS, "city")));
        assertNotNull(address.dataChildByName(QName.create(ADDRESS, "state")));
    }

    @Test
    @Disabled("FIXME: augment not implemented yet")
    void effectiveAppendix2() {
        final var modelContext = assertEffectiveModel(EXAMPLE_MODULE, EXAMPLE_MODULE_AUG);

        final var exampleModuleAug = modelContext.lookupModule(COUNTY.getModule());
        assertNotNull(exampleModuleAug);
        final var augmentStructureNode = exampleModuleAug
            .findFirstEffectiveSubstatement(AugmentStructureEffectiveStatement.class)
            .orElseThrow().toDataNodeContainer();
        assertInstanceOf(LeafSchemaNode.class, augmentStructureNode.dataChildByName(COUNTY));
        assertInstanceOf(LeafSchemaNode.class, augmentStructureNode.dataChildByName(QName.create(COUNTY, "zipcode")));

        final var address = assertAddress(modelContext).toDataNodeContainer();
        assertEquals(7, address.getChildNodes().size());
        assertInstanceOf(LeafSchemaNode.class, address.dataChildByName(COUNTY));
        assertInstanceOf(LeafSchemaNode.class, address.dataChildByName(QName.create(COUNTY, "zipcode")));
    }

    private static ListEffectiveStatement assertAddress(final EffectiveModelContext modelContext) {
        final var extensions = modelContext.getExtensions();
        assertEquals(2, extensions.size());

        final var exampleModule = modelContext.lookupModule(ADDRESS.getModule());
        assertNotNull(exampleModule);

        final var addressBook = exampleModule.findFirstEffectiveSubstatement(StructureEffectiveStatement.class)
            .orElseThrow();
        assertEquals(QName.create(ADDRESS, "address-book"), addressBook.argument());
        return assertInstanceOf(ListSchemaNode.class, addressBook.toDataNodeContainer().dataChildByName(ADDRESS))
            .asEffectiveStatement();
    }

    @Test
    void effectiveAppendix5() {
        final var exampleErrorInfo = assertEffectiveModel(EXAMPLE_ERROR_INFO).lookupModule(ERROR_CODE.getModule());
        assertNotNull(exampleErrorInfo);

        final var myExampleErrorInfo =
            exampleErrorInfo.findFirstEffectiveSubstatement(StructureEffectiveStatement.class).orElseThrow();
        assertEquals(QName.create(ERROR_CODE, "my-example-error-info"), myExampleErrorInfo.argument());
        final var errorCode = assertInstanceOf(LeafEffectiveStatement.class,
            assertThat(myExampleErrorInfo.dataTreeNodes()).hasSize(1).element(0).actual());
        assertEquals(ERROR_CODE, errorCode.argument());
    }
}
