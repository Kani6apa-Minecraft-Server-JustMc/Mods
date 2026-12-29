package dev.conductivity;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;

public class ConductivityMod implements ModInitializer {
    public static final String MOD_ID = "conductivity";

    public static final Holder<MobEffect> STICKY = Registry.registerForHolder(
            BuiltInRegistries.MOB_EFFECT, Identifier.fromNamespaceAndPath(MOD_ID, "sticky"), new StickyEffect());

    public static final Item FUNCTION_CELL = registerItem("function_cell",
            new Item(new Item.Properties()));
    public static final Item GLUE_CLOT = registerItem("glue_clot", new GlueClotItem(new Item.Properties()));
    public static final Item PARTICLE_ANALYZER = registerItem("particle_analyzer",
            new ParticleAnalyzerItem(new Item.Properties().stacksTo(1)));
    public static final Item SOUND_EFFECT_MODULE = registerItem("sound_effect_module",
            new Item(new Item.Properties().stacksTo(16)));

    public static final Block ACTFORMATOR = registerBlock("actformator",
            new ActformatorBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DISPENSER)), true);
    public static final Block GLUE_PATCH = registerBlock("glue_patch",
            new GluePatchBlock(BlockBehaviour.Properties.of()
                    .noCollision().noOcclusion().instabreak()
                    .sound(SoundType.SLIME_BLOCK).friction(0.8f).noLootTable()), false);

    private static Item registerItem(String name, Item item) {
        return Registry.register(BuiltInRegistries.ITEM, MOD_ID + ":" + name, item);
    }

    private static Block registerBlock(String name, Block block, boolean withItem) {
        Block registered = Registry.register(BuiltInRegistries.BLOCK, MOD_ID + ":" + name, block);
        if (withItem) {
            Registry.register(BuiltInRegistries.ITEM, MOD_ID + ":" + name,
                    new BlockItem(registered, new Item.Properties()));
        }
        return registered;
    }

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.clientboundPlay().register(AnalysisPayload.TYPE, AnalysisPayload.CODEC);
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.REDSTONE_BLOCKS).register(output -> {
            output.accept(ACTFORMATOR);
            output.accept(GLUE_CLOT);
            output.accept(SOUND_EFFECT_MODULE);
        });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output ->
                output.accept(PARTICLE_ANALYZER));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(output ->
                output.accept(FUNCTION_CELL));
    }
}
