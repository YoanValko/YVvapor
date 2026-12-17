package gg.vape.input;

import gg.vape.config.ClientSettings;
import gg.vape.event.impl.EventKeyPress;
import gg.vape.wrapper.impl.Minecraft;
import java.util.HashMap;

public class KeyboardInputState {
    private int lastKey;
    private boolean lastKeyDown;
    private long lastChangeTime;
    private long lastPressTime;
    private int lastPressedKey = -1;
    private HashMap<Integer, Boolean> keyStates = new HashMap();
    private boolean canceled;

    public boolean isLastKeyDown() {
        return this.lastKeyDown;
    }

    public long getLastChangeTime() {
        return this.lastChangeTime;
    }

    /** Timestamp of the latest key-down transition, including taps released before polling. */
    public long getLastPressTime() {
        return this.lastPressTime;
    }

    /** Key code from the latest key-down transition. */
    public int getLastPressedKey() {
        return this.lastPressedKey;
    }

    public boolean isKeyDown(int keyCode) {
        return this.keyStates.getOrDefault(keyCode, false);
    }

    public boolean isCanceled() {
        return this.canceled;
    }

    private void dispatchChange(int keyCode, boolean keyDown) {
        this.lastChangeTime = System.nanoTime();
        this.lastKeyDown = keyDown;
        this.lastKey = keyCode;
        if (keyDown) {
            this.lastPressTime = this.lastChangeTime;
            this.lastPressedKey = keyCode;
        }
        EventKeyPress event = new EventKeyPress(keyCode, keyDown);
        event.fire();
        this.canceled = event.isCanceled();
        if (!gg.vape.module.none.ClientSettings.INSTANCE.inputEnabled) {
            int inventoryKeyCode = ClientSettings.getPlatformKeyCode(Minecraft.gameSettings().y$src$Lgg_vape_wrapper_impl_KeyBinding_$1hvjjoh());
            if (keyCode == inventoryKeyCode) {
                return;
            }
            this.canceled = true;
        }
    }

    public int getLastKey() {
        return this.lastKey;
    }

    public KeyboardInputState() {
        this.lastChangeTime = System.nanoTime();
    }


    public void setKeyState(int keyCode, boolean keyDown) {
        boolean previousState = this.keyStates.getOrDefault(keyCode, false);
        if (previousState != keyDown) {
            this.dispatchChange(keyCode, keyDown);
        }
        this.keyStates.put(keyCode, keyDown);
    }

    public void releaseKey(int keyCode) {
        this.keyStates.put(keyCode, false);
    }
}
