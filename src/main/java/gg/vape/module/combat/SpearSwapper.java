package gg.vape.module.combat;

import gg.vape.event.EventHandler;
import gg.vape.event.EventPriority;
import gg.vape.event.impl.EventKeyPress;
import gg.vape.event.impl.EventMouseButton;
import gg.vape.event.impl.EventPreTick;
import gg.vape.module.Category;
import gg.vape.module.Mod;
import gg.vape.value.BooleanValue;
import gg.vape.value.NumberValue;
import gg.vape.wrapper.impl.CPacketHeldItemChange;
import gg.vape.wrapper.impl.EntityPlayerSP;
import gg.vape.wrapper.impl.InventoryPlayer;
import gg.vape.wrapper.impl.ItemStack;
import gg.vape.wrapper.impl.Minecraft;
import gg.vape.wrapper.impl.NetHandlerPlayClientImpl;

import java.util.Locale;

/** Selects the first spear in the hotbar when the attack input is pressed. */
public final class SpearSwapper extends Mod {
    private static final int MODULE_ID = 0x5EEA12;
    private final BooleanValue swapBack;
    private final NumberValue swapBackDelay;
    private int originalSlot = -1;
    private int ticksUntilSwapBack;

    public SpearSwapper() {
        super("Spear Swapper", MODULE_ID, Category.COMBAT,
                "Switches to a spear on left click or when its keybind is pressed");
        this.swapBack = BooleanValue.create(this, "Swap back", true,
                "Return to the slot held before the spear was selected");
        this.swapBackDelay = NumberValue.create(this, "Swap back delay", "#", "tick", 1.0, 3.0, 20.0, 1.0,
                "Ticks to wait before returning to the original hotbar slot");
        this.swapBackDelay.setMaximumFractionDigits(0);
        this.swapBack.addDependentValues(this.swapBackDelay);
        this.addValue(this.swapBack, this.swapBackDelay);
    }

    /** The module bind is an action bind: it swaps without disabling the module. */
    @Override
    public void onBindActivated() {
        if (this.isEnabled()) {
            this.swapToSpear();
        }
    }

    @EventHandler(priority = EventPriority.HIGH, skipCanceled = true)
    public void onMouseButton(EventMouseButton event) {
        if (event.getButton() == EventMouseButton.LEFT_BUTTON && event.isDown()) {
            this.swapToSpear();
        }
    }

    @EventHandler(priority = EventPriority.HIGH, skipCanceled = true)
    public void onKeyPress(EventKeyPress event) {
        if (event.isKeybinding(Minecraft.gameSettings().F()) && event.isDown()) {
            this.swapToSpear();
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onTick(EventPreTick event) {
        if (this.originalSlot == -1) {
            return;
        }
        if (this.ticksUntilSwapBack < 0) {
            return;
        }
        if (this.ticksUntilSwapBack > 0) {
            --this.ticksUntilSwapBack;
            if (this.ticksUntilSwapBack > 0) {
                return;
            }
        }
        this.restoreOriginalSlot();
    }

    @Override
    public void onDisable() {
        this.restoreOriginalSlot();
    }

    private void swapToSpear() {
        if (Minecraft.currentScreen().isNotNull()) {
            return;
        }
        EntityPlayerSP player = Minecraft.thePlayer();
        if (player == null || player.isNull()) {
            return;
        }
        InventoryPlayer inventory = player.V$src$Lgg_vape_wrapper_impl_InventoryPlayer_$erqak6();
        int selectedSlot = inventory.v();
        if (this.originalSlot != -1) {
            return;
        }
        if (this.isSpear(inventory.c(selectedSlot))) {
            return;
        }
        for (int slot = 0; slot < 9; ++slot) {
            if (this.isSpear(inventory.c(slot))) {
                this.originalSlot = selectedSlot;
                this.ticksUntilSwapBack = this.swapBack.getEffectiveValue()
                        ? Math.max(1, this.swapBackDelay.getValue().intValue()) : -1;
                this.selectHotbarSlot(player, inventory, slot);
                return;
            }
        }
    }

    private void restoreOriginalSlot() {
        if (this.originalSlot == -1) {
            return;
        }
        EntityPlayerSP player = Minecraft.thePlayer();
        if (player != null && player.isNotNull()) {
            this.selectHotbarSlot(player,
                    player.V$src$Lgg_vape_wrapper_impl_InventoryPlayer_$erqak6(), this.originalSlot);
        }
        this.originalSlot = -1;
        this.ticksUntilSwapBack = 0;
    }

    /**
     * Updating Inventory.currentItem alone only changes the local view. On a
     * multiplayer connection the server keeps using the old held slot until it
     * receives the normal held-item-change packet, so send that packet in the
     * same order as the local update before the attack packet is queued.
     */
    private void selectHotbarSlot(EntityPlayerSP player, InventoryPlayer inventory, int slot) {
        if (inventory.v() == slot) {
            return;
        }
        inventory.g(slot);
        NetHandlerPlayClientImpl connection = player.sendQueue();
        if (connection != null && connection.isNotNull()) {
            connection.addToSendQueue(CPacketHeldItemChange.create(slot));
        }
    }

    private boolean isSpear(ItemStack stack) {
        if (stack == null || stack.isNull() || stack.getItem() == null || stack.getItem().isNull()) {
            return false;
        }
        String[] names = new String[3];
        try {
            names[0] = stack.x();
        } catch (Throwable ignored) {
            // Some mappings do not expose a display name until the client is in-game.
        }
        try {
            names[1] = stack.getItem().O();
        } catch (Throwable ignored) {
            // Fall through to the other available item name.
        }
        try {
            names[2] = stack.getItem().A();
        } catch (Throwable ignored) {
            // Fall through to the names already collected.
        }
        for (String name : names) {
            if (name != null && name.toLowerCase(Locale.ROOT).contains("spear")) {
                return true;
            }
        }
        return false;
    }
}
