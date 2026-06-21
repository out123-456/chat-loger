package qiqibao.chatloger.client.mixin;

import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import qiqibao.chatloger.ChatLogger;
import qiqibao.chatloger.ChatTag;

@Mixin(ChatComponent.class)
public class ChatComponentMixin {

    @Inject(method = "addServerSystemMessage", at = @At("HEAD"))
    private void chatloger$onServerSystem(Component message, CallbackInfo ci) {
        ChatLogger.log(ChatTag.SYSTEM, message.getString());
    }

    @Inject(method = "addClientSystemMessage", at = @At("HEAD"))
    private void chatloger$onClientSystem(Component message, CallbackInfo ci) {
        ChatLogger.log(ChatTag.OTHER, message.getString());
    }

    @Inject(method = "addPlayerMessage", at = @At("HEAD"))
    private void chatloger$onPlayerMessage(Component message, MessageSignature signature,
                                            GuiMessageTag tag, CallbackInfo ci) {
        ChatLogger.log(ChatTag.CHAT, message.getString());
    }
}