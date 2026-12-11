package fr.atesab.xray.screen;

import fr.atesab.xray.utils.KeyData;
import fr.atesab.xray.widget.XrayButton;
import com.mojang.blaze3d.platform.InputConstants;

import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;


public class KeySelector extends XrayScreen {
    private static final Component NONE_KEY = Component.translatable("x13.mod.selector.key.none");

    private final Consumer<Optional<KeyData>> keyConsumer;
    private Optional<KeyData> value;
    private boolean isWaitingKey = false;

    private Button cancelButton;
    private Button keyButton;
    private Button doneButton;

    public KeySelector(Screen parent, KeyData key, Consumer<Optional<KeyData>> keyConsumer) {
        this(parent, Optional.of(key), keyConsumer);
    }

    public KeySelector(Screen parent, Consumer<Optional<KeyData>> keyConsumer) {
        this(parent, Optional.empty(), keyConsumer);
    }

    public KeySelector(Screen parent, Optional<KeyData> currentValue, Consumer<Optional<KeyData>> keyConsumer) {
        super(Component.translatable("x13.mod.selector.key.title"), parent);
        value = currentValue;
        this.keyConsumer = keyConsumer;
    }

    private void waitKey() {
        isWaitingKey = true;
        cancelButton.active = false;
        doneButton.active = false;
        keyButton.active = false;
        keyButton.setVisible(false);
    }

    private void setKey(Optional<KeyData> value) {
        this.value = value;
        keyButton.setMessage(KeyData.getName(value));

        cancelButton.active = true;
        doneButton.active = true;
        keyButton.active = true;
        keyButton.setVisible(true);

        isWaitingKey = false;
    }

    @Override
    protected void init() {
        keyButton = addRenderableWidget(XrayButton.builder(NONE_KEY, b -> waitKey()).bounds(width / 2 - 100, height / 2 - 24, 200, 20).build());
        doneButton = addRenderableWidget(XrayButton.builder(Component.translatable("gui.done"), b -> {
            keyConsumer.accept(value);
            minecraft.gui.setScreen(parent);
        }).bounds(width / 2 - 100, height / 2, 200, 20).build());
        cancelButton = addRenderableWidget(XrayButton.builder(Component.translatable("gui.cancel"), b -> minecraft.gui.setScreen(parent)).bounds(width / 2 - 100, height / 2 + 24, 200, 20).build());
        setKey(value);
        super.init();
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        int key = event.key();
        int keyCode = event.keycode();
        if (isWaitingKey) {
            if (key == InputConstants.KEY_ESCAPE) {
                setKey(Optional.empty());
                return true;
            }

            if (!(
                    key == InputConstants.KEY_LCONTROL || key == InputConstants.KEY_RCONTROL ||
                            key == InputConstants.KEY_LALT || key == InputConstants.KEY_RALT ||
                            key == InputConstants.KEY_LSHIFT || key == InputConstants.KEY_RSHIFT
            )) {
                boolean alt = event.hasAltDown();
                boolean ctrl = event.hasControlDown();
                boolean shift = event.hasShiftDown();
                setKey(Optional.of(new KeyData(key, keyCode, alt, ctrl, shift)));
                return true;
            }
        }

        return super.keyReleased(event);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return !isWaitingKey;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context) {
        int mouseX = context.mouseX();
        int mouseY = context.mouseY();
        float delta = context.partialTicks();
        extractTransparentBackground(context);
        context.centeredText(font, getTitle(), width / 2, height / 2 - 30 - font.lineHeight,
                0xffffffff);

        if (isWaitingKey) {
            context.centeredText(font, Component.translatable("x13.mod.selector.key.presskey"), width / 2,
                    keyButton.getY() + keyButton.getHeight() / 2 - font.lineHeight, 0xffffff00);
        }

        super.extractRenderState(context);
    }

}
