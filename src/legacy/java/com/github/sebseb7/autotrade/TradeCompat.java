package com.github.sebseb7.autotrade;

import com.google.common.collect.ImmutableList;
import fi.dy.masa.malilib.config.IConfigValue;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.village.TradeOffer;

public final class TradeCompat {
	public static final ImmutableList<IConfigValue> OPTIONS = ImmutableList.of();

	private TradeCompat() {
	}

	public static ItemStack getFirstBuyItem(TradeOffer offer) {
		return offer.getAdjustedFirstBuyItem();
	}

	public static boolean canCountDown(MinecraftClient mc, int villagerId) {
		return true;
	}

	public static void updateSelectors(MinecraftClient mc) {
		// The original backport uses manually configured items and containers.
	}
}
