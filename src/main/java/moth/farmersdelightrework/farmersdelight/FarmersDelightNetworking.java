package moth.farmersdelightrework.farmersdelight;

import moth.farmersdelightrework.FarmersDelightRework;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public final class FarmersDelightNetworking {
    private static final Identifier SYNC_VIGOR_HEALTH = FarmersDelightRework.id("sync_vigor_health");

    private FarmersDelightNetworking() {}

    public static void init() {
        PayloadTypeRegistry.playS2C().register(SyncVigorPayload.ID, SyncVigorPayload.CODEC);
    }

    public static void syncVigor(ServerPlayerEntity player, float health) {
        syncVigor(player, health, false);
    }

    public static void syncVigor(ServerPlayerEntity player, float health, boolean flash) {
        SyncVigorPayload payload = new SyncVigorPayload(Math.max(0.0F, health), flash);
        if (ServerPlayNetworking.canSend(player, payload.getId())) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    public record SyncVigorPayload(float health, boolean flash) implements CustomPayload {
        public static final Id<SyncVigorPayload> ID = new Id<>(SYNC_VIGOR_HEALTH);
        public static final PacketCodec<RegistryByteBuf, SyncVigorPayload> CODEC = CustomPayload.codecOf(
                (payload, buf) -> {
                    buf.writeFloat(payload.health);
                    buf.writeBoolean(payload.flash);
                },
                buf -> new SyncVigorPayload(buf.readFloat(), buf.readBoolean())
        );

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }
}
