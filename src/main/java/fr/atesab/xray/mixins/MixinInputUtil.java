package fr.atesab.xray.mixins;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import fr.atesab.xray.XrayMain;
import fr.atesab.xray.utils.KeyInput;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;

@Mixin(value = KeyboardHandler.class)
public class MixinInputUtil {

    @Inject(at = @At(value = "TAIL"), method = "keyPress")
    private void onKey(long window, int action, KeyEvent event, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        if (client.getWindow().handle() != window)
            return;
        XrayMain.getMod().onKeyEvent(new KeyInput(event.key(), event.keycode(), action, event.modifiers()));
    }
}
