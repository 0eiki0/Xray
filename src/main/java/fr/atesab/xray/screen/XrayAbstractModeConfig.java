package fr.atesab.xray.screen;

import fr.atesab.xray.config.AbstractModeConfig;
import fr.atesab.xray.widget.ColorSelectorWidget;
import fr.atesab.xray.widget.XrayButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;


public class XrayAbstractModeConfig extends XrayScreen {
    private AbstractModeConfig cfg;
    private EditBox nameBox;
    private int color;

    protected XrayAbstractModeConfig(Screen parent, AbstractModeConfig cfg) {
        super(Component.translatable("x13.mod.mode.edit"), parent);
        this.cfg = cfg;
        this.color = cfg.getColor();
    }

    @Override
    public void resize(int width, int height) {
        String s = nameBox.getValue();
        super.resize(width, height);
        nameBox.setValue(s);
    }

    @Override
    protected void init() {
        addRenderableWidget(
                XrayButton.builder(Component.translatable("gui.done"), btn -> {
                    cfg.setName(nameBox.getValue());
                    cfg.setColor(color);
                    minecraft.gui.setScreen(parent);
                }).bounds(width / 2 - 100, height / 2 + 24, 200, 20).build());
        addRenderableWidget(
                XrayButton.builder(Component.translatable("gui.cancel"), btn -> minecraft.gui.setScreen(parent)).bounds(width / 2 - 100, height / 2 + 48, 200, 20).build());

        nameBox = new EditBox(font, width / 2 - 98, height / 2 - 22, 196, 16, Component.literal(""));
        nameBox.setMaxLength(128);
        nameBox.setValue(cfg.getModeName());

        addRenderableWidget(new ColorSelectorWidget(width / 2 - 100, height / 2, 200, 20,
                Component.translatable("x13.mod.color.title"), minecraft, this, c -> color = c, () -> color));

        addWidget(nameBox);
        setInitialFocus(nameBox);

        super.init();
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context) {
        int mouseX = context.mouseX();
        int mouseY = context.mouseY();
        float delta = context.partialTicks();
        extractTransparentBackground(context);
        nameBox.extractRenderState(context);
        super.extractRenderState(context);
    }
}
