/*
 * SPDX-FileCopyrightText: Copyright 2026 Mark Rotteveel
 * SPDX-License-Identifier: LGPL-2.1-or-later
 */
package org.firebirdsql.gds.ng.wire.crypt;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import static org.firebirdsql.gds.impl.wire.WireProtocolConstants.WIRECRYPT_VERSION2;

/**
 * Encryption direction for a <i>Symmetric</i> type key.
 *
 * @since 5.0.14
 */
enum SymmetricDirection {

    TO_CLIENT("ClientDirection"),
    TO_SERVER("ServerDirection");

    private final String v2Salt;

    SymmetricDirection(String v2Salt) {
        this.v2Salt = v2Salt;
    }

    /**
     * Derives the key for this direction.
     *
     * @param wireCryptVersion
     *         wire crypt version
     * @param sessionKey
     *         session key
     * @return key for direction (NOTE: if {@code wireCryptVersion < 2}, {@code sessionKey} is returned as-is)
     */
    byte[] deriveKey(int wireCryptVersion, byte[] sessionKey) {
        if (wireCryptVersion < WIRECRYPT_VERSION2) return sessionKey;
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(v2Salt.getBytes(StandardCharsets.ISO_8859_1));
            return digest.digest(sessionKey);
        } catch (NoSuchAlgorithmException e) {
            // Should not happen in practice
            throw new IllegalStateException("Cannot produce a SHA-256 hash", e);
        }
    }

}
