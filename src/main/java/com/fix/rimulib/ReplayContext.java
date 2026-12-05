package com.fix.rimulib;

/**
 * Shared flag: true while a Flashback replay level is the active client level.
 * Written by the client mixin on {@code Minecraft.setLevel}, read by the
 * registry mixin to decide whether the crash-fallback should apply.
 */
public final class ReplayContext {

    private static volatile boolean active = false;

    private ReplayContext() {
    }

    public static void setActive(boolean value) {
        active = value;
    }

    public static boolean isActive() {
        return active;
    }
}
