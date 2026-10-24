package fr.atesab.xray.utils;

import com.mojang.blaze3d.platform.InputConstants;

import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;


public record KeyData(int keyCode, int keyScanCode, boolean alt, boolean ctrl, boolean shift) {
    public KeyData() {
        this(0, 0, false, false, false);
    }

    public Component getName() {
        MutableComponent text = InputConstants.Type.KEYBOARD.getOrCreate(keyCode()).getDisplayName().copy();
        if (shift()) {
            text = Component.literal("SHIFT + ").append(text);
        }
        if (alt()) {
            text = Component.literal("ALT + ").append(text);
        }
        if (ctrl()) {
            text = Component.literal("CTRL + ").append(text);
        }
        return text;
    }

    /**
     * convert a GLFW key code (used before Minecraft 26.1) to a SDL scancode
     *
     * @param glfwKey GLFW key code
     * @return SDL scancode, 0 if unknown
     */
    public static int glfwToScancode(int glfwKey) {
        if (glfwKey >= 65 && glfwKey <= 90) { // A-Z
            return 4 + glfwKey - 65;
        }
        if (glfwKey >= 49 && glfwKey <= 57) { // 1-9
            return 30 + glfwKey - 49;
        }
        if (glfwKey >= 290 && glfwKey <= 301) { // F1-F12
            return 58 + glfwKey - 290;
        }
        if (glfwKey >= 321 && glfwKey <= 329) { // KP1-KP9
            return 89 + glfwKey - 321;
        }
        return switch (glfwKey) {
            case 48 -> 39; // 0
            case 32 -> 44; // space
            case 256 -> 41; // escape
            case 257 -> 40; // enter
            case 258 -> 43; // tab
            case 259 -> 42; // backspace
            case 260 -> 73; // insert
            case 261 -> 76; // delete
            case 262 -> 79; // right
            case 263 -> 80; // left
            case 264 -> 81; // down
            case 265 -> 82; // up
            case 266 -> 75; // page up
            case 267 -> 78; // page down
            case 268 -> 74; // home
            case 269 -> 77; // end
            case 320 -> 98; // KP0
            default -> 0;
        };
    }

    public static Component getName(Optional<KeyData> data) {
        return data.map(KeyData::getName).orElseGet(() -> Component.translatable("x13.mod.selector.key.none"));
    }
}
