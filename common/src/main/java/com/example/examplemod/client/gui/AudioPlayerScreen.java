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

public class AudioPlayerScreen extends Screen {

    private EditBox urlEditBox;
    private Button selectFileButton;
    private Button refreshButton;
    private Button playButton;
    private Button pauseButton;
    private Button resumeButton;
    private AudioFileListWidget fileList;

    public AudioPlayerScreen() {
        super(Component.translatable("gui.audioplayer.title"));
    }

    @SuppressWarnings("null")
    @Override
    protected void init() {
        super.init();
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
            Constants.LOG.info("Play URL: {}", this.urlEditBox.getValue());
        }).bounds(margin, yOffset, 60, 20).build();
        this.addRenderableWidget(this.playButton);

        this.pauseButton = Button.builder(Component.translatable("gui.audioplayer.pause"), button -> {
            Constants.LOG.info("Pause media");
            com.example.examplemod.client.LocalMediaManager.pauseAudio();
        }).bounds(margin + 70, yOffset, 60, 20).build();
        this.addRenderableWidget(this.pauseButton);

        this.resumeButton = Button.builder(Component.translatable("gui.audioplayer.resume"), button -> {
            Constants.LOG.info("Resume media");
            com.example.examplemod.client.LocalMediaManager.resumeAudio();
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
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 5, 0xFFFFFF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
