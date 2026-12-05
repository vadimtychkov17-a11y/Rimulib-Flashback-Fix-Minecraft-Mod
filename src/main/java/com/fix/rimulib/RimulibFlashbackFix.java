package com.fix.rimulib;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RimulibFlashbackFix implements ModInitializer {

	public static final String MOD_ID = "rimulib-flashback-fix";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("[RimulibFlashbackFix] Loaded. Registry.getValueOrThrow mixin is active; "
				+ "missing The Shooting Star / Rimulib dimension keys will be bypassed in Flashback replays.");
	}
}
