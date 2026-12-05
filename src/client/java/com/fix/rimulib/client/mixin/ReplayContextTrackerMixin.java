package com.fix.rimulib.client.mixin;

import com.fix.rimulib.ReplayContext;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tracks whether the currently loaded client level belongs to a Flashback replay.
 * <p>
 * Flashback renders replays by installing its own virtual/replay ClientLevel via
 * {@code Minecraft.setLevel(...)}. If that level's class comes from a replay/mod
 * package (flashback / cyou.rimuru / rimulib / rimuru), we mark the session as a
 * replay so the registry fallback mixin may safely substitute missing dimension
 * keys. For any vanilla level (normal singleplayer / multiplayer) the flag is
 * cleared, so live gameplay keeps fail-fast behavior.
 */
@Mixin(Minecraft.class)
public class ReplayContextTrackerMixin {

    @Unique
    private static boolean rimulibfix$isReplayLevelClass(Class<?> clazz) {
        while (clazz != null && clazz != Object.class) {
            String name = clazz.getName();
            if (name.contains("flashback")
                    || name.contains("Flashback")
                    || name.contains("cyou.rimuru")
                    || name.contains("rimulib")
                    || name.contains("Rimulib")
                    || name.contains("rimuru")) {
                return true;
            }
            clazz = clazz.getSuperclass();
        }
        return false;
    }

    @Inject(method = "setLevel", at = @At("HEAD"))
    private void rimulibfix$onSetLevel(net.minecraft.client.multiplayer.ClientLevel level, CallbackInfo ci) {
        ReplayContext.setActive(level != null && rimulibfix$isReplayLevelClass(level.getClass()));
    }
}
