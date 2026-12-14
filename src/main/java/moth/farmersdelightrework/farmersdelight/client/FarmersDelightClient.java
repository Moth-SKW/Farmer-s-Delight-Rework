package moth.farmersdelightrework.farmersdelight.client;

import moth.farmersdelightrework.FarmersDelightRework;
import moth.farmersdelightrework.farmersdelight.FarmersDelightNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

public final class FarmersDelightClient {
    private FarmersDelightClient() {}

    public static void init() {
        ClientPlayNetworking.registerGlobalReceiver(FarmersDelightNetworking.SyncVigorPayload.ID,
                (payload, context) -> context.client().execute(
                        () -> FarmersDelightHudState.setVigorHealth(payload.health(), payload.flash())));
        HudElementRegistry.attachElementAfter(VanillaHudElements.HEALTH_BAR,
                FarmersDelightRework.id("heart_overlays"), FarmersDelightHeartHud::render);
    }
}
