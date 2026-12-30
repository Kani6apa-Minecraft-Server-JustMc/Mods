package dev.conductivity;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

import java.util.List;
import java.util.Optional;

public final class LaboratoryStructure extends Structure {
    public static final MapCodec<LaboratoryStructure> CODEC = simpleCodec(LaboratoryStructure::new);

    public LaboratoryStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int steps = 12 + context.random().nextInt(9);
        int minY = Math.max(-49, context.heightAccessor().getMinY() + 1);
        int x = context.chunkPos().getMiddleBlockX();
        int z = context.chunkPos().getMiddleBlockZ();
        int surface = context.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG,
                context.heightAccessor(), context.randomState());
        int entranceSurface = context.chunkGenerator().getFirstOccupiedHeight(x, z + steps + 19,
                Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        surface = Math.min(surface, entranceSurface);
        int maxY = Math.min(40, Math.min(surface - steps - 5, context.heightAccessor().getMaxY() - steps - 4));
        if (minY > maxY) return Optional.empty();
        int y = minY + context.random().nextInt(maxY - minY + 1);
        BlockPos origin = new BlockPos(x, y, z);
        long seed = context.random().nextLong();
        return Optional.of(new GenerationStub(origin, builder ->
                builder.addPiece(new Piece(origin, steps, seed))));
    }

    @Override
    public StructureType<?> type() {
        return ConductivityMod.LABORATORY_STRUCTURE_TYPE;
    }

    public static final class Piece extends StructurePiece {
        private final BlockPos origin;
        private final int steps;
        private final long seed;

        private Piece(BlockPos origin, int steps, long seed) {
            super(ConductivityMod.LABORATORY_PIECE_TYPE, 0, BoundingBox.fromCorners(
                    origin.offset(-1, -1, -1), origin.offset(9, steps + 3, steps + 19)));
            this.origin = origin;
            this.steps = steps;
            this.seed = seed;
            setOrientation(Direction.SOUTH);
        }

        public Piece(CompoundTag tag) {
            super(ConductivityMod.LABORATORY_PIECE_TYPE, tag);
            this.origin = BlockPos.of(tag.getLongOr("Origin", 0L));
            this.steps = tag.getIntOr("Steps", 12);
            this.seed = tag.getLongOr("Seed", 0L);
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
            tag.putLong("Origin", origin.asLong());
            tag.putInt("Steps", steps);
            tag.putLong("Seed", seed);
        }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                                RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pos) {
            buildRoom(level, chunkBox);
            if (chunkPos.equals(ChunkPos.containing(origin))) {
                LaboratoryLocations locations = LaboratoryLocations.get(level.getLevel());
                locations.add(origin.offset(4, 0, 16));
                locations.addRoom(origin);
            }
        }

        private RandomSource random(long salt) {
            return RandomSource.create(seed ^ origin.asLong() ^ salt);
        }

        private void buildRoom(WorldGenLevel level, BoundingBox chunkBox) {
            buildShell(level, chunkBox);
            buildFurniture(level, chunkBox);
            buildSpawner(level, chunkBox);
            buildDecor(level, chunkBox);
            buildTraps(level, chunkBox);
            buildEntrance(level, chunkBox);
        }

        private void buildShell(WorldGenLevel level, BoundingBox chunkBox) {
            for (int x = -1; x <= 9; x++) {
                for (int z = -1; z <= 15; z++) {
                    for (int y = -1; y <= 3; y++) {
                        BlockPos pos = origin.offset(x, y, z);
                        boolean wall = x == -1 || x == 9 || z == -1 || z == 15;
                        boolean floor = y == -1 && x >= 0 && x <= 8 && z >= 0 && z <= 14;
                        boolean ceiling = y == 3;
                        if (floor) {
                            set(level, chunkBox, pos, Blocks.CALCITE);
                        } else if (wall) {
                            if (y == -1) {
                                set(level, chunkBox, pos, Blocks.POLISHED_DIORITE);
                            } else {
                                set(level, chunkBox, pos, random(pos.asLong() ^ 0x11L).nextFloat() < 0.22f
                                        ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS);
                            }
                        } else if (ceiling) {
                            set(level, chunkBox, pos, random(pos.asLong() ^ 0x12L).nextFloat() < 0.12f
                                    ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS);
                        } else {
                            set(level, chunkBox, pos, Blocks.AIR);
                        }
                    }
                }
            }
            for (int x = 3; x <= 4; x++) {
                for (int y = 0; y <= 2; y++) set(level, chunkBox, origin.offset(x, y, 15), Blocks.AIR);
            }
        }

        private void buildFurniture(WorldGenLevel level, BoundingBox chunkBox) {
            fillBarrel(level, chunkBox, origin.offset(0, 0, 0));
            fillBarrel(level, chunkBox, origin.offset(8, 0, 0));
            fillBarrel(level, chunkBox, origin.offset(0, 0, 14));
            fillBarrel(level, chunkBox, origin.offset(8, 0, 14));

            set(level, chunkBox, origin.offset(2, 0, 10), Blocks.COBBLESTONE_STAIRS.defaultBlockState()
                    .setValue(StairBlock.FACING, Direction.SOUTH).setValue(StairBlock.HALF, Half.BOTTOM));
            set(level, chunkBox, origin.offset(7, 0, 10), Blocks.QUARTZ_BLOCK);
            set(level, chunkBox, origin.offset(6, 0, 10), Blocks.CHEST);
            set(level, chunkBox, origin.offset(6, 1, 10), Blocks.QUARTZ_STAIRS.defaultBlockState()
                    .setValue(StairBlock.FACING, Direction.SOUTH).setValue(StairBlock.HALF, Half.TOP));
            fillChest(level, chunkBox, origin.offset(6, 0, 10));
        }

        private void fillBarrel(WorldGenLevel level, BoundingBox chunkBox, BlockPos pos) {
            set(level, chunkBox, pos, Blocks.BARREL);
            if (!chunkBox.isInside(pos)) return;
            level.getBlockEntity(pos, BlockEntityTypes.BARREL).ifPresent(barrel -> fillBarrel(barrel, pos));
        }

        private void fillBarrel(BarrelBlockEntity barrel, BlockPos pos) {
            RandomSource random = random(pos.asLong() ^ 0x21L);
            int slots = 3 + random.nextInt(4);
            for (int i = 0; i < slots; i++) {
                Item item = switch (random.nextInt(7)) {
                    case 0 -> Items.BONE;
                    case 1 -> Items.ROTTEN_FLESH;
                    case 2 -> Items.REDSTONE;
                    case 3 -> Items.GUNPOWDER;
                    case 4 -> Items.IRON_INGOT;
                    case 5 -> Items.GLASS_BOTTLE;
                    default -> Items.COBBLESTONE;
                };
                int count = item == Items.IRON_INGOT ? 1 + random.nextInt(2) : 1 + random.nextInt(4);
                putInEmptySlot(barrel, new ItemStack(item, count));
            }
            if (random.nextFloat() < 0.18f) {
                putInEmptySlot(barrel, new ItemStack(ConductivityMod.DEJA_VU_DISC));
            }
            if (random.nextFloat() < 0.12f) {
                putInEmptySlot(barrel, new ItemStack(ConductivityMod.PULSE_ARMOR_TRIM_TEMPLATE));
            }
            barrel.setChanged();
        }

        private void putInEmptySlot(BarrelBlockEntity barrel, ItemStack stack) {
            for (int slot = 0; slot < barrel.getContainerSize(); slot++) {
                if (!barrel.getItem(slot).isEmpty()) continue;
                barrel.setItem(slot, stack);
                return;
            }
        }

        private void fillChest(WorldGenLevel level, BoundingBox chunkBox, BlockPos pos) {
            set(level, chunkBox, pos, Blocks.CHEST);
            if (!chunkBox.isInside(pos)) return;
            level.getBlockEntity(pos, BlockEntityTypes.CHEST).ifPresent(chest -> fillChest(chest, pos));
        }

        private void fillChest(ChestBlockEntity chest, BlockPos pos) {
            RandomSource random = random(pos.asLong() ^ 0x22L);
            int slot = 0;
            chest.setItem(slot++, new ItemStack(Items.DIAMOND, 1 + random.nextInt(2)));
            chest.setItem(slot++, new ItemStack(Items.BONE, 1 + random.nextInt(3)));
            chest.setItem(slot++, new ItemStack(Items.ROTTEN_FLESH, 1 + random.nextInt(3)));
            int cells = random.nextInt(3);
            if (cells > 0) chest.setItem(slot++, new ItemStack(ConductivityMod.FUNCTION_CELL, cells));
            for (ItemStack template : RecipeTemplateManager.randomTemplates(random, 1 + random.nextInt(2))) {
                chest.setItem(slot++, template);
            }
            chest.setChanged();
        }

        private void buildSpawner(WorldGenLevel level, BoundingBox chunkBox) {
            BlockPos pos = origin.offset(4, 0, 7);
            set(level, chunkBox, pos, ConductivityMod.LAB_SPAWNER);
            if (chunkBox.isInside(pos)) {
                level.getBlockEntity(pos, ConductivityMod.LAB_SPAWNER_ENTITY_TYPE).ifPresent(spawner ->
                        spawner.setEntityId(ConductivityMod.LABORATORY_BREEZE, random(pos.asLong() ^ 0x31L)));
            }
            for (int i = 0; i < 12; i++) {
                RandomSource random = random(origin.asLong() ^ 0x32L ^ i);
                int x = 1 + random.nextInt(7);
                int z = 1 + random.nextInt(13);
                BlockPos target = origin.offset(x, 1 + random.nextInt(2), z);
                if (!chunkBox.isInside(target) || !level.getBlockState(target).isAir()
                        || target.distSqr(pos) <= 2) continue;
                set(level, chunkBox, target, Blocks.COBWEB);
            }
            addVine(level, chunkBox, origin.offset(4, 1, 1), Direction.NORTH);
            addVine(level, chunkBox, origin.offset(4, 2, 13), Direction.SOUTH);
            addVine(level, chunkBox, origin.offset(1, 1, 7), Direction.WEST);
            addVine(level, chunkBox, origin.offset(7, 2, 7), Direction.EAST);
        }

        private void addVine(WorldGenLevel level, BoundingBox chunkBox, BlockPos pos, Direction direction) {
            BlockState state = Blocks.VINE.defaultBlockState();
            state = switch (direction) {
                case NORTH -> state.setValue(VineBlock.NORTH, true);
                case SOUTH -> state.setValue(VineBlock.SOUTH, true);
                case WEST -> state.setValue(VineBlock.WEST, true);
                case EAST -> state.setValue(VineBlock.EAST, true);
                default -> state.setValue(VineBlock.UP, true);
            };
            set(level, chunkBox, pos, state);
        }

        private void buildDecor(WorldGenLevel level, BoundingBox chunkBox) {
            for (int i = 0; i < 7; i++) {
                RandomSource random = random(origin.asLong() ^ 0x41L ^ i);
                int x = 1 + random.nextInt(7);
                int z = 2 + random.nextInt(10);
                int type = random.nextInt(6);
                BlockPos pos = origin.offset(x, 0, z);
                if (!chunkBox.isInside(pos) || !level.getBlockState(pos).isAir()
                        || pos.distSqr(origin.offset(4, 0, 7)) < 4) continue;
                switch (type) {
                    case 0 -> set(level, chunkBox, pos, Blocks.BREWING_STAND);
                    case 1 -> set(level, chunkBox, pos, Blocks.CAULDRON);
                    case 2 -> set(level, chunkBox, pos, Blocks.CRAFTING_TABLE);
                    case 3 -> set(level, chunkBox, pos, Blocks.LECTERN);
                    case 4 -> set(level, chunkBox, pos, Blocks.COBWEB);
                    default -> set(level, chunkBox, pos, Blocks.BARREL);
                }
            }
        }

        private void buildTraps(WorldGenLevel level, BoundingBox chunkBox) {
            int attempts = 2 + random(origin.asLong() ^ 0x51L).nextInt(3);
            for (int i = 0; i < attempts; i++) {
                RandomSource random = random(origin.asLong() ^ 0x52L ^ i);
                BlockPos plate = origin.offset(1 + random.nextInt(7), 0, 2 + random.nextInt(10));
                BlockPos dispenser = plate.below();
                ItemStack trap = randomTrap(random);
                if (!chunkBox.isInside(plate) || !level.getBlockState(plate).isAir()
                        || plate.distSqr(origin.offset(4, 0, 7)) < 6) continue;
                set(level, chunkBox, dispenser, Blocks.DISPENSER.defaultBlockState()
                        .setValue(DispenserBlock.FACING, Direction.UP));
                fillDispenser(level, chunkBox, dispenser, trap);
                set(level, chunkBox, plate, Blocks.STONE_PRESSURE_PLATE);
            }
        }

        private ItemStack randomTrap(RandomSource random) {
            return switch (random.nextInt(5)) {
                case 0 -> new ItemStack(Items.TNT);
                case 1 -> new ItemStack(Items.LAVA_BUCKET);
                case 2 -> new ItemStack(Items.ARROW, 4 + random.nextInt(5));
                case 3 -> stickyPotion();
                default -> new ItemStack(Items.SPLASH_POTION);
            };
        }

        private ItemStack stickyPotion() {
            ItemStack stack = new ItemStack(Items.SPLASH_POTION);
            stack.set(net.minecraft.core.component.DataComponents.POTION_CONTENTS, new PotionContents(
                    Optional.empty(), Optional.empty(),
                    List.of(new net.minecraft.world.effect.MobEffectInstance(ConductivityMod.STICKY, 1200)),
                    Optional.of("Взрывное зелье клейкости")));
            return stack;
        }

        private void buildEntrance(WorldGenLevel level, BoundingBox chunkBox) {
            int startZ = 16;
            for (int i = 0; i < steps; i++) {
                int stepY = i;
                int z = startZ + i;
                for (int x = 3; x <= 4; x++) {
                    for (int supportY = -1; supportY < stepY; supportY++) {
                        set(level, chunkBox, origin.offset(x, supportY, z), Blocks.STONE_BRICKS);
                    }
                    set(level, chunkBox, origin.offset(x, stepY, z), Blocks.COBBLESTONE_STAIRS.defaultBlockState()
                            .setValue(StairBlock.FACING, Direction.SOUTH).setValue(StairBlock.HALF, Half.BOTTOM));
                    set(level, chunkBox, origin.offset(x, stepY + 1, z), Blocks.AIR);
                    set(level, chunkBox, origin.offset(x, stepY + 2, z), Blocks.AIR);
                    set(level, chunkBox, origin.offset(x, stepY + 3, z), Blocks.STONE_BRICKS);
                }
                for (int wallY = -1; wallY <= i + 2; wallY++) {
                    set(level, chunkBox, origin.offset(2, wallY, z), Blocks.STONE_BRICKS);
                    set(level, chunkBox, origin.offset(5, wallY, z), Blocks.STONE_BRICKS);
                }
            }

            int topY = steps;
            int corridorZ = startZ + steps;
            for (int z = corridorZ; z <= corridorZ + 3; z++) {
                for (int x = 3; x <= 4; x++) {
                    for (int supportY = -1; supportY < topY; supportY++) {
                        set(level, chunkBox, origin.offset(x, supportY, z), Blocks.STONE_BRICKS);
                    }
                    for (int y = 0; y <= 2; y++) set(level, chunkBox, origin.offset(x, topY + y, z), Blocks.AIR);
                    set(level, chunkBox, origin.offset(x, topY + 3, z), Blocks.STONE_BRICKS);
                }
                for (int y = -1; y <= topY + 2; y++) {
                    set(level, chunkBox, origin.offset(2, y, z), Blocks.STONE_BRICKS);
                    set(level, chunkBox, origin.offset(5, y, z), Blocks.STONE_BRICKS);
                }
            }

            for (int x = 3; x <= 4; x++) {
                set(level, chunkBox, origin.offset(x, topY, corridorZ + 1), Blocks.STONE_PRESSURE_PLATE);
                set(level, chunkBox, origin.offset(x, topY, corridorZ + 2), Blocks.REDSTONE_WIRE);
                setDoor(level, chunkBox, origin.offset(x, topY, corridorZ + 3), DoubleBlockHalf.LOWER);
                setDoor(level, chunkBox, origin.offset(x, topY + 1, corridorZ + 3), DoubleBlockHalf.UPPER);
            }
            BlockPos trapPos = origin.offset(4, topY - 1, corridorZ + 1);
            set(level, chunkBox, trapPos, Blocks.DISPENSER.defaultBlockState()
                    .setValue(DispenserBlock.FACING, Direction.UP));
            fillDispenser(level, chunkBox, trapPos, stickyPotion());
        }

        private void setDoor(WorldGenLevel level, BoundingBox chunkBox, BlockPos pos, DoubleBlockHalf half) {
            set(level, chunkBox, pos, Blocks.IRON_DOOR.defaultBlockState()
                    .setValue(DoorBlock.FACING, Direction.SOUTH).setValue(DoorBlock.HALF, half)
                    .setValue(DoorBlock.OPEN, false).setValue(DoorBlock.POWERED, false));
        }

        private void fillDispenser(WorldGenLevel level, BoundingBox chunkBox, BlockPos pos, ItemStack stack) {
            if (!chunkBox.isInside(pos)) return;
            level.getBlockEntity(pos, BlockEntityTypes.DISPENSER).ifPresent(dispenser -> {
                dispenser.setItem(0, stack);
                dispenser.setChanged();
            });
        }

        private void set(WorldGenLevel level, BoundingBox chunkBox, BlockPos pos, Block block) {
            set(level, chunkBox, pos, block.defaultBlockState());
        }

        private void set(WorldGenLevel level, BoundingBox chunkBox, BlockPos pos, BlockState state) {
            if (chunkBox.isInside(pos)) level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }
}
