package fr.atesab.xray.mixins;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Since 26.4 the widgets read the mouse position from the extractor, this accessor is used to
 * offset it while extracting the translated elements of a paged screen.
 */
@Mixin(GuiGraphicsExtractor.class)
public interface MixinGuiGraphicsExtractor {
    @Accessor("mouseY")
    int xray$getRawMouseY();

    @Mutable
    @Accessor("mouseY")
    void xray$setRawMouseY(int mouseY);
}
