package dev.conductivity;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.advancements.triggers.PlayerTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

import java.util.Set;

public class ConductivityMod implements ModInitializer {
    public static final String MOD_ID = "conductivity";

    public static final Holder<MobEffect> STICKY = Registry.registerForHolder(
            BuiltInRegistries.MOB_EFFECT, Identifier.fromNamespaceAndPath(MOD_ID, "sticky"), new StickyEffect());

    public static final Item FUNCTION_CELL = registerItem("function_cell",
            new Item(itemProperties("function_cell")));
    public static final Item GLUE_CLOT = registerItem("glue_clot", new GlueClotItem(itemProperties("glue_clot")));
    public static final Item PARTICLE_ANALYZER = registerItem("particle_analyzer",
            new ParticleAnalyzerItem(itemProperties("particle_analyzer").stacksTo(1)));
    public static final Item SOUND_EFFECT_MODULE = registerItem("sound_effect_module",
            new Item(itemProperties("sound_effect_module").stacksTo(16)));

    public static final Identifier SWORD_MODULE_SPEED_ID = Identifier.fromNamespaceAndPath(MOD_ID, "sword_module_speed");
    public static final String SWORD_MODULE_ID = MOD_ID + ":sword_module";
    public static final Holder<MobEffect> COMBO = Registry.registerForHolder(
            BuiltInRegistries.MOB_EFFECT, Identifier.fromNamespaceAndPath(MOD_ID, "combo"), new ComboEffect());
    public static final net.minecraft.world.level.gamerules.GameRule<Boolean> PISTON_BLOCK_ENTITIES =
            net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder.forBoolean(false)
                    .category(net.minecraft.world.level.gamerules.GameRuleCategory.MISC)
                    .buildAndRegister(Identifier.fromNamespaceAndPath(MOD_ID, "piston_block_entities"));
    public static final Item MECHANICAL_SWORD = registerItem("mechanical_sword",
            new MechanicalSwordItem(itemProperties("mechanical_sword").stacksTo(1)
                    .durability(250).repairable(net.minecraft.tags.ItemTags.IRON_TOOL_MATERIALS)
                    .attributes(swordAttributes())
                    .component(net.minecraft.core.component.DataComponents.WEAPON,
                            new net.minecraft.world.item.component.Weapon(1))));
    public static final Item SWORD_MODULE = registerItem("sword_module",
            new SwordModule(itemProperties("sword_module").stacksTo(1)));
    public static final Item BREAKER_MODULE = registerItem("breaker_module",
            new BreakerModule(itemProperties("breaker_module").stacksTo(1)));

    public static final Block ACTFORMATOR = registerBlock("actformator",
            new ActformatorBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DISPENSER)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.PUSH_PULL)
                    .setId(blockKey("actformator"))), true);
    public static final BlockEntityType<ActformatorBlockEntity> ACTFORMATOR_ENTITY_TYPE = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, MOD_ID + ":actformator",
            new BlockEntityType<>(ActformatorBlockEntity::new, Set.of(ACTFORMATOR)));

    public static final Block GLUE_PATCH = registerBlock("glue_patch",
            new GluePatchBlock(BlockBehaviour.Properties.of().setId(blockKey("glue_patch"))
                    .noCollision().noOcclusion().instabreak()
                    .sound(SoundType.SLIME_BLOCK).friction(0.8f).noLootTable()), false);
    public static final Block RESISTOR = registerBlock("resistor",
            new ResistorBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.REDSTONE_BLOCK)
                    .setId(blockKey("resistor"))), true);
    public static final BlockEntityType<ResistorBlockEntity> RESISTOR_ENTITY_TYPE = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, MOD_ID + ":resistor",
            new BlockEntityType<>(ResistorBlockEntity::new, Set.of(RESISTOR)));
    public static final Block ABSORBED_REDSTONE_BLOCK = registerBlock("absorbed_redstone_block",
            new AbsorbedRedstoneBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.REDSTONE_BLOCK)
                    .setId(blockKey("absorbed_redstone_block"))), false);
    public static final Block LAB_SPAWNER = registerBlock("laboratory_spawner",
            new LaboratorySpawnerBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SPAWNER)
                    .setId(blockKey("laboratory_spawner")).strength(40.0f).noLootTable()), false);
    public static final BlockEntityType<LaboratorySpawnerBlockEntity> LAB_SPAWNER_ENTITY_TYPE = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, MOD_ID + ":laboratory_spawner",
            new BlockEntityType<>(LaboratorySpawnerBlockEntity::new, Set.of(LAB_SPAWNER)));
    public static final EntityType<LaboratoryBreeze> LABORATORY_BREEZE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, MOD_ID + ":laboratory_breeze",
            EntityType.Builder.of(LaboratoryBreeze::new, MobCategory.MONSTER)
                    .sized(0.7f, 2.0f).noLootTable()
                    .build(ResourceKey.create(Registries.ENTITY_TYPE,
                            Identifier.fromNamespaceAndPath(MOD_ID, "laboratory_breeze"))));

    public static final ResourceKey<JukeboxSong> DEJA_VU_SONG = ResourceKey.create(Registries.JUKEBOX_SONG,
            Identifier.fromNamespaceAndPath(MOD_ID, "deja_vu"));
    public static final Item LABORATORY_MAP = registerItem("laboratory_map",
            new LaboratoryMapItem(itemProperties("laboratory_map").stacksTo(16)));
    public static final SoundEvent DEJA_VU_SOUND = Registry.register(BuiltInRegistries.SOUND_EVENT,
            MOD_ID + ":deja_vu", SoundEvent.createVariableRangeEvent(
                    Identifier.fromNamespaceAndPath(MOD_ID, "deja_vu")));
    public static final Item DEJA_VU_DISC = registerItem("deja_vu_disc", new DejaVuDiscItem(
            itemProperties("deja_vu_disc").stacksTo(1).jukeboxPlayable(DEJA_VU_SONG)));
    public static final Item RECIPE_TEMPLATE = registerItem("recipe_template",
            new RecipeTemplateItem(itemProperties("recipe_template").stacksTo(16)));
    public static final Item PULSE_ARMOR_TRIM_TEMPLATE = registerItem("pulse_armor_trim_smithing_template",
            net.minecraft.world.item.SmithingTemplateItem.createArmorTrimTemplate(
                    itemProperties("pulse_armor_trim_smithing_template").stacksTo(1)));
    public static final Holder<MapDecorationType> LABORATORY_MAP_MARKER = Registry.registerForHolder(
            BuiltInRegistries.MAP_DECORATION_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "laboratory"),
            new MapDecorationType(Identifier.fromNamespaceAndPath(MOD_ID, "laboratory"), false, true));
    public static final StructureType<LaboratoryStructure> LABORATORY_STRUCTURE_TYPE = Registry.register(
            BuiltInRegistries.STRUCTURE_TYPE, MOD_ID + ":laboratory",
            (StructureType<LaboratoryStructure>) () -> LaboratoryStructure.CODEC);
    public static final StructurePieceType LABORATORY_PIECE_TYPE = Registry.register(
            BuiltInRegistries.STRUCTURE_PIECE, MOD_ID + ":laboratory",
            (StructurePieceType.ContextlessType) LaboratoryStructure.Piece::new);

    public static final PlayerTrigger REDSTONE_SIGNAL = (PlayerTrigger) Registry.register(
            BuiltInRegistries.TRIGGER_TYPES, MOD_ID + ":redstone_signal", new PlayerTrigger());
    public static final PlayerTrigger DOOR_MECHANISM = (PlayerTrigger) Registry.register(
            BuiltInRegistries.TRIGGER_TYPES, MOD_ID + ":door_mechanism", new PlayerTrigger());
    public static final PlayerTrigger LABORATORY_ENTER = (PlayerTrigger) Registry.register(
            BuiltInRegistries.TRIGGER_TYPES, MOD_ID + ":laboratory_enter", new PlayerTrigger());
    public static final PlayerTrigger RECIPE_LEARNED = (PlayerTrigger) Registry.register(
            BuiltInRegistries.TRIGGER_TYPES, MOD_ID + ":recipe_learned", new PlayerTrigger());
    public static final PlayerTrigger DEJA_VU_DISC_ACQUIRED = (PlayerTrigger) Registry.register(
            BuiltInRegistries.TRIGGER_TYPES, MOD_ID + ":deja_vu_disc_acquired", new PlayerTrigger());

    private static net.minecraft.world.item.component.ItemAttributeModifiers swordAttributes() {
        return net.minecraft.world.item.component.ItemAttributeModifiers.builder()
                .add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE,
                        new net.minecraft.world.entity.ai.attributes.AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID,
                                6.0, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE),
                        net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED,
                        new net.minecraft.world.entity.ai.attributes.AttributeModifier(Item.BASE_ATTACK_SPEED_ID,
                                -2.4, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE),
                        net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
                .build();
    }

    private static ResourceKey<Block> blockKey(String name) {
        return ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(MOD_ID, name));
    }

    private static ResourceKey<Item> itemKey(String name) {
        return ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, name));
    }

    private static Item.Properties itemProperties(String name) {
        return new Item.Properties().setId(itemKey(name));
    }

    private static Item registerItem(String name, Item item) {
        return Registry.register(BuiltInRegistries.ITEM, MOD_ID + ":" + name, item);
    }

    private static Block registerBlock(String name, Block block, boolean withItem) {
        Block registered = Registry.register(BuiltInRegistries.BLOCK, MOD_ID + ":" + name, block);
        if (withItem) {
            Registry.register(BuiltInRegistries.ITEM, MOD_ID + ":" + name,
                    new BlockItem(registered, itemProperties(name)));
        }
        return registered;
    }

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.clientboundPlay().register(AnalysisPayload.TYPE, AnalysisPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SwordMenuPayload.TYPE, SwordMenuPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ActformatorMenuPayload.TYPE, ActformatorMenuPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RecordedSoundPayload.TYPE, RecordedSoundPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(RecordedSoundPayload.TYPE, (payload, context) ->
                context.server().execute(() -> DejaVuDiscManager.record(context.player(), payload)));
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            checkAchievements(server);
            DejaVuDiscManager.tick(server);
        });
        FabricDefaultAttributeRegistry.register(LABORATORY_BREEZE, LaboratoryBreeze.createAttributes().build());
        LootTableEvents.MODIFY_DROPS.register((table, context, drops) -> {
            boolean camp = table.is(BuiltInLootTables.ABANDONED_CAMP_COMMON_CHEST)
                    || table.is(BuiltInLootTables.ABANDONED_CAMP_BARREL);
            if (camp && context.getRandom().nextFloat() < 0.04f) drops.add(new ItemStack(LABORATORY_MAP));
        });
        RecipeTemplateManager.registerDefaults();
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.REDSTONE_BLOCKS).register(output -> {
            output.accept(ACTFORMATOR);
            output.accept(GLUE_CLOT);
            output.accept(SOUND_EFFECT_MODULE);
            output.accept(MECHANICAL_SWORD);
            output.accept(SWORD_MODULE);
            output.accept(BREAKER_MODULE);
            output.accept(RESISTOR);
            output.accept(DEJA_VU_DISC);
        });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output -> {
            output.accept(PARTICLE_ANALYZER);
            output.accept(LABORATORY_MAP);
        });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(output -> {
            output.accept(FUNCTION_CELL);
            output.accept(RECIPE_TEMPLATE);
            output.accept(PULSE_ARMOR_TRIM_TEMPLATE);
        });
    }

    private void checkAchievements(MinecraftServer server) {
        if (server.getTickCount() % 10 != 0) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (hasRedstoneSignal(player)) REDSTONE_SIGNAL.trigger(player);
            if (hasDoorMechanism(player)) DOOR_MECHANISM.trigger(player);
            if (player.level() instanceof ServerLevel level
                    && LaboratoryLocations.get(level).isInsideLaboratory(player.blockPosition())) {
                LABORATORY_ENTER.trigger(player);
            }
            if (DejaVuDiscItem.hasInInventory(player)) DEJA_VU_DISC_ACQUIRED.trigger(player);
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
