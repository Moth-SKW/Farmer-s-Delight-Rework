package moth.farmersdelightrework;

import moth.farmersdelightrework.farmersdelight.client.FarmersDelightClient;
import net.fabricmc.api.ClientModInitializer;

public final class FarmersDelightReworkClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FarmersDelightClient.init();
    }
}
