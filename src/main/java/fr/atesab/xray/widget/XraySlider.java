package fr.atesab.xray.widget;

import fr.atesab.xray.XrayMain;
import fr.atesab.xray.color.Skin;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public abstract class XraySlider extends AbstractSliderButton {
    public XraySlider(int x, int y, int width, int height, Component text, double value) {
        super(x, y, width, height, text, value);
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor context) {
        int mx = context.mouseX();
        int my = context.mouseY();
        float delta = context.partialTicks();
        Skin skin = XrayMain.getMod().getConfig().getSkin();
        if (skin.renderSlider(this, context, getX(), getY(), width, height)) {
            super.extractWidgetRenderState(context);
        } else {
            this.handleCursor(context);
        }
    }
    @Override
    public void setValue(double value) {
        double d = this.value;
        this.value = Math.clamp(value, 0.0, 1.0);
        if (d != this.value) {
            this.applyValue();
        }

        this.updateMessage();
    }

    public double getValue() {
        return value;
    }
}
