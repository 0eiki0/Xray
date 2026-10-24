package fr.atesab.xray.view;

import fr.atesab.xray.utils.LazyItemStack;
import fr.atesab.xray.color.EnumElement;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;


public enum ViewMode implements EnumElement {
    /**
     * Default mode, like in Xray and Redstone mode
     */
    EXCLUSIVE("x13.mod.mode.view.exclusive", new LazyItemStack(Blocks.DIAMOND_ORE), (inList, state, adjacentState) -> inList),
    /**
     * Inclusive mode, like in Cave Mode
     */
    INCLUSIVE("x13.mod.mode.view.inclusive", new LazyItemStack(Blocks.STONE), (inList, state, adjacentState) -> !inList && adjacentState.isAir());

    private Viewer viewer;
    private Component title;
    private LazyItemStack icon;

    private ViewMode(String translation, LazyItemStack icon, Viewer viewer) {
        this.viewer = viewer;
        this.icon = icon;
        this.title = Component.translatable(translation);
    }

    @Override
    public Component getTitle() {
        return title;
    }

    public Viewer getViewer() {
        return viewer;
    }

    @Override
    public ItemStack getIcon() {
        return icon.get();
    }
}
