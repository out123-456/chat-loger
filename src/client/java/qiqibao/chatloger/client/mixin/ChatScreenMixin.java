package qiqibao.chatloger.client.mixin;

import net.minecraft.client.gui.screens.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import qiqibao.chatloger.InputTracker;

@Mixin(ChatScreen.class)
public class ChatScreenMixin {

    @Inject(method = "handleChatInput", at = @At("HEAD"))
    private void chatloger$begin(String message, boolean addToHistory, CallbackInfo ci) {
        InputTracker.beginInput(message);
    }

    @Inject(method = "handleChatInput", at = @At("RETURN"))
    private void chatloger$end(String message, boolean addToHistory, CallbackInfo ci) {
        InputTracker.endInput();
    }
}