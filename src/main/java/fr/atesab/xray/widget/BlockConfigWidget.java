package fr.atesab.xray.widget;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import fr.atesab.xray.config.BlockConfig;
import fr.atesab.xray.screen.XrayBlockMenu;
import fr.atesab.xray.utils.GuiUtils;


public class BlockConfigWidget extends XrayButton {
    private final BlockConfig cfg;
    private int deltaX;
    private int deltaY;

    public BlockConfigWidget(int x, int y, int width, int height, BlockConfig cfg, Screen menu) {
        this(x, y, width, height, cfg, menu, 0, 0);
    }

    public BlockConfigWidget(int x, int y, int width, int height, BlockConfig cfg, Screen menu, int deltaX,
            int deltaY) {
        super(x, y, width, height, Component.empty(),
                b -> Minecraft.getInstance().gui.setScreen(new XrayBlockMenu(menu, cfg)), DEFAULT_NARRATION);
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

        List<Block> blocks = cfg.getBlocks().getObjects();

        List<Block> view = blocks.subList(0, Math.min(fit, blocks.size()));

        if (mouseX >= this.getX() && mouseX <= this.getX() + this.width && mouseY >= this.getY() && mouseY <= this.getY() + this.height) {
            context.fill(getX(), getY(), getX() + width, getY() + height, 0x33ffaa00);
        } else {
            context.fill(getX(), getY(), getX() + width, getY() + height, 0x33ffffff);
        }

        int left = this.getX() + this.width / 2 - view.size() * 17 / 2;
        int top = this.getY() + this.height / 2 - 15 / 2;
        for (Block b : view) {
            GuiUtils.renderItemIdentity(context, new ItemStack(b), left + deltaX, top + deltaY);
            left += 17;
        }
    }

}
