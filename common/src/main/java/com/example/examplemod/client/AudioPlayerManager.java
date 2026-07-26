package com.example.examplemod.client;

import com.example.examplemod.Constants;
import net.minecraft.client.Minecraft;

import java.io.File;

public class AudioPlayerManager {

    public static File getAudioPlayerDir() {
        File gameDir = Minecraft.getInstance().gameDirectory;
        File audioPlayerDir = new File(gameDir, "audioplayer");
        if (!audioPlayerDir.exists()) {
            if (audioPlayerDir.mkdirs()) {
                Constants.LOG.info("Created audioplayer directory at {}", audioPlayerDir.getAbsolutePath());
            } else {
                Constants.LOG.error("Failed to create audioplayer directory at {}", audioPlayerDir.getAbsolutePath());
            }
        }
        return audioPlayerDir;
    }

    public static void init() {
        getAudioPlayerDir();
    }
}
