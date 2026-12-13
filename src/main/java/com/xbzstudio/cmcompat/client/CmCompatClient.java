package com.xbzstudio.cmcompat.client;

import net.fabricmc.api.ClientModInitializer;

/** Client entrypoint: registers the text renderer used by Citymod sign block entities. */
public final class CmCompatClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CmCompatSignRenderer.register();
    }
}
