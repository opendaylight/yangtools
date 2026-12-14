/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.binding;

/**
 * A {@link ParentObject} which represents a {@code sx:structure}.
 *
 * @param <T> concrete container type
 * @since 16.2.0
 */
public non-sealed interface Structure<T extends Structure<T>> extends Augmentable<T>, ParentObject<T> {
    // nothing else
}
