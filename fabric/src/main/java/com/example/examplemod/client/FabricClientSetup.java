package com.example.examplemod.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;

public class FabricClientSetup implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        AudioPlayerManager.init();
        
        KeyBindingHelper.registerKeyBinding(KeyBindings.OPEN_UI_KEY);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            KeyBindings.handleKeyInput();
        });
    }
}
