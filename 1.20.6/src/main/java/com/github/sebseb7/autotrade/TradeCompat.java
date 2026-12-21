package com.github.sebseb7.autotrade;

import com.github.sebseb7.autotrade.config.Configs.Generic;
import com.google.common.collect.ImmutableList;
import fi.dy.masa.malilib.config.IConfigValue;
import fi.dy.masa.malilib.config.options.ConfigBoolean;
import fi.dy.masa.malilib.config.options.ConfigInteger;
import fi.dy.masa.malilib.config.options.ConfigString;
import fi.dy.masa.malilib.gui.Message;
import fi.dy.masa.malilib.util.InfoUtils;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.village.TradeOffer;

public final class TradeCompat {
	private static final ConfigBoolean ITEM_FRAME = new ConfigBoolean("selectUsingItemFrame", true,
			"Select items from nearby item frames using items named \"buy\" or \"sell\"");
	private static final ConfigBoolean GLASS_BLOCK = new ConfigBoolean("selectUsingGlassBlock", false,
			"Mark input and output containers with red and blue stained glass respectively");
	private static final ConfigInteger SELECTOR_OFFSET = new ConfigInteger("selectionBlockOffset", 3, -10, 10,
			"Height of the glass relative to the container");
	private static final ConfigBoolean AFTER_TELEPORT = new ConfigBoolean("delayAfterTeleport", true,
			"Start the delay when the client stops tracking the trader");

	public static final ImmutableList<IConfigValue> OPTIONS = ImmutableList.of(ITEM_FRAME, GLASS_BLOCK,
			SELECTOR_OFFSET, AFTER_TELEPORT);

	private TradeCompat() {
	}

	public static ItemStack getFirstBuyItem(TradeOffer offer) {
		// The displayed stack includes the price adjustments used by the merchant screen.
		return offer.getDisplayedFirstBuyItem();
	}

	public static boolean canCountDown(MinecraftClient mc, int villagerId) {
		return !AFTER_TELEPORT.getBooleanValue() || mc.world.getEntityById(villagerId) == null;
	}

	public static void updateSelectors(MinecraftClient mc) {
		if (ITEM_FRAME.getBooleanValue()) {
			Box area = Box.of(mc.player.getPos(), 6, 6, 6);
			for (ItemFrameEntity frame : mc.world.getEntitiesByClass(ItemFrameEntity.class, area, e -> e.isAlive())) {
				ItemStack stack = frame.getHeldItemStack();
				Text name = stack.get(DataComponentTypes.CUSTOM_NAME);
				if (name == null) {
					continue;
				}
				switch (name.getString()) {
					case "buy" -> selectItem(stack, Generic.BUY_ITEM, "autotrade.message.buy_item_set");
					case "sell" -> selectItem(stack, Generic.SELL_ITEM, "autotrade.message.sell_item_set");
				}
			}
		}
		if (GLASS_BLOCK.getBooleanValue()) {
			int offset = SELECTOR_OFFSET.getIntegerValue();
			BlockPos center = mc.player.getBlockPos().up(offset);
			boolean input = false;
			boolean output = false;
			for (BlockPos marker : BlockPos.iterateOutwards(center, 4, 4, 4)) {
				var state = mc.world.getBlockState(marker);
				if (!input && state.isOf(Blocks.RED_STAINED_GLASS)) {
					selectContainer(marker.down(offset), Generic.INPUT_CONTAINER_X, Generic.INPUT_CONTAINER_Y,
							Generic.INPUT_CONTAINER_Z, "autotrade.message.input_container_set");
					input = true;
				} else if (!output && state.isOf(Blocks.BLUE_STAINED_GLASS)) {
					selectContainer(marker.down(offset), Generic.OUTPUT_CONTAINER_X, Generic.OUTPUT_CONTAINER_Y,
							Generic.OUTPUT_CONTAINER_Z, "autotrade.message.output_container_set");
					output = true;
				}
				if (input && output) {
					break;
				}
			}
		}
	}

	private static void selectItem(ItemStack stack, ConfigString option, String message) {
		String id = Registries.ITEM.getId(stack.getItem()).toString();
		if (!id.equals(option.getStringValue())) {
			option.setValueFromString(id);
			InfoUtils.showGuiOrInGameMessage(Message.MessageType.INFO, message, id);
		}
	}

	private static void selectContainer(BlockPos pos, ConfigInteger x, ConfigInteger y, ConfigInteger z, String message) {
		if (pos.getX() != x.getIntegerValue() || pos.getY() != y.getIntegerValue() || pos.getZ() != z.getIntegerValue()) {
			x.setIntegerValue(pos.getX());
			y.setIntegerValue(pos.getY());
			z.setIntegerValue(pos.getZ());
			InfoUtils.showGuiOrInGameMessage(Message.MessageType.INFO, message, pos.getX(), pos.getY(), pos.getZ());
		}
	}
}
