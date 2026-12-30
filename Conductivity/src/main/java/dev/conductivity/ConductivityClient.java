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
        ClientPlayNetworking.registerGlobalReceiver(SwordMenuPayload.TYPE, (payload, context) -> {
            if (context.client().player == null) return;
            var player = context.client().player;
            var menu = new SwordMenu(payload.containerId(), player.getInventory(), payload.swordSlot());
            player.containerMenu = menu;
            menu.initializeContents(payload.containerId(), payload.items(), payload.carried());
            context.client().setScreenAndShow(new SwordScreen(menu, player.getInventory(),
                    net.minecraft.network.chat.Component.translatable("item.conductivity.mechanical_sword")));
        });
        ClientPlayNetworking.registerGlobalReceiver(ActformatorMenuPayload.TYPE, (payload, context) -> {
            if (context.client().player == null || context.client().level == null) return;
            var player = context.client().player;
            var blockEntity = context.client().level.getBlockEntity(payload.pos());
            net.minecraft.world.Container container = blockEntity instanceof net.minecraft.world.Container c
                    ? c : new net.minecraft.world.SimpleContainer(9);
            var menu = new ActformatorMenu(payload.containerId(), player.getInventory(), container,
                    payload.breaker(), payload.sound());
            player.containerMenu = menu;
            menu.initializeContents(payload.containerId(), payload.items(), payload.carried());
            context.client().setScreenAndShow(new ActformatorScreen(menu, player.getInventory(),
                    net.minecraft.network.chat.Component.translatable("block.conductivity.actformator")));
        });
        EntityRendererRegistry.register(ConductivityMod.LABORATORY_BREEZE, BreezeRenderer::new);
        BlockEntityRendererRegistry.register(ConductivityMod.LAB_SPAWNER_ENTITY_TYPE, LaboratorySpawnerRenderer::new);
    }
}
