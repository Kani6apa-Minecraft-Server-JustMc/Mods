package dev.conductivity;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.advancements.triggers.PlayerTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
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
    public static final Block ELECTROMAGNET = registerBlock("electromagnet",
            new ElectromagnetBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.REDSTONE_BLOCK)), true);

    public static final PlayerTrigger REDSTONE_SIGNAL = (PlayerTrigger) Registry.register(
            BuiltInRegistries.TRIGGER_TYPES, MOD_ID + ":redstone_signal", new PlayerTrigger());
    public static final PlayerTrigger DOOR_MECHANISM = (PlayerTrigger) Registry.register(
            BuiltInRegistries.TRIGGER_TYPES, MOD_ID + ":door_mechanism", new PlayerTrigger());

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
        ServerTickEvents.END_SERVER_TICK.register(this::checkAchievements);
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.REDSTONE_BLOCKS).register(output -> {
            output.accept(ACTFORMATOR);
            output.accept(GLUE_CLOT);
            output.accept(SOUND_EFFECT_MODULE);
            output.accept(ELECTROMAGNET);
        });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output ->
                output.accept(PARTICLE_ANALYZER));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(output ->
                output.accept(FUNCTION_CELL));
    }

    private void checkAchievements(MinecraftServer server) {
        if (server.getTickCount() % 10 != 0) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (hasRedstoneSignal(player)) REDSTONE_SIGNAL.trigger(player);
            if (hasDoorMechanism(player)) DOOR_MECHANISM.trigger(player);
        }
    }

    private boolean hasRedstoneSignal(ServerPlayer player) {
        BlockPos center = player.blockPosition();
        var level = player.level();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-2, -2, -2), center.offset(2, 2, 2))) {
            BlockState state = level.getBlockState(pos);
            if (state.getOwnSignal(level, pos) > 0 || state.getDirectSignal(level, pos, Direction.UP) > 0
                    || state.getSignal(level, pos, Direction.UP) > 0) return true;
        }
        return false;
    }

    private boolean hasDoorMechanism(ServerPlayer player) {
        BlockPos center = player.blockPosition();
        var level = player.level();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-3, -3, -3), center.offset(3, 3, 3))) {
            if (!(level.getBlockState(pos).getBlock() instanceof DoorBlock)) continue;
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                if (level.getBlockState(pos.relative(direction)).getBlock() instanceof PressurePlateBlock) return true;
            }
        }
        return false;
    }
}
