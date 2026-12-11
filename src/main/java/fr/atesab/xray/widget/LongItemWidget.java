package fr.atesab.xray.widget;

import fr.atesab.xray.utils.GuiUtils;
import fr.atesab.xray.widget.MenuWidget.OnPress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class LongItemWidget extends AbstractButton {

    private final ItemStack itemStack;
    private final OnPress oPress;
    private int deltaX;
    private int deltaY;

    public LongItemWidget(int x, int y, int w, int h, Component text, ItemStack stack, OnPress oPress) {
        super(x, y, w, h, text);
        this.itemStack = stack;
        this.oPress = oPress;
    }

    public void setDeltaX(int deltaX) {
        this.deltaX = deltaX;
    }

    public void setDeltaY(int deltaY) {
        this.deltaY = deltaY;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput builder) {
        this.defaultButtonNarrationText(builder);
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor context) {
        int mouseX = context.mouseX();
        int mouseY = context.mouseY();
        float delta = context.partialTicks();
        Minecraft client = Minecraft.getInstance();
        boolean hovered = isHovered();
        int color;
        if (hovered) {
            color = 0x33ffffff;
        } else {
            color = 0x22ffffff;
        }

        context.fill(getX(), getY(), getX() + width, getY() + height, color);

        Component message = getMessage();
        Font textRenderer = client.font;

        int deltaH = (getHeight() - 16);

        GuiUtils.renderItemIdentity(context, itemStack, getX() + deltaH / 2 + deltaX, getY() + deltaH / 2 + deltaY);
        int textColor = this.active ? 0xFFFFFFFF : 0xFFA0A0A0;
        context.text(textRenderer,
                message, getX() + deltaH + 16 + 2, getY() + (getHeight() - textRenderer.lineHeight) / 2,
                textColor, false);
        this.handleCursor(context);
    }

    @Override
    public void onPress(InputWithModifiers input) {
        oPress.onPress();
    }
}
