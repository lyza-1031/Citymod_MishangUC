package com.xbzstudio.cmcompat;

import net.minecraft.util.Identifier;

/** Version-specific Identifier factory (1.21.1 API). */
public final class Ids {
    private Ids() {}

    public static Identifier of(String namespace, String path) {
        return Identifier.of(namespace, path);
    }
}
