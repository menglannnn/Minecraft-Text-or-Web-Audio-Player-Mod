package com.example.examplemod.client;

import com.example.examplemod.Constants;
import com.mojang.text2speech.Narrator;
import javazoom.jl.player.Player;

import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.util.List;

public class LocalMediaManager {

    private static Player currentPlayer = null;
    private static Thread playerThread = null;
    private static Thread textThread = null;
    private static File currentFile = null;
    private static volatile boolean isPaused = false;
    private static volatile boolean isStopped = false;
    private static List<String> textLines = null;
    private static int currentTextLine = 0;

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
            Constants.LOG.info("Reading text file: {}", file.getName());
            stopAudio();
            textLines = Files.readAllLines(file.toPath());
            currentTextLine = 0;
            isPaused = false;
            isStopped = false;

            textThread = new Thread(() -> {
                Narrator narrator = Narrator.getNarrator();
                narrator.clear();
                
                while (!isStopped && textLines != null && currentTextLine < textLines.size()) {
                    if (isPaused) {
                        try {
                            Thread.sleep(100);
                        } catch (InterruptedException ignored) {}
                        continue;
                    }

                    String line = textLines.get(currentTextLine).trim();
                    if (!line.isEmpty()) {
                        narrator.say(line, true);
                        // Estimate wait time (300ms per character roughly)
                        int waitTime = Math.max(1000, line.length() * 300);
                        try {
                            // Check pause/stop status periodically during wait
                            for (int i = 0; i < waitTime / 100; i++) {
                                if (isStopped) break;
                                if (isPaused) {
                                    narrator.clear(); // Interrupt current speech
                                    break;
                                }
                                Thread.sleep(100);
                            }
                        } catch (InterruptedException ignored) {}
                    }
                    
                    if (!isPaused && !isStopped) {
                        currentTextLine++;
                    }
                }
            });
            textThread.setDaemon(true);
            textThread.start();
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
        isStopped = false;
        playerThread = new Thread(() -> {
            try (FileInputStream fis = new FileInputStream(currentFile)) {
                currentPlayer = new javazoom.jl.player.Player(fis);
                while (!isStopped) {
                    if (isPaused) {
                        Thread.sleep(100);
                        continue;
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

    public static void playUrl(String urlString) {
        Constants.LOG.info("Playing URL: {}", urlString);
        stopAudio();
        isPaused = false;
        isStopped = false;
        
        // Parse Netease Cloud Music URL (e.g., https://music.163.com/#/song?id=12345)
        if (urlString.contains("music.163.com") && urlString.contains("id=")) {
            try {
                String id = urlString.split("id=")[1].split("&")[0];
                urlString = "http://music.163.com/song/media/outer/url?id=" + id + ".mp3";
                Constants.LOG.info("Parsed Netease Cloud Music URL: {}", urlString);
            } catch (Exception e) {
                Constants.LOG.error("Failed to parse Netease Cloud Music URL", e);
            }
        }

        final String finalUrl = urlString;
        playerThread = new Thread(() -> {
            try {
                // ...
                java.net.URL url = new java.net.URL(finalUrl);
                java.net.HttpURLConnection connection = (java.net.HttpURLConnection) url.openConnection();
                connection.setRequestProperty("User-Agent", "Mozilla/5.0");
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                
                try (java.io.InputStream is = connection.getInputStream()) {
                    currentPlayer = new javazoom.jl.player.Player(is);
                    while (!isStopped) {
                        if (isPaused) {
                            Thread.sleep(100);
                            continue;
                        }
                        if (currentPlayer == null || !currentPlayer.play(1)) {
                            break;
                        }
                    }
                }
            } catch (Exception e) {
                Constants.LOG.error("Failed to play URL audio", e);
            }
        });
        playerThread.setDaemon(true);
        playerThread.start();
    }

    public static void pauseAudio() {
        isPaused = true;
        // Stop TTS
        try {
            Narrator.getNarrator().clear();
        } catch (Exception ignored) {}
    }

    public static void resumeAudio() {
        isPaused = false;
    }

    public static void stopAudio() {
        isStopped = true;
        isPaused = false;
        try {
            Narrator.getNarrator().clear();
        } catch (Exception ignored) {}
        
        if (currentPlayer != null) {
            currentPlayer.close();
            currentPlayer = null;
        }
        if (playerThread != null) {
            playerThread.interrupt();
            playerThread = null;
        }
        if (textThread != null) {
            textThread.interrupt();
            textThread = null;
        }
    }
}
