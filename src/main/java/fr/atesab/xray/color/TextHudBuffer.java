package fr.atesab.xray.color;

import fr.atesab.xray.config.LocationConfig;
import fr.atesab.xray.utils.GuiUtils;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * Text buffer to write a hud
 *
 * @author ATE47
 */
public class TextHudBuffer {
    private static final int PADDING = 4;
    private static final int BACKGROUND_PADDING = 2;
    /**
     * time (ms) before a line can shrink with the stable width option
     */
    private static final long SHRINK_DELAY = 3000;
    private static final List<int[]> STABLE_WIDTHS = new ArrayList<>(); // {width, scaledFontSize}
    private static final List<Long> STABLE_SINCE = new ArrayList<>();

    /**
     * compute the width to use for a line, with the stable width option, a line can't shrink before
     * {@link #SHRINK_DELAY}, this avoids the text jumping when the values are changing
     */
    private static int getStableWidth(int line, int width, int fontSize, boolean stable) {
        while (STABLE_WIDTHS.size() <= line) {
            STABLE_WIDTHS.add(new int[] {0, 0});
            STABLE_SINCE.add(0L);
        }
        int[] stored = STABLE_WIDTHS.get(line);
        long now = System.currentTimeMillis();
        if (!stable || stored[1] != fontSize || width >= stored[0]) {
            stored[0] = width;
            stored[1] = fontSize;
            STABLE_SINCE.set(line, now);
            return width;
        }
        // smaller than the stored width
        if (now - STABLE_SINCE.get(line) > SHRINK_DELAY) {
            stored[0] = width;
            STABLE_SINCE.set(line, now);
            return width;
        }
        return stored[0];
    }
    private final List<MutableComponent> lines = new ArrayList<>();

    /**
     * begin a new line
     */
    public void newLine() {
        lines.add(Component.empty());
    }

    /**
     * begin a new line if the current line isn't empty
     */
    public void newLineIfNotEmpty() {
        if (!lines.isEmpty() && !lines.get(lines.size() - 1).getString().isEmpty()) {
            newLine();
        }
    }

    /**
     * append a new text to this buffer
     *
     * @param text text
     */
    public void append(Component text) {
        if (lines.isEmpty()) {
            newLine();
        }
        lines.set(lines.size() - 1, lines.get(lines.size() - 1).append(text));
    }

    /**
     * draw the buffer
     *
     * @param context  context
     * @param screenWidth  screen width
     * @param screenHeight screen height
     * @param cfg    location config
     * @param render text renderer
     */
    public void draw(GuiGraphicsExtractor context, int screenWidth, int screenHeight, LocationConfig cfg, Font render) {
        if (lines.isEmpty()) {
            return; // ignore
        }
        // add padding to not be too close of the screen border
        int width = screenWidth - PADDING * 2;
        int height = screenHeight - PADDING * 2;

        int fontSize = (int) (cfg.getFontSizeMultiplier() * render.lineHeight);
        int lineHeight = fontSize + cfg.getLineSpacing();
        float scale = (float) fontSize / render.lineHeight;
        boolean shadow = cfg.isTextShadow();

        // remove the empty lines at the end (for example empty mode line)
        List<MutableComponent> lines = new ArrayList<>(this.lines);
        while (!lines.isEmpty() && lines.get(lines.size() - 1).getString().isEmpty()) {
            lines.remove(lines.size() - 1);
        }
        if (lines.isEmpty()) {
            return;
        }

        LocationConfig.LocationLocation loc = cfg.getLocation();
        LocationConfig.TextAlignX alignX = loc.getAlignX();
        LocationConfig.TextAlignY alignY = loc.getAlignY();

        int totalHeight = lineHeight * lines.size() - cfg.getLineSpacing();

        int x = PADDING + (int) (cfg.getShiftX() * width);
        int y = PADDING + switch (alignY) {
            case TOP -> (int) (cfg.getShiftY() * height);
            case MIDDLE -> (int) (cfg.getShiftY() * height) - totalHeight / 2;
            case BOTTOM -> (int) (cfg.getShiftY() * height) - totalHeight;
        };

        boolean stable = cfg.isStableWidth();
        int[] widths = new int[lines.size()];
        int maxWidth = 0;
        for (int i = 0; i < lines.size(); i++) {
            int w = (int) Math.ceil(render.width(lines.get(i)) * scale);
            widths[i] = getStableWidth(i, w, fontSize, stable);
            maxWidth = Math.max(maxWidth, widths[i]);
        }

        if (cfg.isBackground() && cfg.getBackgroundOpacity() > 0) {
            int left = switch (alignX) {
                case LEFT -> x;
                case CENTER -> x - maxWidth / 2;
                case RIGHT -> x - maxWidth;
            };
            GuiUtils.drawRect(context, left - BACKGROUND_PADDING, y - BACKGROUND_PADDING,
                    left + maxWidth + BACKGROUND_PADDING, y + totalHeight + BACKGROUND_PADDING - 1,
                    cfg.getBackgroundColor());
        }

        for (int i = 0; i < lines.size(); i++) {
            MutableComponent text = lines.get(i);
            int ly = y + i * lineHeight;
            // position from the (stable) width, the text itself is always drawn from the left
            int lx = switch (alignX) {
                case LEFT -> x;
                case CENTER -> x - widths[i] / 2;
                case RIGHT -> x - widths[i];
            };
            GuiUtils.drawTextComponentScaled(context, lx, ly, fontSize, text, 0xffffffff, shadow);
        }
    }

}
