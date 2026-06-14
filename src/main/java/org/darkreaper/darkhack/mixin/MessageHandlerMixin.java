package org.darkreaper.darkhack.mixin;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.network.message.MessageHandler;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.network.message.MessageType;
import net.minecraft.network.message.SignedMessage;
import org.darkreaper.darkhack.utils.SignatureTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.ByteBuffer;

@Mixin(MessageHandler.class)
public class MessageHandlerMixin {

    // Chat Message

    @Inject(method = "onChatMessage", at = @At("HEAD"))
    private void onChatMessage(final SignedMessage message, final GameProfile sender, final MessageType.Parameters params, final CallbackInfo info) {
        if (message.signature() == null) return;

        SignatureTracker.receivedMessage(message.signature().toByteBuffer());
        for (final MessageSignatureData lastSeen : message.signedBody().lastSeenMessages().entries()) {
            final ByteBuffer signatureByteBuffer = lastSeen.toByteBuffer();
            SignatureTracker.addSeenSignature(sender.getId(), signatureByteBuffer);
        }
    }
}
