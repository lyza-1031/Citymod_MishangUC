package com.xbzstudio.cmcompat;

import net.minecraft.util.Identifier;

/** Version-specific Identifier factory (1.20.1 API). */
public final class Ids {
    private Ids() {}

    public static Identifier of(String namespace, String path) {
        return new Identifier(namespace, path);
    }
}
