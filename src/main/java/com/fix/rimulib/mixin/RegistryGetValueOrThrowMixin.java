package com.fix.rimulib.mixin;

import com.fix.rimulib.ReplayContext;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Fixes the Rimulib / The Shooting Star crash when Flashback opens a replay:
 * Registry.getValueOrThrow() throws on missing modded dimension keys
 * (e.g. gravitia_stage:* / shooting_star:*) that do not exist in the replay's
 * virtual registry. We return the registry's own default value instead of
 * throwing, but ONLY while the call originates from the replay/virtual
 * context, so normal gameplay still gets its fail-fast behavior.
 */
@Mixin(Registry.class)
public interface RegistryGetValueOrThrowMixin<T> {

    @Unique
    private static boolean rimulibfix$isProtectedModDimension(String keyStr) {
        return keyStr.contains("gravitia_stage")
                || keyStr.contains("shooting_star")
                || keyStr.contains("ton618")
                || keyStr.contains("rimulib")
                || keyStr.contains("rimuru");
    }

    /**
     * True while a Flashback replay level is active (tracked by the client-side
     * ReplayContextTrackerMixin) OR the call stack passes through Flashback /
     * Rimulib code. Either signal is enough; both guarantee we never affect
     * live servers / normal singleplayer worlds.
     */
    @Unique
    private static boolean rimulibfix$isReplayContext() {
        if (ReplayContext.isActive()) {
            return true;
        }

        Thread current = Thread.currentThread();
        // Replays are only ever rendered on the Minecraft client render thread.
        if (!"Render thread".equals(current.getName())) {
            return false;
        }

        for (StackTraceElement element : current.getStackTrace()) {
            String className = element.getClassName();
            if (className.contains("flashback")
                    || className.contains("Flashback")
                    || className.contains("cyou.rimuru")
                    || className.contains("rimulib")
                    || className.contains("Rimulib")) {
                return true;
            }
        }
        return false;
    }

    @Inject(method = "getValueOrThrow", at = @At("HEAD"), cancellable = true)
    private void rimulibfix$onGetValueOrThrow(ResourceKey<T> key, CallbackInfoReturnable<T> cir) {
        if (key == null) {
            return;
        }

        if (!rimulibfix$isProtectedModDimension(key.toString())) {
            return;
        }

        @SuppressWarnings("unchecked")
        Registry<T> registry = (Registry<T>) (Object) this;

        // If the key actually exists, let the original method resolve it normally.
        if (registry.containsKey(key)) {
            return;
        }

        if (rimulibfix$isReplayContext()) {
            // Return the Overworld dimension as a safe, always-present fallback
            // so Rimulib never receives null and crashes on .type() while
            // resolving dimensions for the Flashback replay.
            T overworld = registry.getValue(net.minecraft.resources.ResourceKey
                    .create(registry.key(), net.minecraft.resources.Identifier.withDefaultNamespace("overworld")));
            if (overworld != null) {
                cir.setReturnValue(overworld);
            } else {
                // Registry isn't dimensions (some other reg with our namespace in key):
                // return any present element instead of throwing.
                java.util.Iterator<T> it = registry.iterator();
                if (it.hasNext()) {
                    cir.setReturnValue(it.next());
                }
            }
        }
    }
}
