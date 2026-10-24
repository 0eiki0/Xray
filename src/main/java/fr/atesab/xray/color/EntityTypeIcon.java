package fr.atesab.xray.color;

import net.minecraft.world.entity.EntityTypes;
import fr.atesab.xray.utils.LazyItemStack;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;

public record EntityTypeIcon(EntityType<?> entity, LazyItemStack icon) {

    private static final Map<String, LazyItemStack> ICONS = new HashMap<>();
    private static final LazyItemStack DEFAULT_ICON = new LazyItemStack(Items.PAPER);

    public static final EntityTypeIcon CREEPER = register(EntityTypes.CREEPER, Items.CREEPER_HEAD);
    public static final EntityTypeIcon PLAYER = register(EntityTypes.PLAYER, Items.PLAYER_HEAD);
    public static final EntityTypeIcon SKELETON = register(EntityTypes.SKELETON, Items.SKELETON_SKULL);
    public static final EntityTypeIcon SKELETON_HORSE = register(EntityTypes.SKELETON_HORSE, Items.SKELETON_SKULL);
    public static final EntityTypeIcon WITHER = register(EntityTypes.WITHER, Items.WITHER_SKELETON_SKULL);
    public static final EntityTypeIcon WITHER_SKELETON = register(EntityTypes.WITHER_SKELETON,
            Items.WITHER_SKELETON_SKULL);
    public static final EntityTypeIcon ARMOR_STAND = register(EntityTypes.ARMOR_STAND, Items.ARMOR_STAND);
    public static final EntityTypeIcon ARROW = register(EntityTypes.ARROW, Items.ARROW);
    public static final EntityTypeIcon CAVE_SPIDER = register(EntityTypes.CAVE_SPIDER, Items.SPIDER_EYE);
    public static final EntityTypeIcon CHEST_MINECART = register(EntityTypes.CHEST_MINECART, Items.CHEST_MINECART);
    public static final EntityTypeIcon FURNACE_MINECART = register(EntityTypes.FURNACE_MINECART, Items.FURNACE_MINECART);
    public static final EntityTypeIcon COMMAND_BLOCK_MINECART = register(EntityTypes.COMMAND_BLOCK_MINECART,
            Items.COMMAND_BLOCK_MINECART);
    public static final EntityTypeIcon MINECART = register(EntityTypes.MINECART, Items.MINECART);
    public static final EntityTypeIcon HOPPER_MINECART = register(EntityTypes.HOPPER_MINECART, Items.HOPPER_MINECART);
    public static final EntityTypeIcon TNT_MINECART = register(EntityTypes.TNT_MINECART, Items.TNT_MINECART);
    public static final EntityTypeIcon SPAWNER_MINECART = register(EntityTypes.SPAWNER_MINECART, Items.SPAWNER);
    public static final EntityTypeIcon CHICKEN = register(EntityTypes.CHICKEN, Items.CHICKEN);
    public static final EntityTypeIcon EGG = register(EntityTypes.EGG, Items.EGG);
    public static final EntityTypeIcon ENDER_DRAGON = register(EntityTypes.ENDER_DRAGON, Items.DRAGON_HEAD);
    public static final EntityTypeIcon ENDER_PEARL = register(EntityTypes.ENDER_PEARL, Items.ENDER_PEARL);
    public static final EntityTypeIcon END_CRYSTAL = register(EntityTypes.END_CRYSTAL, Items.END_CRYSTAL);
    public static final EntityTypeIcon EYE_OF_ENDER = register(EntityTypes.EYE_OF_ENDER, Items.ENDER_EYE);
    public static final EntityTypeIcon EXPERIENCE_BOTTLE = register(EntityTypes.EXPERIENCE_BOTTLE,
            Items.EXPERIENCE_BOTTLE);
    public static final EntityTypeIcon EXPERIENCE_ORB = register(EntityTypes.EXPERIENCE_ORB, Items.EXPERIENCE_BOTTLE);
    public static final EntityTypeIcon FALLING_BLOCK = register(EntityTypes.FALLING_BLOCK, Blocks.SAND);
    public static final EntityTypeIcon FIREBALL = register(EntityTypes.FIREBALL, Items.FIRE_CHARGE);
    public static final EntityTypeIcon FIREWORK_ROCKET = register(EntityTypes.FIREWORK_ROCKET, Items.FIREWORK_ROCKET);
    public static final EntityTypeIcon BOAT = register(EntityTypes.OAK_BOAT, Items.OAK_BOAT);
    public static final EntityTypeIcon SPIDER = register(EntityTypes.SPIDER, Items.SPIDER_EYE);
    public static final EntityTypeIcon POTION = register(EntityTypes.SPLASH_POTION, Items.SPLASH_POTION);
    public static final EntityTypeIcon PUFFERFISH = register(EntityTypes.PUFFERFISH, Items.PUFFERFISH);
    public static final EntityTypeIcon ITEM = register(EntityTypes.ITEM, Items.STICK);
    public static final EntityTypeIcon ITEM_FRAME = register(EntityTypes.ITEM_FRAME, Items.ITEM_FRAME);
    public static final EntityTypeIcon PAINTING = register(EntityTypes.PAINTING, Items.PAINTING);
    public static final EntityTypeIcon GLOW_ITEM_FRAME = register(EntityTypes.GLOW_ITEM_FRAME, Items.ITEM_FRAME);
    public static final EntityTypeIcon SNOWBALL = register(EntityTypes.SNOWBALL, Items.SNOWBALL);
    public static final EntityTypeIcon SPECTRAL_ARROW = register(EntityTypes.SPECTRAL_ARROW, Items.SPECTRAL_ARROW);
    public static final EntityTypeIcon TNT = register(EntityTypes.TNT, Items.TNT);
    public static final EntityTypeIcon WOLF = register(EntityTypes.WOLF, Items.BONE);

    public static EntityTypeIcon register(EntityType<?> type, ItemLike icon) {
        return register(type, new LazyItemStack(icon));
    }

    public static EntityTypeIcon register(EntityType<?> type, LazyItemStack icon) {
        ICONS.put(type.getDescriptionId(), icon);
        return new EntityTypeIcon(type, icon);
    }

    @SuppressWarnings("deprecation")
    public static ItemStack getIcon(EntityType<?> type) {
        LazyItemStack icon = ICONS.get(type.getDescriptionId());
        if (icon != null)
            return icon.get();

        return SpawnEggItem.byId(type).map(ItemStack::new).orElseGet(DEFAULT_ICON);
    }

    @SuppressWarnings("deprecation")
    public static List<EntityType<?>> getEntityOfType(MobCategory cat) {
        return BuiltInRegistries.ENTITY_TYPE.stream().filter(type -> type.getCategory() == cat).toList();
    }
}
