/*
 * Copyright (c) 2021 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.binding.contract;

import static com.google.common.base.Verify.verify;
import static java.util.Objects.requireNonNull;

import org.eclipse.jdt.annotation.NonNullByDefault;

/**
 * Classification of YANG statements by their Java Language Specification mapping preferences. These are based on
 * <a href="https://www.rfc-editor.org/rfc/rfc7950#section-6.2.1">YANG statement namespaces</a> and on synthetic binding
 * contract naming.
 */
@NonNullByDefault
public enum StatementNamespace {
    // keep synthetics here, each allocating a suitable suffix:

    /**
     * The namespace for a {@code module}'s data root interface. This typically does not conflict, but could in case of
     * <pre>{@code
     *     module foo { // results in FooData
     *       container foo-data; // results in FooData as well
     *     }
     * }</pre>
     * In this case the module-derived FooData gets shifted to {@code $D}.
     */
    DATA_ROOT("$D", true),

    // keep standard namespaces here, each allocating a one-letter suffix:

    /**
     * The namespace of all {@code feature} statements, bullet 3.
     */
    FEATURE("$F"),
    /**
     * The namespace of all {@code identity} statements, bullet 4.
     */
    IDENTITY("$I"),
    /**
     * The namespace of all {@code typedef} statements, bullet 5.
     */
    TYPEDEF("$T"),
    /**
     * The namespace of all {@code grouping} statements, bullet 6.
     */
    GROUPING("$G"),

    // keep per-statement assignments here, each allocating a two-letter suffix:

    /**
     * The namespace for {@code augment} and {@code sx:augment-structure} statements.
     */
    AUGMENT("$AU", true),
    /**
     * The namespace for {@code action} statement.
     */
    ACTION("$AC", true),
    /**
     * The namespace for {@code anydata} statement.
     */
    ANYDATA("$AD", true),
    /**
     * The namespace for {@code anyxml} statement.
     */
    ANYXML("$AX", true),
    /**
     * The namespace for {@code case} statement.
     */
    CASE("$CA", true),
    /**
     * The namespace for {@code choice} statement.
     */
    CHOICE("$CH", true),
    /**
     * The namespace for {@code container} statement.
     */
    CONTAINER("$CO", true),
    /**
     * The namespace for {@code input} statement.
     */
    INPUT("$IP", true),
    /**
     * The namespace for {@code leaf} statement.
     */
    LEAF("$LE", true),
    /**
     * The namespace for {@code leaf-list} statement.
     */
    LEAF_LIST("$LL", true),
    /**
     * The namespace for {@code list} statement.
     */
    LIST("$LI", true),
    /**
     * The namespace for a {@code list}'s {@code key} statement. This typically does not conflict, but could in case of
     * <pre>{@code
     *   module foo {
     *     list foo { // results Foo
     *       key bar;  // triggers FooKey as a sibling to Foo
     *       leaf bar {
     *         type string;
     *       }
     *     }
     *
     *     container foo-key; // results in FooKey
     *   }
     * }</pre>
     * In this case the key-derived FooKey gets shifted to {@code $KE}.
     */
    KEY("$KE", true),
    /**
     * The namespace for {@code notification} statement.
     */
    NOTIFICATION("$NO", true),
    /**
     * The namespace for {@code output} statement.
     */
    OUTPUT("$OU", true),
    /**
     * The namespace for {@code rpc} statement.
     */
    RPC("$RP", true),
    /**
     * The namespace for {@code sx:structure} statement.
     */
    STRUCTURE("$SX", true),
    /**
     * The namespace of all RFC8040 {@code rc:yang-data} statements. These sit outside of the usual YANG statement
     * namespaces, but may overlap in the usual case when template names conform to YANG {@code identifier} rules.
     */
    YANG_DATA("$YD");

    private final String suffix;
    private final boolean resistant;

    StatementNamespace(final String suffix) {
        this(suffix, false);
    }

    StatementNamespace(final String suffix, final boolean resistant) {
        verify(!suffix.isEmpty());
        this.suffix = requireNonNull(suffix);
        this.resistant = resistant;
    }

    /**
     * {@return the namespace-unique suffix}
     */
    public String suffix() {
        return suffix;
    }

    /**
     * {@return {@code true} if this namespace should resist being pushed out of camel-case-based name}
     */
    public boolean resistant() {
        return resistant;
    }
}
