/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.concepts.spring;

import com.google.common.annotations.VisibleForTesting;
import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Global configuration of {@code org.opendaylight.yangtools.concepts} classes.
 *
 * @param prettyTreeIndent the number of blank spaces to use as indentation
 * @since 17.0.0
 */
@ConfigurationProperties(prefix = "org.opendaylight.yangtools.concepts")
@ConfigurationPropertiesScan
public record ConceptsProperties(
    @DefaultValue(DEFAULT_PRETTY_TREE_INDENT) @Min(1) int prettyTreeIndent) {
    @VisibleForTesting
    public static final String DEFAULT_PRETTY_TREE_INDENT = "4";
}
