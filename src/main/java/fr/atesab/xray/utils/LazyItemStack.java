package fr.atesab.xray.utils;

import java.util.function.Supplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/**
 * Item stack created on first use, item stacks can't be created before the item components are bound
 */
public final class LazyItemStack implements Supplier<ItemStack> {
    private final ItemLike item;
    private ItemStack stack;

    public LazyItemStack(ItemLike item) {
        this.item = item;
    }

    @Override
    public ItemStack get() {
        if (stack == null) {
            stack = new ItemStack(item);
        }
        return stack;
    }
}
