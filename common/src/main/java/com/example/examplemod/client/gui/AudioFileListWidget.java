package com.example.examplemod.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.network.chat.Component;

import java.io.File;

public class AudioFileListWidget extends ObjectSelectionList<AudioFileListWidget.Entry> {

    public AudioFileListWidget(Minecraft minecraft, int width, int height, int y0, int y1, int itemHeight) {
        super(minecraft, width, height, y0, y1, itemHeight);
    }

    public void refreshList(File dir) {
        this.clearEntries();
        if (dir != null && dir.exists() && dir.isDirectory()) {
            File[] files = dir.listFiles((d, name) -> name.toLowerCase().endsWith(".mp3") || name.toLowerCase().endsWith(".txt"));
            if (files != null) {
                for (File file : files) {
                    this.addEntry(new Entry(file));
                }
            }
        }
    }

    public class Entry extends ObjectSelectionList.Entry<Entry> {
        public final File file;

        public Entry(File file) {
            this.file = file;
        }

        @SuppressWarnings("null")
        @Override
        public void render(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTick) {
            guiGraphics.drawString(Minecraft.getInstance().font, this.file.getName(), left + 5, top + 2, 0xFFFFFF, false);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            AudioFileListWidget.this.setSelected(this);
            com.example.examplemod.client.LocalMediaManager.playOrReadFile(this.file);
            return true;
        }

        @SuppressWarnings("null")
        @Override
        public Component getNarration() {
            return Component.literal(this.file.getName());
        }
    }
}
