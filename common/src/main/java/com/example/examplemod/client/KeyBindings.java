package com.example.examplemod.client;

import com.example.examplemod.client.gui.AudioPlayerScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public class KeyBindings {

    public static final String KEY_CATEGORY_AUDIOPLAYER = "key.category.audioplayer";
    public static final String KEY_OPEN_UI = "key.audioplayer.open_ui";

    public static final KeyMapping OPEN_UI_KEY = new KeyMapping(
            KEY_OPEN_UI,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            KEY_CATEGORY_AUDIOPLAYER
    );

    public static void handleKeyInput() {
        while (OPEN_UI_KEY.consumeClick()) {
            Minecraft.getInstance().setScreen(new AudioPlayerScreen());
        }
    }
}
