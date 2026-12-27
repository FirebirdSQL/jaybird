// SPDX-FileCopyrightText: Copyright 2021-2026 Mark Rotteveel
// SPDX-License-Identifier: LGPL-2.1-or-later OR BSD-3-Clause
package org.firebirdsql.gds.ng.wire.crypt;

import org.jspecify.annotations.Nullable;

/**
 * Interface for the encryption/decryption session config for wire protocol encryption for a specific plugin.
 *
 * @author Mark Rotteveel
 * @since 5
 */
public interface CryptSessionConfig extends AutoCloseable {

    /**
     * @return Encryption identifier
     */
    EncryptionIdentifier encryptionIdentifier();

    /**
     * @return Encryption key
     */
    byte[] encryptKey();

    /**
     * @return Decryption key
     */
    byte[] decryptKey();

    /**
     * @return Plugin-specific data (can be {@code null})
     */
    byte @Nullable [] specificData();

    /**
     * Clears (e.g. zeroes out) the keys and specific data
     */
    @Override
    void close();

    /**
     * Creates a crypt session config for a type symmetric plugin.
     *
     * @param pluginSpecificData
     *         plugin specific data for a type Symmetric key
     * @param sessionKey
     *         session key (non-{@code null})
     * @return crypt session config
     */
    static CryptSessionConfig symmetric(KnownServerKey.PluginSpecificData pluginSpecificData, byte[] sessionKey) {
        EncryptionIdentifier encryptionIdentifier = pluginSpecificData.encryptionIdentifier();
        if (encryptionIdentifier.isTypeSymmetric()) {
            byte[] specificData = pluginSpecificData.specificData();
            int wireCryptVersion = pluginSpecificData.wireCryptVersion();
            return new CryptSessionConfigImpl(
                    encryptionIdentifier,
                    SymmetricDirection.TO_SERVER.deriveKey(wireCryptVersion, sessionKey),
                    SymmetricDirection.TO_CLIENT.deriveKey(wireCryptVersion, sessionKey),
                    specificData);
        } else {
            throw new IllegalArgumentException(
                    "Wrong type for encryption identifier. Expected 'Symmetric/*', was '" + encryptionIdentifier + "'");
        }
    }

}
