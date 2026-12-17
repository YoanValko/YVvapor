package gg.vape.fabric.mixin;

import gg.vape.fabric.VaporFabricClient;
import gg.vape.input.InputEventDispatcher;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Sends native mouse-button transitions to the recovered client's input system. */
@Mixin(MouseHandler.class)
public final class MouseHandlerMixin {
    @Inject(method = "onButton", at = @At("HEAD"))
    private void vapor421$onButton(long window, MouseButtonInfo button, int action, CallbackInfo callbackInfo) {
        if (!VaporFabricClient.isReady()) {
            return;
        }
        InputEventDispatcher.getInstance().getMouseState()
                .setButtonState(button.button(), action != GLFW.GLFW_RELEASE);
    }
}
