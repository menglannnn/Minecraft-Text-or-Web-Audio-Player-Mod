package com.example.examplemod.client.gui;

import com.example.examplemod.Constants;
import com.example.examplemod.client.AudioPlayerManager;
import com.example.examplemod.client.FileDialogHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

import net.minecraft.client.Minecraft;
import org.watermedia.api.player.videolan.VideoPlayer;

public class AudioPlayerScreen extends Screen {

    private EditBox urlEditBox;
    private Button selectFileButton;
    private Button refreshButton;
    private Button playButton;
    private Button pauseButton;
    private Button resumeButton;
    private AudioFileListWidget fileList;
    private VideoPlayer videoPlayer;
    
    public AudioPlayerScreen() {
        super(Component.translatable("gui.audioplayer.title"));
    }

    @SuppressWarnings("null")
    @Override
    protected void init() {
        super.init();
        
        if (this.videoPlayer == null) {
            // org.watermedia.api.player.PlayerAPI is needed for VideoPlayer constructor
            java.util.concurrent.Executor glExecutor = runnable -> com.mojang.blaze3d.systems.RenderSystem.recordRenderCall(runnable::run);
            this.videoPlayer = new VideoPlayer(org.watermedia.api.player.PlayerAPI.getFactory(), glExecutor);
        }

        int margin = 10;
        int yOffset = margin;

        // Section 1: File Management (Top)
        this.selectFileButton = Button.builder(Component.translatable("gui.audioplayer.select_file"), button -> {
            String path = FileDialogHelper.openFileDialog();
            if (path != null) {
                try {
                    File src = new File(path);
                    File dest = new File(AudioPlayerManager.getAudioPlayerDir(), src.getName());
                    Files.copy(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    if (this.fileList != null) {
                        this.fileList.refreshList(AudioPlayerManager.getAudioPlayerDir());
                    }
                } catch (Exception e) {
                    Constants.LOG.error("Failed to copy file", e);
                }
            }
        }).bounds(margin, yOffset, 120, 20).build();
        this.addRenderableWidget(this.selectFileButton);

        this.refreshButton = Button.builder(Component.translatable("gui.audioplayer.refresh"), button -> {
            if (this.fileList != null) {
                this.fileList.refreshList(AudioPlayerManager.getAudioPlayerDir());
            }
        }).bounds(margin + 130, yOffset, 80, 20).build();
        this.addRenderableWidget(this.refreshButton);

        yOffset += 30;

        // Section 2: Web Media Control (Middle)
        this.urlEditBox = new EditBox(this.font, margin, yOffset, this.width - 2 * margin, 20, Component.literal("URL"));
        this.urlEditBox.setMaxLength(2048);
        this.urlEditBox.setHint(Component.translatable("gui.audioplayer.url_prompt"));
        this.addRenderableWidget(this.urlEditBox);

        yOffset += 25;

        this.playButton = Button.builder(Component.translatable("gui.audioplayer.play"), button -> {
            String url = this.urlEditBox.getValue().trim();
            if (!url.isEmpty()) {
                Constants.LOG.info("Play URL: {}", url);
                
                // 判断是纯音频还是视频
                if (url.endsWith(".mp3") || url.contains("music.163.com")) {
                    if (this.videoPlayer != null) {
                        this.videoPlayer.pause();
                    }
                    com.example.examplemod.client.LocalMediaManager.playUrl(url);
                } else {
                    com.example.examplemod.client.LocalMediaManager.stopAudio();
                    try {
                        if (this.videoPlayer != null) {
                            Constants.LOG.info("Starting VideoPlayer with URL: {}", url);
                            this.videoPlayer.start(new java.net.URI(url));
                        } else {
                            Constants.LOG.error("VideoPlayer is null!");
                        }
                    } catch (Exception e) {
                        Constants.LOG.error("Failed to play video", e);
                    }
                }
            }
        }).bounds(margin, yOffset, 60, 20).build();
        this.addRenderableWidget(this.playButton);

        this.pauseButton = Button.builder(Component.translatable("gui.audioplayer.pause"), button -> {
            Constants.LOG.info("Pause media");
            com.example.examplemod.client.LocalMediaManager.pauseAudio();
            if (this.videoPlayer != null) {
                this.videoPlayer.pause();
            }
        }).bounds(margin + 70, yOffset, 60, 20).build();
        this.addRenderableWidget(this.pauseButton);

        this.resumeButton = Button.builder(Component.translatable("gui.audioplayer.resume"), button -> {
            Constants.LOG.info("Resume media");
            com.example.examplemod.client.LocalMediaManager.resumeAudio();
            if (this.videoPlayer != null) {
                this.videoPlayer.play();
            }
        }).bounds(margin + 140, yOffset, 60, 20).build();
        this.addRenderableWidget(this.resumeButton);

        yOffset += 30;

        // Section 3: Local Folder Contents (Bottom)
        if (this.minecraft != null) {
            this.fileList = new AudioFileListWidget(this.minecraft, this.width, this.height, yOffset, this.height - margin, 20);
            this.addRenderableWidget(this.fileList);
            this.fileList.refreshList(AudioPlayerManager.getAudioPlayerDir());
        }
    }

    @SuppressWarnings("null")
    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        
        // Render web video
        if (this.videoPlayer != null && this.videoPlayer.isValid()) {
            int videoWidth = 240;
            int videoHeight = 135; // 16:9 ratio
            int videoX = this.width - videoWidth - 20;
            int videoY = 40;
            
            int textureId = this.videoPlayer.texture();
            if (textureId != -1 && textureId != 0) {
                com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                com.mojang.blaze3d.systems.RenderSystem.setShaderTexture(0, textureId);
                // Render native OpenGL texture directly
                com.mojang.blaze3d.systems.RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionTexShader);
                com.mojang.blaze3d.vertex.BufferBuilder bufferbuilder = com.mojang.blaze3d.vertex.Tesselator.getInstance().getBuilder();
                bufferbuilder.begin(com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX);
                
                // UV coordinates may be flipped vertically depending on the texture
                bufferbuilder.vertex(videoX, videoY + videoHeight, 0.0D).uv(0.0F, 1.0F).endVertex();
                bufferbuilder.vertex(videoX + videoWidth, videoY + videoHeight, 0.0D).uv(1.0F, 1.0F).endVertex();
                bufferbuilder.vertex(videoX + videoWidth, videoY, 0.0D).uv(1.0F, 0.0F).endVertex();
                bufferbuilder.vertex(videoX, videoY, 0.0D).uv(0.0F, 0.0F).endVertex();
                
                com.mojang.blaze3d.vertex.Tesselator.getInstance().end();
            }
            
            if (this.videoPlayer.isPaused()) {
                guiGraphics.drawCenteredString(this.font, "PAUSED", videoX + videoWidth / 2, videoY + videoHeight / 2, 0xFF0000);
            }
        }
        
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 5, 0xFFFFFF);
    }

    @Override
    public void onClose() {
        if (this.videoPlayer != null) {
            // Release resources in main render thread to avoid OpenGL context errors
            final VideoPlayer playerToRelease = this.videoPlayer;
            this.videoPlayer = null;
            com.mojang.blaze3d.systems.RenderSystem.recordRenderCall(() -> {
                    try {
                        playerToRelease.release();
                    } catch (Exception e) {
                        Constants.LOG.error("Failed to release VideoPlayer", e);
                    }
                });
        }
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // 如果输入框处于焦点状态且按下了回车键，则模拟点击播放按钮
        if (this.urlEditBox.isFocused() && (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER || keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_KP_ENTER)) {
            this.playButton.onPress();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
