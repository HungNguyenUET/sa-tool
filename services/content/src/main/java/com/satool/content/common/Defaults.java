package com.satool.content.common;

import java.util.UUID;

/**
 * MVP runs with a single workspace and a single author.
 * Replaced by values from the verified JWT once identity-service is wired in (ADR-0002).
 */
public final class Defaults {

    public static final UUID WORKSPACE_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    public static final UUID AUTHOR_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    public static final String DEFAULT_LOCALE = "vi";

    private Defaults() {
    }
}
