package dev.conductivity;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class ConductivityClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(AnalysisPayload.TYPE, (payload, context) ->
                context.client().setScreenAndShow(new AnalyzerScreen(payload)));
    }
}
