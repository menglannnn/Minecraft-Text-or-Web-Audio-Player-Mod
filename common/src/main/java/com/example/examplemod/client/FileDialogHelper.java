package com.example.examplemod.client;

import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

public class FileDialogHelper {

    public static String openFileDialog() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            PointerBuffer filters = stack.mallocPointer(2);
            filters.put(stack.UTF8("*.mp3"));
            filters.put(stack.UTF8("*.txt"));
            filters.flip();
            
            // tinyfd_openFileDialog(title, defaultPathAndFile, numOfFilterPatterns, filterPatterns, singleFilterDescription, allowMultipleSelects)
            return TinyFileDialogs.tinyfd_openFileDialog(
                    "Select Audio or Text File",
                    "",
                    filters,
                    "Audio & Text Files (*.mp3, *.txt)",
                    false
            );
        }
    }
}
