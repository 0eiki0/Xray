package fr.atesab.xray.screen;

import fr.atesab.xray.XrayMain;
import fr.atesab.xray.config.LocationConfig;
import fr.atesab.xray.config.XrayConfig;
import fr.atesab.xray.utils.XrayUtils;
import fr.atesab.xray.widget.XrayButton;
import fr.atesab.xray.widget.XraySlider;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class XrayLocationConfigBoxScreen extends XrayScreen {
    public XrayLocationConfigBoxScreen(Screen parent) {
        super(Component.translatable("x13.mod.location.hud"), parent);
    }

    private Component getLocationButtonText(LocationConfig cfg) {
        return Component.translatable("x13.mod.location.hud.corner")
                .append(": ")
                .append(cfg.getLocation().getTranslationText().withStyle(s -> s.withColor(ChatFormatting.GOLD)));
    }

    @Override
    protected void init() {
        XrayConfig cfg = XrayMain.getMod().getConfig();
        LocationConfig loc = cfg.getLocationConfig();
        int left = width / 2 - 205;
        int right = width / 2 + 5;
        int top = height / 2 - 76;

        XraySlider sliderShiftX = new XraySlider(left, top + 24, 200, 20,
                Component.translatable("x13.mod.location.hud.shift.x"), cfg.getLocationConfig().getShiftX()) {
            {
                updateMessage();
            }

            @Override
            protected void updateMessage() {
                float percentage = cfg.getLocationConfig().getShiftX();
                MutableComponent shift = Component.translatable("x13.mod.location.hud.shift.x").append(": ");
                setMessage(shift.append(
                        Component.literal((int) (percentage * 100) + "%")
                                .withStyle(s -> s.withColor(ChatFormatting.GOLD))
                ));
            }

            @Override
            protected void applyValue() {
                cfg.getLocationConfig().setShiftX((float) value);
            }

        };
        XraySlider sliderShiftY = new XraySlider(left, top + 48, 200, 20,
                Component.translatable("x13.mod.location.hud.shift.y"), cfg.getLocationConfig().getShiftY()) {
            {
                updateMessage();
            }

            @Override
            protected void updateMessage() {
                float percentage = cfg.getLocationConfig().getShiftY();
                MutableComponent shift = Component.translatable("x13.mod.location.hud.shift.y").append(": ");
                setMessage(shift.append(
                        Component.literal((int) (percentage * 100) + "%")
                                .withStyle(s -> s.withColor(ChatFormatting.GOLD))
                ));
            }

            @Override
            protected void applyValue() {
                cfg.getLocationConfig().setShiftY((float) value);
            }

        };

        Button locationButton = XrayButton.builder(getLocationButtonText(cfg.getLocationConfig()), btn -> {
                    cfg.getLocationConfig().setLocation(cfg.getLocationConfig().getLocation().next());
                    sliderShiftX.setValue(cfg.getLocationConfig().getShiftX());
                    sliderShiftY.setValue(cfg.getLocationConfig().getShiftY());
                    btn.setMessage(getLocationButtonText(cfg.getLocationConfig()));
                })
                .bounds(left, top, 200, 20)
                .build();

        addRenderableWidget(sliderShiftX);
        addRenderableWidget(sliderShiftY);
        addRenderableWidget(locationButton);

        XraySlider fontSizeSlider = new XraySlider(left, top + 72, 200, 20,
                Component.translatable("x13.mod.location.hud.fontSize"), cfg.getLocationConfig().getFontSizeMultiplierNormalized()) {
            {
                updateMessage();
            }

            @Override
            protected void updateMessage() {
                float size = cfg.getLocationConfig().getFontSizeMultiplier();
                setMessage(Component.translatable("x13.mod.location.hud.fontSize").append(": ")
                        .append(Component.literal(String.format("%.1f", size)).withStyle(s -> s.withColor(ChatFormatting.GOLD))));
            }

            @Override
            protected void applyValue() {
                cfg.getLocationConfig().setFontSizeMultiplierNormalized((float) value);
            }

        };
        addRenderableWidget(fontSizeSlider);

        // style column
        Button backgroundButton = XrayButton.builder(
                XrayUtils.getToggleable(loc.isBackground(), "x13.mod.location.hud.background"), btn -> {
                    loc.setBackground(!loc.isBackground());
                    btn.setMessage(XrayUtils.getToggleable(loc.isBackground(), "x13.mod.location.hud.background"));
                }).bounds(right, top, 200, 20).build();
        addRenderableWidget(backgroundButton);

        XraySlider opacitySlider = new XraySlider(right, top + 24, 200, 20,
                Component.translatable("x13.mod.location.hud.backgroundOpacity"), loc.getBackgroundOpacity()) {
            {
                updateMessage();
            }

            @Override
            protected void updateMessage() {
                setMessage(Component.translatable("x13.mod.location.hud.backgroundOpacity").append(": ")
                        .append(Component.literal((int) (loc.getBackgroundOpacity() * 100) + "%")
                                .withStyle(s -> s.withColor(ChatFormatting.GOLD))));
            }

            @Override
            protected void applyValue() {
                loc.setBackgroundOpacity((float) value);
            }
        };
        addRenderableWidget(opacitySlider);

        Button shadowButton = XrayButton.builder(
                XrayUtils.getToggleable(loc.isTextShadow(), "x13.mod.location.hud.shadow"), btn -> {
                    loc.setTextShadow(!loc.isTextShadow());
                    btn.setMessage(XrayUtils.getToggleable(loc.isTextShadow(), "x13.mod.location.hud.shadow"));
                }).bounds(right, top + 48, 200, 20).build();
        addRenderableWidget(shadowButton);

        XraySlider spacingSlider = new XraySlider(right, top + 72, 200, 20,
                Component.translatable("x13.mod.location.hud.lineSpacing"),
                (double) (loc.getLineSpacing() - LocationConfig.LINE_SPACING_MIN)
                        / (LocationConfig.LINE_SPACING_MAX - LocationConfig.LINE_SPACING_MIN)) {
            {
                updateMessage();
            }

            @Override
            protected void updateMessage() {
                setMessage(Component.translatable("x13.mod.location.hud.lineSpacing").append(": ")
                        .append(Component.literal(String.valueOf(loc.getLineSpacing()))
                                .withStyle(s -> s.withColor(ChatFormatting.GOLD))));
            }

            @Override
            protected void applyValue() {
                loc.setLineSpacing((int) Math.round(LocationConfig.LINE_SPACING_MIN
                        + value * (LocationConfig.LINE_SPACING_MAX - LocationConfig.LINE_SPACING_MIN)));
            }
        };
        addRenderableWidget(spacingSlider);

        Button modesLineButton = XrayButton.builder(
                XrayUtils.getToggleable(loc.isModesOnOwnLine(), "x13.mod.location.hud.modesOwnLine"), btn -> {
                    loc.setModesOnOwnLine(!loc.isModesOnOwnLine());
                    btn.setMessage(XrayUtils.getToggleable(loc.isModesOnOwnLine(), "x13.mod.location.hud.modesOwnLine"));
                }).bounds(right, top + 96, 200, 20).build();
        addRenderableWidget(modesLineButton);

        XraySlider decimalsSlider = new XraySlider(left, top + 96, 200, 20,
                Component.translatable("x13.mod.location.hud.decimals"),
                (double) (loc.getDecimals() - LocationConfig.DECIMALS_MIN)
                        / (LocationConfig.DECIMALS_MAX - LocationConfig.DECIMALS_MIN)) {
            {
                updateMessage();
            }

            @Override
            protected void updateMessage() {
                setMessage(Component.translatable("x13.mod.location.hud.decimals").append(": ")
                        .append(Component.literal(String.valueOf(loc.getDecimals()))
                                .withStyle(s -> s.withColor(ChatFormatting.GOLD))));
            }

            @Override
            protected void applyValue() {
                loc.setDecimals((int) Math.round(LocationConfig.DECIMALS_MIN
                        + value * (LocationConfig.DECIMALS_MAX - LocationConfig.DECIMALS_MIN)));
            }
        };
        addRenderableWidget(decimalsSlider);

        Button stableButton = XrayButton.builder(
                XrayUtils.getToggleable(loc.isStableWidth(), "x13.mod.location.hud.stableWidth"), btn -> {
                    loc.setStableWidth(!loc.isStableWidth());
                    btn.setMessage(XrayUtils.getToggleable(loc.isStableWidth(), "x13.mod.location.hud.stableWidth"));
                }).bounds(right, top + 120, 200, 20).build();
        addRenderableWidget(stableButton);

        addRenderableWidget(
                XrayButton.builder(
                        Component.translatable("x13.mod.location.reset"),
                        btn -> {
                            loc.setLocation(LocationConfig.LocationLocation.TOP_LEFT);
                            loc.setShiftX(LocationConfig.LocationLocation.TOP_LEFT.getDefaultShiftX());
                            loc.setShiftY(LocationConfig.LocationLocation.TOP_LEFT.getDefaultShiftY());
                            loc.setFontSizeMultiplier(1);
                            loc.setBackground(false);
                            loc.setBackgroundOpacity(0.5f);
                            loc.setTextShadow(false);
                            loc.setLineSpacing(1);
                            loc.setModesOnOwnLine(false);
                            loc.setDecimals(2);
                            loc.setStableWidth(true);
                            // reset the messages/values of the components, this is important if someone adds
                            // a new value!!!
                            sliderShiftX.setValue(loc.getShiftX());
                            sliderShiftY.setValue(loc.getShiftY());
                            fontSizeSlider.setValue(loc.getFontSizeMultiplierNormalized());
                            locationButton.setMessage(getLocationButtonText(loc));
                            opacitySlider.setValue(loc.getBackgroundOpacity());
                            spacingSlider.setValue((double) (loc.getLineSpacing() - LocationConfig.LINE_SPACING_MIN)
                                    / (LocationConfig.LINE_SPACING_MAX - LocationConfig.LINE_SPACING_MIN));
                            backgroundButton.setMessage(XrayUtils.getToggleable(loc.isBackground(), "x13.mod.location.hud.background"));
                            shadowButton.setMessage(XrayUtils.getToggleable(loc.isTextShadow(), "x13.mod.location.hud.shadow"));
                            decimalsSlider.setValue((double) (loc.getDecimals() - LocationConfig.DECIMALS_MIN)
                                    / (LocationConfig.DECIMALS_MAX - LocationConfig.DECIMALS_MIN));
                            stableButton.setMessage(XrayUtils.getToggleable(loc.isStableWidth(), "x13.mod.location.hud.stableWidth"));
                            modesLineButton.setMessage(XrayUtils.getToggleable(loc.isModesOnOwnLine(), "x13.mod.location.hud.modesOwnLine"));
                        }).bounds(left, top + 120, 200, 20).build());

        assert minecraft != null;
        addRenderableWidget(XrayButton.builder(Component.translatable("gui.done"), btn -> minecraft.gui.setScreen(parent))
                .bounds(width / 2 - 100, top + 152, 200, 20).build());

        super.init();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context) {
        int mouseX = context.mouseX();
        int mouseY = context.mouseY();
        float delta = context.partialTicks();
        extractTransparentBackground(context);
        context.centeredText(font, getTitle(), width / 2, height / 2 - 76 - 6 - font.lineHeight, 0xffffffff);
        super.extractRenderState(context);
    }
}
