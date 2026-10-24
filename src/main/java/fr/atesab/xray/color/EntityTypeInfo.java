package fr.atesab.xray.color;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;

public class EntityTypeInfo extends AbstractEnumElement {
    private EntityType<?> type;

    public EntityTypeInfo(EntityType<?> type) {
        super(EntityTypeIcon.getIcon(type), Component.translatable(type.getDescriptionId()));
        this.type = type;
    }

    public EntityType<?> getType() {
        return type;
    }
}