package com.yukami.cobblemonitemswitcher;

import com.yukami.cobblemonitemswitcher.net.PcItemSwitcherNetworking;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CobblemonQuickItemSwitcher implements ModInitializer {
	public static final String MOD_ID = "cobblemon-quick-item-switcher";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		PcItemSwitcherNetworking.registerPayloads();
		PcItemSwitcherNetworking.registerServerReceivers();
		LOGGER.info("Initialized Cobblemon Quick Item Switcher");
	}
}