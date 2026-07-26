package com.example.examplemod.client;

import com.example.examplemod.Constants;
import com.mojang.text2speech.Narrator;
import javazoom.jl.player.Player;

import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Files;

public class LocalMediaManager {

    private static Player currentPlayer = null;
    private static Thread playerThread = null;
    private static File currentFile = null;
    private static final Object pauseLock = new Object();
    private static boolean isPaused = false;

    public static void playOrReadFile(File file) {
        if (file == null || !file.exists()) {
            return;
        }

        String name = file.getName().toLowerCase();
        if (name.endsWith(".txt")) {
            readTextFile(file);
        } else if (name.endsWith(".mp3")) {
            playAudioFile(file);
        }
    }

    private static void readTextFile(File file) {
        try {
            String content = Files.readString(file.toPath());
            Narrator narrator = Narrator.getNarrator();
            narrator.clear();
            narrator.say(content, true);
            Constants.LOG.info("Reading text file: {}", file.getName());
        } catch (Exception e) {
            Constants.LOG.error("Failed to read text file", e);
        }
    }

    private static void playAudioFile(File file) {
        Constants.LOG.info("Playing MP3 audio file: {}", file.getName());
        stopAudio();
        currentFile = file;
        startPlayback();
    }

    private static void startPlayback() {
        if (currentFile == null) return;
        isPaused = false;
        playerThread = new Thread(() -> {
            try (FileInputStream fis = new FileInputStream(currentFile)) {
                currentPlayer = new Player(fis);
                while (true) {
                    synchronized (pauseLock) {
                        if (isPaused) {
                            pauseLock.wait();
                        }
                    }
                    if (currentPlayer == null || !currentPlayer.play(1)) {
                        break;
                    }
                }
            } catch (Exception e) {
                Constants.LOG.error("Failed to play MP3 file", e);
            }
        });
        playerThread.setDaemon(true);
        playerThread.start();
    }

    public static void pauseAudio() {
        isPaused = true;
        // 尝试停止 TTS
        try {
            Narrator.getNarrator().clear();
        } catch (Exception ignored) {}
    }

    public static void resumeAudio() {
        synchronized (pauseLock) {
            isPaused = false;
            pauseLock.notifyAll();
        }
    }

    public static void stopAudio() {
        isPaused = false;
        if (currentPlayer != null) {
            currentPlayer.close();
            currentPlayer = null;
        }
        if (playerThread != null) {
            playerThread.interrupt();
            playerThread = null;
        }
    }
}
