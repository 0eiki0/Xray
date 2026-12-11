package fr.atesab.xray.widget;

import fr.atesab.xray.XrayMain;
import fr.atesab.xray.color.Skin;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public class XrayButton extends Button {
    @Environment(EnvType.CLIENT)
    public static class Builder extends Button.Builder {
        private final Component message;
        private final OnPress onPress;
        @Nullable
        private Tooltip tooltip;
        private int x;
        private int y;
        private int width = 150;
        private int height = 20;
        private CreateNarration narrationSupplier;

        public Builder(Component message, OnPress onPress) {
            super(message, onPress);
            this.narrationSupplier = Button.DEFAULT_NARRATION;
            this.message = message;
            this.onPress = onPress;
        }

        public fr.atesab.xray.widget.XrayButton.Builder pos(int x, int y) {
            this.x = x;
            this.y = y;
            return this;
        }

        public fr.atesab.xray.widget.XrayButton.Builder width(int width) {
            this.width = width;
            return this;
        }

        public fr.atesab.xray.widget.XrayButton.Builder size(int width, int height) {
            this.width = width;
            this.height = height;
            return this;
        }

        public fr.atesab.xray.widget.XrayButton.Builder bounds(int x, int y, int width, int height) {
            return this.pos(x, y).size(width, height);
        }

        public fr.atesab.xray.widget.XrayButton.Builder tooltip(@Nullable Tooltip tooltip) {
            this.tooltip = tooltip;
            return this;
        }

        public fr.atesab.xray.widget.XrayButton.Builder createNarration(CreateNarration narrationSupplier) {
            this.narrationSupplier = narrationSupplier;
            return this;
        }

        public XrayButton build() {
            XrayButton buttonWidget = new XrayButton(this.x, this.y, this.width, this.height, this.message, this.onPress, this.narrationSupplier);
            buttonWidget.setTooltip(this.tooltip);
            return buttonWidget;
        }
    }

    public static fr.atesab.xray.widget.XrayButton.Builder builder(Component message, OnPress onPress) {
        return new fr.atesab.xray.widget.XrayButton.Builder(message, onPress);
    }

    private Integer bgColor = null;

    public XrayButton(int x, int y, int w, int h, Component text, Button.OnPress press) {
        this(x, y, w, h, text, press, DEFAULT_NARRATION);
    }
    public XrayButton(int x, int y, int w, int h, Component text, Button.OnPress press, CreateNarration narrationSupplier) {
        super(x, y, w, h, text, press, narrationSupplier);
    }

    public XrayButton(int x, int y, int w, int h, Component text, Button.OnPress press, Tooltip tooltip) {
        this(x, y, w, h, text, press, DEFAULT_NARRATION, tooltip);
    }
    public XrayButton(int x, int y, int w, int h, Component text, Button.OnPress press, CreateNarration narrationSupplier, Tooltip tooltip) {
        super(x, y, w, h, text, press, narrationSupplier);
        setTooltip(tooltip);
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor context) {
        int mx = context.mouseX();
        int my = context.mouseY();
        float delta = context.partialTicks();
        Skin skin = XrayMain.getMod().getConfig().getSkin();
        if (skin.renderButton(this, context, getX(), getY(), width, height)) {
            this.extractDefaultSprite(context);
            this.extractDefaultLabel(context.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
        }
    }

    public void setBgColor(int bgColor) {
        this.bgColor = bgColor;
    }

    public void removeBgColor() {
        this.bgColor = null;
    }

    public Integer getBgColor() {
        return bgColor;
    }
}
