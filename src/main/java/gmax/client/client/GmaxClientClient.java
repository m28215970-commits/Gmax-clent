package gmax.client.client;

import gmax.client.client.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;

public class GmaxClientClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModuleManager.init();
    }
}
