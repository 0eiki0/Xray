package fr.atesab.xray.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;

public class MenuWidget extends AbstractButton {
    public interface OnPress {
        void onPress();
    }

    private final ItemStack itemStack;
    private final OnPress onPress;

    public MenuWidget(int x, int y, int w, int h, Component text, ItemStack stack, OnPress onPress) {
        super(x, y, w, h, text);
        this.onPress = onPress;
        this.itemStack = stack;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics) {
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
        float delta = graphics.partialTicks();
        Minecraft client = Minecraft.getInstance();
        boolean hovered = isHovered();
        int centerX = getX() + width / 2;
        int color;
        if (hovered) {
            color = 0x33ffffff;
        } else {
            color = 0x22ffffff;
        }

        graphics.fill(getX(), getY(), getX() + width, getY() + height, color);

        Component message = getMessage();
        Font textRenderer = client.font;
        Matrix3x2fStack stack = graphics.pose();
        stack.pushMatrix();

        int stackCenterX = getX() + width / 2;
        int stackCenterY = getY() + height * 2 / 5;
        stack.translate(stackCenterX, stackCenterY);
        float scaleX = getWidth() * 3 / 4f / 16f;
        float scaleY = getHeight() * 3 / 4f / 16f;
        stack.scale(scaleX, scaleY);
        graphics.item(itemStack, -8, -8);
        stack.popMatrix();

        stack.pushMatrix();
        stack.translate(centerX, getY() + getHeight());
        float scale = getHeight() / 7f / textRenderer.lineHeight;
        stack.scale(scale, scale);
        int textColor = this.active ? 0xFFFFFFFF : 0xFFA0A0A0;
        graphics.centeredText(textRenderer, message, 0, -textRenderer.lineHeight, textColor);
        stack.popMatrix();
        this.handleCursor(graphics);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput builder) {
        this.defaultButtonNarrationText(builder);
    }

    @Override
    public void onPress(InputWithModifiers input) {
        onPress.onPress();
    }

}
