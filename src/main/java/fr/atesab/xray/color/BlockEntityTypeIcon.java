package fr.atesab.xray.color;

import net.minecraft.world.level.block.entity.BlockEntityTypes;
import fr.atesab.xray.utils.LazyItemStack;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.entity.BlockEntityType;

public record BlockEntityTypeIcon(BlockEntityType<?> entity, LazyItemStack icon) {

    private static final Map<String, LazyItemStack> ICONS = new HashMap<>();
    private static final LazyItemStack DEFAULT_ICON = new LazyItemStack(Items.PAPER);

    public static final BlockEntityTypeIcon FURNACE = register(BlockEntityTypes.FURNACE, Items.FURNACE);
    public static final BlockEntityTypeIcon CHEST = register(BlockEntityTypes.CHEST, Items.CHEST);
    public static final BlockEntityTypeIcon TRAPPED_CHEST = register(BlockEntityTypes.TRAPPED_CHEST, Items.TRAPPED_CHEST);
    public static final BlockEntityTypeIcon ENDER_CHEST = register(BlockEntityTypes.ENDER_CHEST, Items.ENDER_CHEST);
    public static final BlockEntityTypeIcon JUKEBOX = register(BlockEntityTypes.JUKEBOX, Items.JUKEBOX);
    public static final BlockEntityTypeIcon DISPENSER = register(BlockEntityTypes.DISPENSER, Items.DISPENSER);
    public static final BlockEntityTypeIcon DROPPER = register(BlockEntityTypes.DROPPER, Items.DROPPER);
    public static final BlockEntityTypeIcon SIGN = register(BlockEntityTypes.SIGN, Items.SPRUCE_SIGN);
    public static final BlockEntityTypeIcon MOB_SPAWNER = register(BlockEntityTypes.MOB_SPAWNER, Items.SPAWNER);
    public static final BlockEntityTypeIcon PISTON = register(BlockEntityTypes.PISTON, Items.PISTON);
    public static final BlockEntityTypeIcon BREWING_STAND = register(BlockEntityTypes.BREWING_STAND, Items.BREWING_STAND);
    public static final BlockEntityTypeIcon ENCHANTING_TABLE = register(BlockEntityTypes.ENCHANTING_TABLE, Items.ENCHANTING_TABLE);
    public static final BlockEntityTypeIcon END_PORTAL = register(BlockEntityTypes.END_PORTAL, Items.END_PORTAL_FRAME);
    public static final BlockEntityTypeIcon BEACON = register(BlockEntityTypes.BEACON, Items.BEACON);
    public static final BlockEntityTypeIcon SKULL = register(BlockEntityTypes.SKULL, Items.WITHER_SKELETON_SKULL);
    public static final BlockEntityTypeIcon DAYLIGHT_DETECTOR = register(BlockEntityTypes.DAYLIGHT_DETECTOR, Items.DAYLIGHT_DETECTOR);
    public static final BlockEntityTypeIcon HOPPER = register(BlockEntityTypes.HOPPER, Items.HOPPER);
    public static final BlockEntityTypeIcon COMPARATOR = register(BlockEntityTypes.COMPARATOR, Items.COMPARATOR);
    public static final BlockEntityTypeIcon BANNER = register(BlockEntityTypes.BANNER, Items.BANNER.white());
    public static final BlockEntityTypeIcon STRUCTURE_BLOCK = register(BlockEntityTypes.STRUCTURE_BLOCK, Items.STRUCTURE_BLOCK);
    public static final BlockEntityTypeIcon END_GATEWAY = register(BlockEntityTypes.END_GATEWAY, Items.END_PORTAL_FRAME);
    public static final BlockEntityTypeIcon COMMAND_BLOCK = register(BlockEntityTypes.COMMAND_BLOCK, Items.COMMAND_BLOCK);
    public static final BlockEntityTypeIcon SHULKER_BOX = register(BlockEntityTypes.SHULKER_BOX, Items.SHULKER_BOX);
    public static final BlockEntityTypeIcon CONDUIT = register(BlockEntityTypes.CONDUIT, Items.CONDUIT);
    public static final BlockEntityTypeIcon BARREL = register(BlockEntityTypes.BARREL, Items.BARREL);
    public static final BlockEntityTypeIcon SMOKER = register(BlockEntityTypes.SMOKER, Items.SMOKER);
    public static final BlockEntityTypeIcon BLAST_FURNACE = register(BlockEntityTypes.BLAST_FURNACE, Items.BLAST_FURNACE);
    public static final BlockEntityTypeIcon LECTERN = register(BlockEntityTypes.LECTERN, Items.LECTERN);
    public static final BlockEntityTypeIcon BELL = register(BlockEntityTypes.BELL, Items.BELL);
    public static final BlockEntityTypeIcon JIGSAW = register(BlockEntityTypes.JIGSAW, Items.JIGSAW);
    public static final BlockEntityTypeIcon CAMPFIRE = register(BlockEntityTypes.CAMPFIRE, Items.CAMPFIRE);
    public static final BlockEntityTypeIcon BEEHIVE = register(BlockEntityTypes.BEEHIVE, Items.BEEHIVE);
    public static final BlockEntityTypeIcon SCULK_SENSOR = register(BlockEntityTypes.SCULK_SENSOR, Items.SCULK_SENSOR);
    public static final BlockEntityTypeIcon SCULK_CATALYST = register(BlockEntityTypes.SCULK_CATALYST, Items.SCULK_CATALYST);
    public static final BlockEntityTypeIcon SCULK_SHRIEKER = register(BlockEntityTypes.SCULK_SHRIEKER, Items.SCULK_SHRIEKER);

    public static BlockEntityTypeIcon register(BlockEntityType<?> type, ItemLike icon) {
        return register(type, new LazyItemStack(icon));
    }

    public static BlockEntityTypeIcon register(BlockEntityType<?> type, LazyItemStack icon) {
        Identifier id = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type);
        if (id != null) {
            ICONS.put(id.toLanguageKey(), icon);
        }

        return new BlockEntityTypeIcon(type, icon);
    }

    @SuppressWarnings("deprecation")
    public static ItemStack getIcon(BlockEntityType<?> type) {
        Identifier id = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type);
        if (id == null) {
            return DEFAULT_ICON.get();
        }

        LazyItemStack icon = ICONS.get(id.toLanguageKey());

        if (icon != null) {
            return icon.get();
        }

        return DEFAULT_ICON.get();
    }
}
