package com.github.sebseb7.autotrade.event;

import com.github.sebseb7.autotrade.config.Configs;
import fi.dy.masa.malilib.util.GuiUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

final class AutoTradeContainerFlow {
    /** Max ticks to wait for a container screen to open before abandoning a pending open. */
    private static final int CONTAINER_OPEN_TIMEOUT_TICKS = 20;
    /** Brief grace window after useItemOn so an adjacent villager does not steal the opening screen. */
    private static final int CONTAINER_OPEN_GRACE_TICKS = 5;

    private final AutoTradeTickState state;

    AutoTradeContainerFlow(AutoTradeTickState state) {
        this.state = state;
    }

    void processOpenContainers(Minecraft mc, Inventory plInv) {
        if (!state.inputOpened && !state.outputOpened) {
            state.containerOpenWaitTicks = 0;
            return;
        }
        if (GuiUtils.getCurrentScreen() instanceof ShulkerBoxScreen sbs) {
            state.containerOpenWaitTicks = 0;
            processContainerIo(sbs, sbs.getMenu(), plInv);
        } else if (GuiUtils.getCurrentScreen() instanceof ContainerScreen cs) {
            state.containerOpenWaitTicks = 0;
            processContainerIo(cs, cs.getMenu(), plInv);
        } else {
            state.containerOpenWaitTicks++;
            if (state.containerOpenWaitTicks >= CONTAINER_OPEN_TIMEOUT_TICKS) {
                state.inputOpened = false;
                state.outputOpened = false;
                state.containerOpenWaitTicks = 0;
            }
        }
    }

    boolean isAwaitingOrInContainer() {
        if (!state.inputOpened && !state.outputOpened) {
            return false;
        }
        Object screen = GuiUtils.getCurrentScreen();
        if (screen instanceof ShulkerBoxScreen || screen instanceof ContainerScreen) {
            return true;
        }
        return state.containerOpenWaitTicks <= CONTAINER_OPEN_GRACE_TICKS;
    }

    void resetContainerFlags() {
        state.inputInRange = false;
        state.outputInRange = false;
        state.inputOpened = false;
        state.outputOpened = false;
        state.containerOpenWaitTicks = 0;
    }

    boolean handleContainerProximity(Minecraft mc) {
        BlockPos input = new BlockPos(
                Configs.Generic.INPUT_CONTAINER_X.getIntegerValue(),
                Configs.Generic.INPUT_CONTAINER_Y.getIntegerValue(),
                Configs.Generic.INPUT_CONTAINER_Z.getIntegerValue());
        BlockPos output = new BlockPos(
                Configs.Generic.OUTPUT_CONTAINER_X.getIntegerValue(),
                Configs.Generic.OUTPUT_CONTAINER_Y.getIntegerValue(),
                Configs.Generic.OUTPUT_CONTAINER_Z.getIntegerValue());
        Vec3 ic = Vec3.atCenterOf(input);
        Vec3 oc = Vec3.atCenterOf(output);

        double containerRange = Configs.Generic.CONTAINER_INTERACTION_RANGE.getDoubleValue();
        double containerRangeSqr = containerRange * containerRange;
        double forgetRange = Configs.Generic.CONTAINER_FORGET_RANGE.getDoubleValue();
        double forgetRangeSqr = forgetRange * forgetRange;

        if (mc.player.distanceToSqr(ic) > forgetRangeSqr) {
            if (state.inputOpened) {
                state.inputOpened = false;
                state.containerOpenWaitTicks = 0;
            }
            state.inputInRange = false;
        }
        if (mc.player.distanceToSqr(oc) > forgetRangeSqr) {
            if (state.outputOpened) {
                state.outputOpened = false;
                state.containerOpenWaitTicks = 0;
            }
            state.outputInRange = false;
        }

        if (state.inputOpened || state.outputOpened) {
            return true;
        }

        if (mc.player.distanceToSqr(ic) < containerRangeSqr && !state.inputInRange) {
            state.inputInRange = true;
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                    new BlockHitResult(ic, net.minecraft.core.Direction.UP, input, false));
            state.containerDelay = Configs.Generic.CONTAINER_CLOSE_DELAY.getIntegerValue();
            state.inputOpened = true;
            state.containerOpenWaitTicks = 0;
            state.inputContainerHighlightTicks = AutoTradeTickState.TRADER_HIGHLIGHT_TICKS;
            return true;
        }

        if (mc.player.distanceToSqr(oc) < containerRangeSqr && !state.outputInRange) {
            state.outputInRange = true;
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                    new BlockHitResult(oc, net.minecraft.core.Direction.UP, output, false));
            state.containerDelay = Configs.Generic.CONTAINER_CLOSE_DELAY.getIntegerValue();
            state.outputOpened = true;
            state.containerOpenWaitTicks = 0;
            state.outputContainerHighlightTicks = AutoTradeTickState.TRADER_HIGHLIGHT_TICKS;
            return true;
        }

        return false;
    }

    private void processContainerIo(Object screen, AbstractContainerMenu menu, Inventory plInv) {
        boolean closed = false;
        if (state.containerDelay == 0 && state.inputOpened) {
            state.inputOpened = false;
            ContainerIoHelper.processInput(menu, plInv, state);
            closeScreen(screen);
            closed = true;
        }
        if (state.containerDelay == 0 && state.outputOpened) {
            state.outputOpened = false;
            ContainerIoHelper.processOutput(menu, plInv, state);
            if (!closed) {
                closeScreen(screen);
                closed = true;
            }
        }
    }

    private static void closeScreen(Object screen) {
        if (screen instanceof MerchantScreen s) {
            s.onClose();
        } else if (screen instanceof ShulkerBoxScreen s) {
            s.onClose();
        } else if (screen instanceof ContainerScreen s) {
            s.onClose();
        }
    }
}
