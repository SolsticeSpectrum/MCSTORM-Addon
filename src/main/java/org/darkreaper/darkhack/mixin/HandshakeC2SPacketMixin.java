package org.darkreaper.darkhack.mixin;

import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.NetworkState;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import org.darkreaper.darkhack.modules.BungeeSpoof;
import org.darkreaper.darkhack.utils.doom.doom.thinker_t;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(HandshakeC2SPacket.class)
public class HandshakeC2SPacketMixin {

    @Mutable
    @Final
    @Shadow
    private String address;

    // Change Address

    @Inject(method = "<init>(Ljava/lang/String;ILnet/minecraft/network/NetworkState;)V", at = @At("TAIL"))
    private void init(String address, int port, NetworkState intendedState, CallbackInfo info) {
        BungeeSpoof bungeeSpoof = Modules.get().get(BungeeSpoof.class);

        if (bungeeSpoof.isActive()) {
            String ip = bungeeSpoof.ipSpoof();
            String uuid = bungeeSpoof.uuidSpoof() ? bungeeSpoof.uuidString()
                : UUID.nameUUIDFromBytes(("OfflinePlayer:" + MinecraftClient.getInstance().getSession().getUsername()).getBytes()).toString();
            String token = bungeeSpoof.bungeeGuardEnabled()
                ? "\u0000[{\"name\":\"bungeeguard-token\",\"value\":\"" + bungeeSpoof.token() + "\",\"signature\":\"\"}]" : "";

            this.address = address + "\u0000" + ip + "\u0000" + uuid.replace("-", "") + token;
        }
    }
}
