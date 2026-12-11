package fr.atesab.xray.utils;

import org.joml.Matrix3x2fStack;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * Advanced creative tab <a href="https://github.com/ate47/AdvancedCreativeTab/blob/1.18-forge/src/main/java/fr/atesab/act/utils/GuiUtils.java">GuiUtils</a>
 */
public class GuiUtils {
    private static final Random RANDOM = new Random();

    public record HSLResult(int hue, int saturation, int lightness, int alpha) {
    }

    public record RGBResult(int red, int green, int blue, int alpha) {
    }

    public record BoxPos(int x, int y) {
    }

    public static final int COLOR_CONTAINER_BORDER = 0xC2C2C2;
    public static final int COLOR_CONTAINER_SLOT = 0xDADADA;

    /**
     * firework colors of the dye colors, indexed by {@link net.minecraft.world.item.DyeColor#getId()},
     * DyeColor#getFireworkColor() was removed in 26.4
     */
    private static final int[] DYE_FIREWORK_COLORS = {
            0xF0F0F0, 0xEB8844, 0xC354CD, 0x6689D3, 0xDECF2A, 0x41CD34, 0xD88198, 0x434343,
            0xABABAB, 0x287697, 0x7B2FBE, 0x253192, 0x51301A, 0x3B511A, 0xB3312C, 0x1E1B1B
    };

    public static int getFireworkColor(net.minecraft.world.item.DyeColor color) {
        return DYE_FIREWORK_COLORS[color.getId()];
    }

    public static int blueToRed(int color) {
        return (color & 0xFF00FF00) | ((color & 0x000000FF) << 16) | ((color & 0x00FF0000) >> 16);
    }

    /**
     * @param rgba argb color
     * @return true if the rgba value has an alpha part or if the color is fully
     * transparent
     */
    public static boolean hasAlpha(int rgba) {
        return (rgba & 0xFF000000) != 0;
    }

    /**
     * Convert r g b param to rgba int
     *
     * @param r red
     * @param g green
     * @param b red
     * @param a alpha
     * @return (a < < 24) | (r << 16) | (g << 8) | b
     */
    public static int asRGBA(int r, int g, int b, int a) {
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /**
     * Convert r g b param to rgba int
     *
     * @param r red
     * @param g green
     * @param b red
     * @param a alpha
     * @return (a < < 24) | (r << 16) | (g << 8) | b
     */
    public static int asRGBA(float r, float g, float b, float a) {
        return ((int) (a * 0xFF) << 24) | ((int) (r * 0xFF) << 16) | ((int) (g * 0xFF) << 8) | (int) (b * 0xFF);
    }

    /**
     * convert hsl parm to rgba
     *
     * @param h hue, angle [0-360[
     * @param s saturation, percentage [0-100]
     * @param l lightness, percentage [0-100]
     * @return rgba value
     */
    public static int fromHSL(int h, int s, int l) {
        return fromHSL(h, s / 100f, l / 100f);
    }

    /**
     * convert hsl parm to rgba
     *
     * @param h hue, angle [0-360[
     * @param s saturation, percentage
     * @param l lightness, percentage
     * @return rgba value
     */
    public static int fromHSL(int h, float s, float l) {
        float c = (1 - Math.abs(2 * l - 1)) * s;
        float hh = h / 60f;
        float x = c * (1 - Math.abs(hh % 2 - 1));

        float m = l - c / 2;

        return switch ((int) hh) {
            case 0 -> asRGBA(c, x, 0, 1f);
            case 1 -> asRGBA(x, c, 0, 1f);
            case 2 -> asRGBA(0, c, x, 1f);
            case 3 -> asRGBA(0, x, c, 1f);
            case 4 -> asRGBA(x, 0, c, 1f);
            case 5 -> asRGBA(c, 0, x, 1f);
            default -> 0xFF000000; // happy compiler
        } + 0x010101 * (int) (m * 0xFF);
    }

    /**
     * get HSL from RGBA
     *
     * @param rgba int rgba
     * @return HSL
     */
    public static HSLResult hslFromRGBA(int rgba) {
        return hslFromRGBA(rgba, 0, 0);
    }

    /**
     * @param rgba int rgba
     * @return RGB
     */
    public static RGBResult rgbaFromRGBA(int rgba) {
        int alpha = (rgba >> 24) & 0xff;
        int red = (rgba >> 16) & 0xff;
        int green = (rgba >> 8) & 0xff;
        int blue = rgba & 0xff;
        return new RGBResult(red, green, blue, alpha);
    }

    /**
     * get HSL from RGBA with an option to preserve hue/saturation with gray scale
     *
     * @param rgba          int rgba
     * @param oldHue        old hue, to avoid loosing it
     * @param oldSaturation old saturation, to avoid loosing it
     * @return HSL
     */
    public static HSLResult hslFromRGBA(int rgba, int oldHue, int oldSaturation) {
        int alpha = (rgba >> 24) & 0xff;
        float red = ((rgba >> 16) & 0xff) / 255f;
        float green = ((rgba >> 8) & 0xff) / 255f;
        float blue = (rgba & 0xff) / 255f;

        float max = Math.max(Math.max(red, green), blue);
        float min = Math.min(Math.min(red, green), blue);
        float chroma = max - min;

        int hue;

        if (chroma == 0) {
            hue = oldHue; // no color
        } else if (max == red) {
            hue = (int) ((((green - blue) / chroma) % 6) * 60);
        } else if (max == green) {
            hue = (int) ((((blue - red) / chroma + 2) % 6) * 60);
        } else { // max == blue
            hue = (int) ((((red - green) / chroma + 4) % 6) * 60);
        }

        if (hue < 0) {
            hue += 360;
        }

        float lightness = (max + min) / 2;
        float saturation = lightness == 1 ? oldSaturation : (chroma / (1 - Math.abs(2 * lightness - 1)));

        return new HSLResult(hue, (int) (saturation * 100), (int) (lightness * 100), alpha);
    }

    public static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(v, max));
    }

    public static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(v, max));
    }

    public static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(v, max));
    }

    /**
     * Draws a solid color rectangle with the specified coordinates and color.
     *
     * @param graphics the graphics
     * @param left     left location
     * @param top      top location
     * @param right    right location
     * @param bottom   bottom location
     * @param color    the color
     */
    public static void drawRect(GuiGraphicsExtractor graphics, int left, int top, int right, int bottom, int color) {
        graphics.fill(left, top, right, bottom, color);
    }

    /**
     * Draws a solid color rectangle with the specified coordinates and color.
     *
     * @param graphics     the graphics
     * @param left         left location
     * @param top          top location
     * @param right        right location
     * @param bottom       bottom location
     * @param color        the color
     * @param colorHovered the color if the mouse is hover the rect
     * @param mouseX       the mouseX
     * @param mouseY       the mouseY
     */
    public static void drawHoverableRect(GuiGraphicsExtractor graphics, int left, int top, int right, int bottom, int color,
                                         int colorHovered, int mouseX, int mouseY) {
        int c = (isHover(left, top, right - left, bottom - top, mouseX, mouseY) ? colorHovered : color);
        graphics.fill(left, top, right, bottom, c);
    }

    /**
     * @return a random ARGB with a full alpha
     */
    public static int getRandomColor() {
        return 0xff000000 | RANDOM.nextInt(0x1000000);
    }

    public static int getTimeColor(int frequency, int saturation, int lightness) {
        return getTimeColor(0, frequency, saturation, lightness);
    }

    public static int getTimeColor(long shift, int frequency, int saturation, int lightness) {
        return 0xff000000 | fromHSL((int) (((System.currentTimeMillis() + shift) % (long) frequency) * 360 / frequency),
                saturation, lightness);
    }

    /**
     * Check if a {@link AbstractWidget} is hover by a location (mouse)
     *
     * @param widget the widget
     * @param mouseX the mouse x location
     * @param mouseY the mouse y location
     * @return true if the button is hover, false otherwise
     * @see #isHover(int, int, int, int, int, int)
     * @since 2.0
     */
    public static boolean isHover(AbstractWidget widget, int mouseX, int mouseY) {
        return isHover(widget.getX(), widget.getY(), widget.getWidth(), widget.getHeight(), mouseX, mouseY);
    }

    /**
     * Check if a box is hover by a location (mouse)
     *
     * @param x      the x location
     * @param y      the y location
     * @param sizeX  the width
     * @param sizeY  the height
     * @param mouseX the mouse x location
     * @param mouseY the mouse y location
     * @return true if the field is hover
     * @see #isHover(AbstractWidget, int, int)
     * @since 2.0
     */
    public static boolean isHover(int x, int y, int sizeX, int sizeY, int mouseX, int mouseY) {
        return mouseX >= x && mouseX <= x + sizeX && mouseY >= y && mouseY <= y + sizeY;
    }

    /**
     * Draw an {@link ItemStack} on a {@link Screen}
     *
     * @param graphics  the graphics
     * @param itemstack the stack
     * @param x         the x location
     * @param y         the y location
     * @since 2.1.1
     */
    public static void drawItemStack(GuiGraphicsExtractor graphics, ItemStack itemstack, int x, int y) {
        if (itemstack == null || itemstack.isEmpty())
            return;
        graphics.item(itemstack, x, y);
        graphics.itemDecorations(Minecraft.getInstance().font, itemstack, x, y);
    }

    /**
     * Draw a String on the screen at middle of an height
     *
     * @param graphics     the graphics
     * @param textRenderer the textRenderer
     * @param text         the string to render
     * @param x            the x location
     * @param y            the y location
     * @param color        the color of the text
     * @param height       the height of the text
     * @see #drawCenterString(GuiGraphicsExtractor, Font, String, int, int, int)
     * @see #drawRightString(GuiGraphicsExtractor, Font, String, int, int, int)
     * @since 2.0
     */
    public static void drawString(GuiGraphicsExtractor graphics, Font textRenderer, String text, int x, int y, int color,
                                  int height) {
        graphics.text(textRenderer, text, x, y + height / 2 - textRenderer.lineHeight / 2, color, false);
    }

    /**
     * Draw a String on the screen at middle of an height
     *
     * @param graphics     the graphics
     * @param textRenderer the textRenderer
     * @param text         the string to render
     * @param x            the x location
     * @param y            the y location
     * @param color        the color of the text
     * @param height       the height of the text
     * @see #drawCenterString(GuiGraphicsExtractor, Font, String, int, int, int)
     * @see #drawRightString(GuiGraphicsExtractor, Font, String, int, int, int)
     * @since 2.0
     */
    public static void drawString(GuiGraphicsExtractor graphics, Font textRenderer, Component text, int x, int y, int color,
                                  int height) {
        graphics.text(textRenderer, text, x, y + height / 2 - textRenderer.lineHeight / 2, color, false);
    }

    /**
     * Draw a String on the screen at middle of an height
     *
     * @param graphics     the graphics
     * @param textRenderer the textRenderer
     * @param text         the string to render
     * @param x            the x location
     * @param y            the y location
     * @param color        the color of the text
     * @see #drawCenterString(GuiGraphicsExtractor, Font, String, int, int, int, int)
     * @see #drawRightString(GuiGraphicsExtractor, Font, String, int, int, int)
     * @since 2.0
     */
    public static void drawString(GuiGraphicsExtractor graphics, Font textRenderer, String text, int x, int y, int color) {
        drawString(graphics, textRenderer, text, x, y, color, textRenderer.lineHeight);
    }

    /**
     * Draw a String centered
     *
     * @param stack        the stack
     * @param textRenderer the textRenderer
     * @param text         the text
     * @param x            x text location
     * @param y            y text location
     * @param color        text color
     * @see #drawCenterString(GuiGraphicsExtractor, Font, String, int, int, int)
     * @see #drawRightString(GuiGraphicsExtractor, Font, String, int, int, int, int)
     * @since 2.0
     */
    public static void drawCenterString(GuiGraphicsExtractor stack, Font textRenderer, String text, int x, int y,
                                        int color) {
        drawCenterString(stack, textRenderer, text, x, y, color, textRenderer.lineHeight);
    }

    /**
     * Draw a String centered of a vertical segment
     *
     * @param graphics     the graphics
     * @param textRenderer the textRenderer
     * @param text         the text
     * @param x            x text location
     * @param y            y text location
     * @param color        text color
     * @param height       segment length
     * @see #drawCenterString(GuiGraphicsExtractor, Font, String, int, int, int, int)
     * @see #drawString(GuiGraphicsExtractor, Font, String, int, int, int)
     * @since 2.0
     */
    public static void drawCenterString(GuiGraphicsExtractor graphics, Font textRenderer, String text, int x, int y,
                                        int color,
                                        int height) {
        drawString(graphics, textRenderer, text, x - textRenderer.width(text) / 2, y, color, height);
    }

    /**
     * Draw a String centered of a vertical segment
     *
     * @param stack        the stack
     * @param textRenderer the textRenderer
     * @param text         the text
     * @param x            x text location
     * @param y            y text location
     * @param color        text color
     * @param height       segment length
     * @see #drawCenterString(GuiGraphicsExtractor, Font, String, int, int, int, int)
     * @see #drawString(GuiGraphicsExtractor, Font, String, int, int, int)
     * @since 2.0
     */
    public static void drawCenterString(GuiGraphicsExtractor stack, Font textRenderer, Component text, int x, int y,
                                        int color,
                                        int height) {
        drawString(stack, textRenderer, text, x - textRenderer.width(text) / 2, y, color, height);
    }

    /**
     * Draw a String centered of a vertical segment
     *
     * @param stack        the stack
     * @param textRenderer the textRenderer
     * @param text         the text
     * @param x            x text location
     * @param y            y text location
     * @param color        text color
     * @see #drawCenterString(GuiGraphicsExtractor, Font, String, int, int, int, int)
     * @see #drawString(GuiGraphicsExtractor, Font, String, int, int, int)
     * @since 2.0
     */
    public static void drawCenterString(GuiGraphicsExtractor stack, Font textRenderer, Component text, int x, int y,
                                        int color) {
        drawString(stack, textRenderer, text, x - textRenderer.width(text) / 2, y, color, textRenderer.lineHeight);
    }

    /**
     * Draw a String to the the right of a location
     *
     * @param stack        the stack
     * @param textRenderer the textRenderer
     * @param text         the string to render
     * @param x            the x location
     * @param y            the y location
     * @param color        the color of the text
     * @see #drawCenterString(GuiGraphicsExtractor, Font, String, int, int, int, int)
     * @see #drawString(GuiGraphicsExtractor, Font, String, int, int, int)
     * @since 2.0
     */

    public static void drawRightString(GuiGraphicsExtractor stack, Font textRenderer, String text, int x, int y,
                                       int color) {
        drawRightString(stack, textRenderer, text, x, y, color, textRenderer.lineHeight);
    }

    /**
     * Draw a String on the screen at middle of an height to the right of location
     *
     * @param stack        the stack
     * @param textRenderer the textRenderer
     * @param text         the string to render
     * @param x            the x location
     * @param y            the y location
     * @param color        the color of the text
     * @param height       the height of the text
     * @see #drawString(GuiGraphicsExtractor, Font, String, int, int, int)
     * @see #drawCenterString(GuiGraphicsExtractor, Font, String, int, int, int)
     * @since 2.0
     */
    public static void drawRightString(GuiGraphicsExtractor stack, Font textRenderer, String text, int x, int y,
                                       int color,
                                       int height) {
        drawString(stack, textRenderer, text, x - textRenderer.width(text), y, color, height);
    }

    /**
     * Draw a String to the right of a {@link AbstractWidget}
     *
     * @param stack        the stack
     * @param textRenderer the textRenderer
     * @param text         the string to render
     * @param field        the widget
     * @param color        the color of the text
     * @see #drawRightString(GuiGraphicsExtractor, Font, String, int, int, int)
     * @see #drawRightString(GuiGraphicsExtractor, Font, String, int, int, int, int)
     * @since 2.0
     */
    public static void drawRightString(GuiGraphicsExtractor stack, Font textRenderer, String text,
                                       AbstractWidget field,
                                       int color) {
        drawRightString(stack, textRenderer, text, field.getX(), field.getY(), color, field.getHeight());
    }

    /**
     * Draw a String to the right of a {@link AbstractWidget} with offsets
     *
     * @param stack        the stack
     * @param textRenderer the textRenderer
     * @param text         the string to render
     * @param field        the widget
     * @param color        the color of the text
     * @param offsetX      the x offset
     * @param offsetY      the y offset
     * @see #drawRightString(GuiGraphicsExtractor, Font, String, AbstractWidget, int)
     * @since 2.0
     */
    public static void drawRightString(GuiGraphicsExtractor stack,
                                       Font textRenderer, String text, AbstractWidget field, int color, int offsetX,
                                       int offsetY) {
        drawRightString(stack, textRenderer, text, field.getX() + offsetX, field.getY() + offsetY, color, field.getHeight());
    }

    /**
     * Render a scaled component (left aligned)
     *
     * @param graphics  graphics
     * @param x         x
     * @param y         y
     * @param height    text height
     * @param component text
     * @param color     color
     */
    public static void drawTextComponentScaled(GuiGraphicsExtractor graphics, int x, int y, int height,
                                               Component component, int color) {
        drawTextComponentScaled(graphics, x, y, height, component, color, false);
    }

    /**
     * Render a scaled component with an optional shadow
     */
    public static void drawTextComponentScaled(GuiGraphicsExtractor graphics, int x, int y, int height,
                                               Component component, int color, boolean shadow) {
        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;
        float scaleX = (float) height / font.lineHeight;
        float scaleY = (float) height / font.lineHeight;
        Matrix3x2fStack matrixStack = graphics.pose();
        matrixStack.pushMatrix();
        matrixStack.translate(x, y);
        matrixStack.scale(scaleX, scaleY);
        graphics.text(font, component, 0, 0, color, shadow);
        matrixStack.popMatrix();
    }

    /**
     * Render a scaled component (center aligned)
     *
     * @param graphics  graphics
     * @param x         x
     * @param y         y
     * @param height    text height
     * @param component text
     * @param color     color
     */
    public static void drawCenteredTextComponentScaled(GuiGraphicsExtractor graphics, int x, int y, int height,
                                                       Component component, int color) {
        drawCenteredTextComponentScaled(graphics, x, y, height, component, color, false);
    }

    /**
     * Render a scaled component with an optional shadow
     */
    public static void drawCenteredTextComponentScaled(GuiGraphicsExtractor graphics, int x, int y, int height,
                                                       Component component, int color, boolean shadow) {
        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;
        float scaleX = (float) height / font.lineHeight;
        float scaleY = (float) height / font.lineHeight;
        Matrix3x2fStack matrixStack = graphics.pose();
        matrixStack.pushMatrix();
        matrixStack.translate(x, y);
        matrixStack.scale(scaleX, scaleY);
        int size = font.width(component);
        graphics.text(font, component, -size / 2, 0, color, shadow);
        matrixStack.popMatrix();
    }

    /**
     * Render a scaled component (right aligned)
     *
     * @param graphics  graphics
     * @param x         x
     * @param y         y
     * @param height    text height
     * @param component text
     * @param color     color
     */
    public static void drawRightTextComponentScaled(GuiGraphicsExtractor graphics, int x, int y, int height,
                                                    Component component, int color) {
        drawRightTextComponentScaled(graphics, x, y, height, component, color, false);
    }

    /**
     * Render a scaled component with an optional shadow
     */
    public static void drawRightTextComponentScaled(GuiGraphicsExtractor graphics, int x, int y, int height,
                                                    Component component, int color, boolean shadow) {
        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;
        float scaleX = (float) height / font.lineHeight;
        float scaleY = (float) height / font.lineHeight;
        Matrix3x2fStack matrixStack = graphics.pose();
        matrixStack.pushMatrix();
        matrixStack.translate(x, y);
        matrixStack.scale(scaleX, scaleY);
        int size = font.width(component);
        graphics.text(font, component, -size, 0, color, shadow);
        matrixStack.popMatrix();
    }

    /**
     * Draw a text box on the screen
     *
     * @param graphics     the graphics
     * @param textRenderer the renderer
     * @param x            the x location
     * @param y            the y location
     * @param parentWidth  the parent width
     * @param parentHeight the parent height
     * @param zLevel       the zLevel of the screen
     * @param args         the lines to show
     * @since 2.1
     */
    public static void drawTextBox(GuiGraphicsExtractor graphics, Font textRenderer, int x, int y, int parentWidth,
                                   int parentHeight,
                                   float zLevel, String... args) {
        List<String> text = Arrays.asList(args);
        int width = text.isEmpty() ? 0 : text.stream().mapToInt(textRenderer::width).max().getAsInt();
        int height = text.size() * (1 + textRenderer.lineHeight);
        BoxPos pos = getRelativeBoxPos(x, y, width, height, parentWidth, parentHeight);
        drawBox(graphics, pos.x(), pos.y(), width, height, zLevel);
        int lineY = pos.y();
        for (String l : text) {
            drawString(graphics, textRenderer, l, pos.x(), lineY, 0xffffffff);
            lineY += 1 + textRenderer.lineHeight;
        }
    }

    /**
     * Draw a box on the screen
     *
     * @param graphics draw context
     * @param x        x tl location
     * @param y        y tl location
     * @param width    box width
     * @param height   box height
     * @param zLevel   zlevel of the screen
     * @since 2.0
     */
    public static void drawBox(GuiGraphicsExtractor graphics, int x, int y, int width, int height, float zLevel) {
        // -267386864 0xF0100010 | 1347420415 0x505000FF | 1344798847 0x5028007F
        graphics.fillGradient(x - 3, y - 4, x + width + 3, y - 3, 0xF0100010, 0xF0100010);
        graphics.fillGradient(x - 3, y + height + 3, x + width + 3, y + height + 4, 0xF0100010, 0xF0100010);
        graphics.fillGradient(x - 3, y - 3, x + width + 3, y + height + 3, 0xF0100010, 0xF0100010);
        graphics.fillGradient(x - 4, y - 3, x - 3, y + height + 3, 0xF0100010, 0xF0100010);
        graphics.fillGradient(x + width + 3, y - 3, x + width + 4, y + height + 3, 0xF0100010, 0xF0100010);
        graphics.fillGradient(x - 3, y - 3 + 1, x - 3 + 1, y + height + 3 - 1, 0x505000FF, 0x5028007F);
        graphics.fillGradient(x + width + 2, y - 3 + 1, x + width + 3, y + height + 3 - 1, 0x505000FF, 0x5028007F);
        graphics.fillGradient(x - 3, y - 3, x + width + 3, y - 3 + 1, 0x505000FF, 0x505000FF);
        graphics.fillGradient(x - 3, y + height + 2, x + width + 3, y + height + 3, 0x5028007F, 0x5028007F);
    }

    public static void renderItemIdentity(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y) {
        Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        pose.identity();
        graphics.item(stack, x, y);
        pose.popMatrix();
    }

    public static void renderItemDecorationIdentity(GuiGraphicsExtractor graphics, Font font, ItemStack stack, int x, int y) {
        Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        pose.identity();
        graphics.itemDecorations(font, stack, x, y);
        pose.popMatrix();
    }

    /**
     * get a tuple of (x,y) location on the screen for a box to put it without
     * loosing it at borders
     *
     * @param x            the x location
     * @param y            the y location
     * @param width        the width
     * @param height       the height
     * @param parentWidth  the parent width
     * @param parentHeight the parent height
     * @return (x, y) location
     * @since 2.0
     */
    public static BoxPos getRelativeBoxPos(int x, int y, int width, int height, int parentWidth,
                                                           int parentHeight) {
        if (x + width > parentWidth) {
            x -= width + 5;
            if (x < 0)
                x = 0;
        } else
            x += 12;
        if (y + height > parentHeight) {
            y -= height + 5;
            if (y < 0)
                y = 0;
        } else
            y += 12;
        return new BoxPos(x, y);
    }

    /**
     * Draws a scaled texture
     *
     * @param graphics   the graphics
     * @param texture    the texture
     * @param x          x location
     * @param y          y location
     * @param u          x uv location
     * @param v          y uv location
     * @param uWidth     uv width
     * @param vHeight    uv height
     * @param width      width
     * @param height     height
     * @param tileWidth  tile width
     * @param tileHeight tile height
     */
    public static void drawScaledCustomSizeModalRect(GuiGraphicsExtractor graphics, Identifier texture, int x, int y,
                                                     float u, float v, int uWidth, int vHeight, int width,
                                                     int height, int tileWidth, int tileHeight) {
        graphics.blit(GuiPipeline.TEXTURED, texture, x, y, u, v, width, height, uWidth, vHeight, tileWidth, tileHeight);
    }
}
