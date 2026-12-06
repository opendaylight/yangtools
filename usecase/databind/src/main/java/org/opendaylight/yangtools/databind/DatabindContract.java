/*
 * Copyright (c) 2026 PANTHEON.tech, s.r.o. and others.  All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v1.0 which accompanies this distribution,
 * and is available at http://www.eclipse.org/legal/epl-v10.html
 */
package org.opendaylight.yangtools.databind;

import com.google.errorprone.annotations.DoNotMock;
import org.eclipse.jdt.annotation.NonNullByDefault;

/**
 * A contract related to a single {@link DatabindContext}.
 *
 * @since 16.2.0
 */
@DoNotMock
@NonNullByDefault
public interface DatabindContract {
    /**
     * {@return the {@link DatabindContext} of this contract}
     */
    DatabindContext databind();

    /**
     * {@return the contract class}
     */
    Class<? extends DatabindContract> databindContract();
}
