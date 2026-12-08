// SPDX-FileCopyrightText: Copyright 2026 Mark Rotteveel
// SPDX-License-Identifier: LGPL-2.1-or-later
package org.firebirdsql.common;

import java.io.File;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Tools for classpath related checks.
 */
public final class ClasspathHelper {

    private static final Pattern JAYBIRD_FBCLIENT_PATTERN =
            Pattern.compile("^fbclient-\\d\\.(?:\\d\\.)*\\d(?:-SNAPSHOT)?\\.jar$");

    private ClasspathHelper() {
        // no instances
    }

    /**
     * @return {@code true} if org.firebirdsql.jdbc:fbclient is on the classpath
     */
    public static boolean hasJaybirdFbClientJar() {
        return getClassPath().stream()
                .map(Path::of)
                .map(p -> p.getFileName().toString())
                .anyMatch(JAYBIRD_FBCLIENT_PATTERN.asPredicate());
    }

    private static List<String> getClassPath() {
        return Arrays.asList(System.getProperty("java.class.path").split(File.pathSeparator));
    }

}
