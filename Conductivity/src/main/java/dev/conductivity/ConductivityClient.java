package dev.conductivity;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.BreezeRenderer;

public class ConductivityClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(AnalysisPayload.TYPE, (payload, context) ->
                context.client().setScreenAndShow(new AnalyzerScreen(payload)));
        EntityRendererRegistry.register(ConductivityMod.LABORATORY_BREEZE, BreezeRenderer::new);
        BlockEntityRendererRegistry.register(ConductivityMod.LAB_SPAWNER_ENTITY_TYPE, LaboratorySpawnerRenderer::new);
    }
}
