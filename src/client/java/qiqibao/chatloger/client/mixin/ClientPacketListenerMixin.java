package qiqibao.chatloger.client.mixin;

import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import qiqibao.chatloger.InputTracker;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {

    @Inject(method = "sendChat", at = @At("HEAD"))
    private void chatloger$onSendChat(String message, CallbackInfo ci) {
        InputTracker.markSent(message);
    }

    @Inject(method = "sendCommand", at = @At("HEAD"))
    private void chatloger$onSendCommand(String command, CallbackInfo ci) {
        InputTracker.markSent("/" + command);
    }
}