package gg.vape.fabric.mixin;

import gg.vape.fabric.VaporFabricClient;
import gg.vape.input.BindCaptureTask;
import gg.vape.input.GlfwToVirtualKeyCodeMap;
import gg.vape.input.InputEventDispatcher;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Sends native key transitions to the recovered client's input system. */
@Mixin(KeyboardHandler.class)
public final class KeyboardHandlerMixin {
    @Inject(method = "keyPress", at = @At("HEAD"))
    private void vapor421$onKeyPress(long window, int action, KeyEvent event, CallbackInfo callbackInfo) {
        if (!VaporFabricClient.isReady()) {
            return;
        }
        if (VaporFabricClient.handleNativeKey(event.key(), action)) {
            return;
        }
        int virtualKey = GlfwToVirtualKeyCodeMap.toVirtualKey(event.key());
        if (virtualKey <= 0) {
            return;
        }
        InputEventDispatcher.getInstance().getKeyboardState()
                .setKeyState(virtualKey, action != GLFW.GLFW_RELEASE);
        if (action == GLFW.GLFW_PRESS) {
            BindCaptureTask.recordNativeKeyPress(virtualKey);
        }
    }
}
