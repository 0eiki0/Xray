package fr.atesab.xray.widget;

import java.util.List;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import fr.atesab.xray.config.ESPConfig;
import fr.atesab.xray.screen.XrayEntityMenu;
import fr.atesab.xray.utils.GuiUtils;


public class EntityConfigWidget extends XrayButton {
    private final ESPConfig cfg;
    private int deltaX;
    private int deltaY;

    public EntityConfigWidget(int x, int y, int width, int height, ESPConfig cfg, Screen menu) {
        this(x, y, width, height, cfg, menu, 0, 0);
    }

    public EntityConfigWidget(int x, int y, int width, int height, ESPConfig cfg, Screen menu, int deltaX,
            int deltaY) {
        super(x, y, width, height, Component.literal(""),
                b -> Minecraft.getInstance().gui.setScreen(new XrayEntityMenu(menu, cfg)), DEFAULT_NARRATION);
        this.cfg = cfg;
        this.deltaX = deltaX;
        this.deltaY = deltaY;
    }

    public void setDeltaX(int deltaX) {
        this.deltaX = deltaX;
    }

    public void setDeltaY(int deltaY) {
        this.deltaY = deltaY;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor context) {
        int mouseX = context.mouseX();
        int mouseY = context.mouseY();
        float delta = context.partialTicks();
        int fit = (width - 2) / 17;

        Stream<ItemStack> stacks = Stream.concat(cfg.getEntities().getIcons(), cfg.getBlockEntities().getIcons());

        List<ItemStack> view = stacks.limit(fit).toList();

        if (mouseX >= this.getX() && mouseX <= this.getX() + this.width && mouseY >= this.getY() && mouseY <= this.getY() + this.height) {
            context.fill(getX(), getY(), getX() + width, getY() + height, 0x33ffaa00);
        } else {
            context.fill(getX(), getY(), getX() + width, getY() + height, 0x33ffffff);
        }

        int left = this.getX() + this.width / 2 - view.size() * 17 / 2;
        int top = this.getY() + this.height / 2 - 15 / 2;
        for (ItemStack b : view) {
            GuiUtils.renderItemIdentity(context, b, left + deltaX, top + deltaY);
            left += 17;
        }
    }

}
