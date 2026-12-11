package fr.atesab.xray.widget;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import fr.atesab.xray.screen.ColorSelector;

public class ColorSelectorWidget extends AbstractButton {

    private final IntConsumer setter;
    private final IntSupplier getter;
    private final Minecraft client;
    private final Screen parent;

    public ColorSelectorWidget(int x, int y, int w, int h, Component text, Minecraft mc, Screen parent,
            IntConsumer setter, IntSupplier getter) {
        super(x, y, w, h, text);
        this.setter = setter;
        this.getter = getter;
        this.client = mc;
        this.parent = parent;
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
        boolean hovered = isHovered();
        int color = getter.getAsInt() & 0xFFFFFF;
        if (hovered) {
            color |= 0xaa000000;
        } else {
            color |= 0x88000000;
        }

        context.fill(getX(), getY(), getX() + width, getY() + height, color);

        Component message = getMessage();
        Font textRenderer = client.font;
        context.centeredText(textRenderer, message, getX() + width / 2, getY() + height / 2 - textRenderer.lineHeight / 2,
                0xFFFFFFFF);
        this.handleCursor(context);
    }

    @Override
    public void onPress(InputWithModifiers input) {
        client.gui.setScreen(new ColorSelector(parent, setter, getter.getAsInt()));
    }

}
