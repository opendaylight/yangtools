/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.yang.data.api.schema;

import static java.util.Objects.requireNonNull;

import java.io.IOException;
import java.util.Base64;
import java.util.Locale;
import org.eclipse.jdt.annotation.NonNullByDefault;
import org.eclipse.jdt.annotation.Nullable;
import org.opendaylight.yangtools.concepts.Immutable;
import org.opendaylight.yangtools.concepts.PrettyTree;
import org.opendaylight.yangtools.concepts.PrettyTreeAware;
import org.opendaylight.yangtools.yang.common.CanonicalValue;
import org.opendaylight.yangtools.yang.common.QName;
import org.opendaylight.yangtools.yang.common.QNameModule;

@NonNullByDefault
abstract sealed class NormalizedDataPrettyTree extends PrettyTree implements Immutable
        permits NormalizedNodePrettyTree, NormalizedYangDataPrettyTree, NormalizedStructurePrettyTree {
    @Override
    public final Appendable appendTo(final Appendable appendable, final int depth) throws IOException {
        if (depth < 0) {
            throw new IllegalArgumentException("negative depth");
        }
        appendToImpl(requireNonNull(appendable), depth);
        return appendable;
    }

    abstract void appendToImpl(Appendable sb, int depth) throws IOException;

    static final void appendNode(final Appendable sb, final int depth, final @Nullable QNameModule parent,
            final NormalizedNode node) throws IOException {
        appendQualified(sb, depth, parent, node.name().getNodeType(), node);
    }

    static final void appendQualified(final Appendable sb, final int depth, final @Nullable QNameModule parentNamespace,
            final QName name, final NormalizedData data) throws IOException {
        appendRaw(sb, depth, parentNamespace, name.getModule(), name.getLocalName(), data);
    }

    static final void appendRaw(final Appendable sb, final int depth, final @Nullable QNameModule parent,
            final QNameModule current, final String localName, final NormalizedData data) throws IOException {
        // indent and short contract name
        appendIndent(sb, depth);
        final var contract = data.contract().getSimpleName();
        sb.append(contract.toLowerCase(Locale.ROOT).charAt(0)).append(contract, 1, contract.length()).append(' ');

        // optional namespace and name
        if (!current.equals(parent)) {
            sb.append('(').append(current.namespace().toString());
            final var rev = current.revision();
            if (rev != null) {
                sb.append('@').append(rev.toString());
            }
            sb.append(')');
        }
        sb.append(localName).append(' ');

        // body, potentially recursive
        switch (data) {
            case NormalizedContainer<?> container -> appendContainer(sb, depth, current, container);
            case ForeignDataNode<?> foreign -> appendForeign(sb, depth, current, foreign);
            case ValueNode<?> value -> appendValue(sb, depth, current, value);
        }
    }

    private static void appendContainer(final Appendable sb, final int depth, final QNameModule parent,
            final NormalizedContainer<?> container) throws IOException {
        sb.append("= {");

        final var it = container.body().iterator();
        if (it.hasNext()) {
            final int childIndent = depth + 1;
            do {
                appendNode(sb.append('\n'), childIndent, parent, it.next());
            } while (it.hasNext());

            appendIndent(sb.append('\n'), depth);
        }
        sb.append('}');
    }

    private static void appendForeign(final Appendable sb, final int depth, final QNameModule parent,
            final ForeignDataNode<?> foreign) throws IOException {
        switch (foreign.body()) {
            case PrettyTreeAware body -> {
                appendIndent(body.prettyTree().appendTo(sb.append("= {\n"), depth + 1), depth);
                sb.append('}');
            }
            default -> sb.append("= (").append(foreign.bodyObjectModel().getName()).append(')');
        }
    }

    private static void appendValue(final Appendable sb, final int depth, final QNameModule parent,
            final ValueNode<?> value) throws IOException {
        sb.append("= ");
        final var body = value.body();
        switch (body) {
            case byte[] bytes -> sb.append("(byte[])").append(Base64.getEncoder().encodeToString(bytes));
            case CanonicalValue<?> val -> sb.append(val.toCanonicalString());
            // TODO: do some escaping: '\r' '\n' '"' '\\' to make things even more zazzy
            case String str -> sb.append('"').append(str).append('"');
            case CharSequence csq -> sb.append(csq);
            default -> sb.append(body.toString());
        }
    }
}
