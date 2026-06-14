package org.darkreaper.darkhack.modules;

import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.*;
import net.minecraft.item.HoeItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.gen.feature.TreeFeature;
import org.apache.commons.lang3.tuple.Pair;
import org.darkreaper.darkhack.DarkHack;
import org.darkreaper.darkhack.utils.InventoryUtils;
import org.darkreaper.darkhack.utils.WorldUtils;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BetterAutoFarm extends Module {

    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgPlant = settings.createGroup("Plant");
    private final SettingGroup sgHarvest = settings.createGroup("Harvest");
    private final SettingGroup sgBonemeal = settings.createGroup("Bonemeal");

    // General

    private final Setting<Double> rangeSetting = sgGeneral.add(new DoubleSetting.Builder()
        .name("range")
        .description("Farming reach.")
        .defaultValue(4.5)
        .min(1)
        .max(6)
        .sliderMax(6)
        .build()
    );

    private final Setting<Boolean> tillSetting = sgGeneral.add(new BoolSetting.Builder()
        .name("till")
        .description("Tills dirt around you.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> tillPath = sgGeneral.add(new BoolSetting.Builder()
        .name("till-path")
        .description("Tills dirt paths too.")
        .defaultValue(false)
        .visible(tillSetting::get)
        .build()
    );

    private final Setting<Boolean> wateredOnly = sgGeneral.add(new BoolSetting.Builder()
        .name("watered-only")
        .description("Only tills watered dirt.")
        .defaultValue(true)
        .visible(tillSetting::get)
        .build()
    );

    // Harvest

    private final Setting<Boolean> harvestSetting = sgGeneral.add(new BoolSetting.Builder()
        .name("harvest")
        .description("Harvests grown crops.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> cropsHarvest = sgHarvest.add(new BoolSetting.Builder()
        .name("crops")
        .description("Harvests wheat, carrots, potato & beetroot.")
        .defaultValue(true)
        .visible(harvestSetting::get)
        .build()
    );

    private final Setting<Boolean> stemCropsHarvest = sgHarvest.add(new BoolSetting.Builder()
        .name("stem-crops")
        .description("Harvests melons/pumpkins.")
        .defaultValue(true)
        .visible(harvestSetting::get)
        .build()
    );

    private final Setting<Boolean> netherWartHarvest = sgHarvest.add(new BoolSetting.Builder()
        .name("nether-wart")
        .description("Harvests nether wart.")
        .defaultValue(true)
        .visible(harvestSetting::get)
        .build()
    );

    private final Setting<Boolean> cocoaHarvest = sgHarvest.add(new BoolSetting.Builder()
        .name("cocoa")
        .description("Harvests cocoa beans.")
        .defaultValue(true)
        .visible(harvestSetting::get)
        .build()
    );

    private final Setting<Boolean> sweetBerriesHarvest = sgHarvest.add(new BoolSetting.Builder()
        .name("sweet-berries")
        .description("Harvests sweet berries.")
        .defaultValue(false)
        .visible(harvestSetting::get)
        .build()
    );

    private final Setting<Boolean> sugarCaneHarvest = sgHarvest.add(new BoolSetting.Builder()
        .name("sugar-cane")
        .description("Harvests sugar canes.")
        .defaultValue(false)
        .visible(harvestSetting::get)
        .build()
    );

    private final Setting<Boolean> cactusHarvest = sgHarvest.add(new BoolSetting.Builder()
        .name("cactus")
        .description("Harvests cactuses.")
        .defaultValue(false)
        .visible(harvestSetting::get)
        .build()
    );

    private final Setting<Boolean> glowBerriesHarvest = sgHarvest.add(new BoolSetting.Builder()
        .name("glow-berries")
        .description("Harvests glow berries.")
        .defaultValue(false)
        .visible(harvestSetting::get)
        .build()
    );

    private final Setting<Boolean> kelpHarvest = sgHarvest.add(new BoolSetting.Builder()
        .name("kelp")
        .description("Harvests kelp.")
        .defaultValue(false)
        .visible(harvestSetting::get)
        .build()
    );

    // Plant

    private final Setting<Boolean> plantSetting = sgGeneral.add(new BoolSetting.Builder()
        .name("plant")
        .description("Plants crops around you.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> cropsPlant = sgPlant.add(new BoolSetting.Builder()
        .name("crops")
        .description("Plants wheat, carrots, potato & beetroot.")
        .defaultValue(true)
        .visible(plantSetting::get)
        .build()
    );

    private final Setting<Boolean> stemCropsPlant = sgPlant.add(new BoolSetting.Builder()
        .name("stem-crops")
        .description("Plants melons/pumpkins.")
        .defaultValue(true)
        .visible(plantSetting::get)
        .build()
    );

    private final Setting<Boolean> netherWartPlant = sgPlant.add(new BoolSetting.Builder()
        .name("nether-wart")
        .description("Plants nether wart.")
        .defaultValue(true)
        .visible(plantSetting::get)
        .build()
    );

    private final Setting<Boolean> cocoaPlant = sgPlant.add(new BoolSetting.Builder()
        .name("cocoa")
        .description("Plants cocoa beans.")
        .defaultValue(true)
        .visible(plantSetting::get)
        .build()
    );

    private final Setting<Boolean> sweetBerriesPlant = sgPlant.add(new BoolSetting.Builder()
        .name("sweet-berries")
        .description("Plants sweet berries.")
        .defaultValue(false)
        .visible(plantSetting::get)
        .build()
    );

    private final Setting<Boolean> sugarCanePlant = sgPlant.add(new BoolSetting.Builder()
        .name("sugar-cane")
        .description("Plants sugar canes.")
        .defaultValue(false)
        .visible(plantSetting::get)
        .build()
    );

    private final Setting<Boolean> cactusPlant = sgPlant.add(new BoolSetting.Builder()
        .name("cactus")
        .description("Plants cactuses.")
        .defaultValue(false)
        .visible(plantSetting::get)
        .build()
    );

    private final Setting<Boolean> glowBerriesPlant = sgPlant.add(new BoolSetting.Builder()
        .name("glow-berries")
        .description("Plants glow berries.")
        .defaultValue(false)
        .visible(plantSetting::get)
        .build()
    );

    private final Setting<List<Block>> glowBerriesBlocks = sgPlant.add(new BlockListSetting.Builder()
        .name("edit-blocks")
        .description("Edit the blocks to plant glow berries on.")
        .defaultValue(Blocks.STONE,
            Blocks.DIRT,
            Blocks.GRASS_BLOCK,
            Blocks.COBBLESTONE,
            Blocks.GRANITE,
            Blocks.ANDESITE,
            Blocks.DIORITE,
            Blocks.CALCITE)
        .visible(glowBerriesPlant::get)
        .build()
    );

    // Bonemeal

    private final Setting<Boolean> bonemealSetting = sgGeneral.add(new BoolSetting.Builder()
        .name("bonemeal")
        .description("Bonemeals ungrown crops.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> cropsBonemeal = sgBonemeal.add(new BoolSetting.Builder()
        .name("crops")
        .description("Bonemeals wheat, carrots, potato & beetroot.")
        .defaultValue(true)
        .visible(bonemealSetting::get)
        .build()
    );

    private final Setting<Boolean> stemCropsBonemeal = sgBonemeal.add(new BoolSetting.Builder()
        .name("stem-crops")
        .description("Bonemeals melons/pumpkins.")
        .defaultValue(true)
        .visible(bonemealSetting::get)
        .build()
    );

    private final Setting<Boolean> cocoaBonemeal = sgBonemeal.add(new BoolSetting.Builder()
        .name("cocoa")
        .description("Bonemeals cocoa beans.")
        .defaultValue(true)
        .visible(bonemealSetting::get)
        .build()
    );

    private final Setting<Boolean> sweetBerriesBonemeal = sgBonemeal.add(new BoolSetting.Builder()
        .name("sweet-berries")
        .description("Bonemeals sweet berries.")
        .defaultValue(false)
        .visible(bonemealSetting::get)
        .build()
    );

    private final Setting<Boolean> mushroomsBonemeal = sgBonemeal.add(new BoolSetting.Builder()
        .name("mushrooms")
        .description("Bonemeals mushrooms.")
        .defaultValue(false)
        .visible(bonemealSetting::get)
        .build()
    );

    private final Setting<Boolean> saplingsBonemeal = sgBonemeal.add(new BoolSetting.Builder()
        .name("saplings")
        .description("Bonemeals saplings.")
        .defaultValue(false)
        .visible(bonemealSetting::get)
        .build()
    );

    private final Setting<Boolean> mossBonemeal = sgBonemeal.add(new BoolSetting.Builder()
        .name("moss")
        .description("Bonemeals moss.")
        .defaultValue(false)
        .visible(bonemealSetting::get)
        .build()
    );

    private final Setting<Boolean> glowBerriesBonemeal = sgBonemeal.add(new BoolSetting.Builder()
        .name("glow-berries")
        .description("Bonemeals glow berries.")
        .defaultValue(false)
        .visible(bonemealSetting::get)
        .build()
    );

    // Constructor

    public BetterAutoFarm() {
        super(DarkHack.CATEGORY, "better-auto-farm", "Automatically does farming activities for you.");
    }

    @Override
    public void onDeactivate() {
        mossMap.clear();
    }

    // Pre Tick Event

    @EventHandler
    private void onPreTick(TickEvent.Pre event) {
        mossMap.entrySet().removeIf(e -> e.setValue(e.getValue() - 1) == 0);

        double range = rangeSetting.get();
        int ceilRange = MathHelper.ceil(range);

        if (bonemealSetting.get() && mossBonemeal.get()) {
            int slot = InventoryUtils.getSlot(true, i -> mc.player.getInventory().getStack(i).getItem() == Items.BONE_MEAL);
            if (slot != -1) {
                BlockPos bestBlock = BlockPos.streamOutwards(BlockPos.ofFloored(mc.player.getEyePos()), ceilRange, ceilRange, ceilRange)
                    .filter(b -> mc.player.getEyePos().distanceTo(Vec3d.ofCenter(b)) <= range && !mossMap.containsKey(b))
                    .map(b -> Pair.of(b.toImmutable(), getMossSpots(b)))
                    .filter(p -> p.getRight() > 10)
                    .map(Pair::getLeft)
                    .min(Comparator.reverseOrder()).orElse(null);

                if (bestBlock != null) {
                    if (!mc.world.isAir(bestBlock.up())) mc.interactionManager.updateBlockBreakingProgress(bestBlock.up(), Direction.UP);

                    Hand hand = InventoryUtils.selectSlot(slot);
                    mc.interactionManager.interactBlock(mc.player, hand,
                        new BlockHitResult(Vec3d.ofCenter(bestBlock, 1), Direction.UP, bestBlock, false));
                    mossMap.put(bestBlock, 100);
                    return;
                }
            }
        }

        for (BlockPos pos : BlockPos.iterateOutwards(BlockPos.ofFloored(mc.player.getEyePos()), ceilRange, ceilRange, ceilRange)) {
            if (mc.player.getEyePos().distanceTo(Vec3d.ofCenter(pos)) > range) continue;

            BlockState state = mc.world.getBlockState(pos);
            Block block = state.getBlock();
            if (tillSetting.get() && canTill(block) && mc.world.isAir(pos.up())) {
                if (!wateredOnly.get()
                    || BlockPos.stream(pos.getX() - 4, pos.getY(), pos.getZ() - 4, pos.getX() + 4, pos.getY() + 1, pos.getZ() + 4).anyMatch(
                    b -> mc.world.getFluidState(b).isIn(FluidTags.WATER))) {
                    Hand hand = InventoryUtils.selectSlot(true, i -> mc.player.getInventory().getStack(i).getItem() instanceof HoeItem);

                    if (hand != null) {
                        mc.interactionManager.interactBlock(mc.player, hand,
                            new BlockHitResult(Vec3d.ofCenter(pos, 1), Direction.UP, pos, false));
                        return;
                    }
                }
            }

            if (harvestSetting.get()) {
                if ((cropsHarvest.get() && block instanceof CropBlock && ((CropBlock) block).isMature(state))
                    || (stemCropsHarvest.get() && block instanceof GourdBlock)
                    || (netherWartHarvest.get() && block instanceof NetherWartBlock && state.get(NetherWartBlock.AGE) >= 3)
                    || (cocoaHarvest.get() && block instanceof CocoaBlock && state.get(CocoaBlock.AGE) >= 2)
                    || (sugarCaneHarvest.get() && shouldHarvestTallCrop(pos, block, SugarCaneBlock.class))
                    || (cactusHarvest.get() && shouldHarvestTallCrop(pos, block, CactusBlock.class))
                    || (kelpHarvest.get() && shouldHarvestTallCrop(pos, block, KelpPlantBlock.class))) {
                    mc.interactionManager.updateBlockBreakingProgress(pos, Direction.UP);
                    return;
                }

                int slot = InventoryUtils.getSlot(true, i -> mc.player.getInventory().getStack(i).getItem() != Items.BONE_MEAL);

                if ((sweetBerriesHarvest.get() && block instanceof SweetBerryBushBlock && state.get(SweetBerryBushBlock.AGE) >= 3)
                    || (glowBerriesHarvest.get() && CaveVines.hasBerries(state))) {
                    Hand hand = InventoryUtils.selectSlot(slot);
                    mc.interactionManager.interactBlock(mc.player, hand,
                        new BlockHitResult(Vec3d.ofCenter(pos, 1), Direction.UP, pos, false));
                    return;
                }
            }

            if (plantSetting.get() && mc.world.getOtherEntities(null, new Box(pos.up()), EntityPredicates.VALID_LIVING_ENTITY).isEmpty()) {
                if (block instanceof FarmlandBlock && mc.world.isAir(pos.up())) {
                    int slot = InventoryUtils.getSlot(true, i -> {
                        Item item = mc.player.getInventory().getStack(i).getItem();

                        if (cropsPlant.get() && (item == Items.WHEAT_SEEDS || item == Items.CARROT || item == Items.POTATO || item == Items.BEETROOT_SEEDS)) return true;

                        return stemCropsPlant.get() && (item == Items.PUMPKIN_SEEDS || item == Items.MELON_SEEDS);
                    });

                    if (slot != -1) {
                        WorldUtils.placeBlock(pos.up(), slot, 0, false, false, true);
                        return;
                    }
                }

                if (block instanceof SoulSandBlock && mc.world.isAir(pos.up()) && netherWartPlant.get()) {
                    int slot = InventoryUtils.getSlot(true, i -> mc.player.getInventory().getStack(i).getItem() == Items.NETHER_WART);

                    if (slot != -1) {
                        WorldUtils.placeBlock(pos.up(), slot, 0, false, false, true);
                        return;
                    }
                }

                if (block.equals(Blocks.JUNGLE_LOG)
                    && (mc.world.isAir(pos.west()) || mc.world.isAir(pos.south()) || mc.world.isAir(pos.east()) || mc.world.isAir(pos.north()))
                    && cocoaPlant.get()) {
                    int slot = InventoryUtils.getSlot(true, i -> mc.player.getInventory().getStack(i).getItem() == Items.COCOA_BEANS);

                    if (slot != -1) {
                        if (mc.world.isAir(pos.west())) {
                            WorldUtils.placeBlock(pos.west(), slot, 0, false, false, true);
                        } else if (mc.world.isAir(pos.north())) {
                            WorldUtils.placeBlock(pos.north(), slot, 0, false, false, true);
                        } else if (mc.world.isAir(pos.east())) {
                            WorldUtils.placeBlock(pos.east(), slot, 0, false, false, true);
                        } else if (mc.world.isAir(pos.south())) {
                            WorldUtils.placeBlock(pos.south(), slot, 0, false, false, true);
                        }
                        return;
                    }
                }

                if ((block instanceof GrassBlock
                    || block instanceof RootedDirtBlock
                    || block instanceof FarmlandBlock
                    || block.equals(Blocks.DIRT)
                    || block.equals(Blocks.COARSE_DIRT)
                    || block.equals(Blocks.PODZOL)
                    || block.equals(Blocks.MOSS_BLOCK)
                    || block.equals(Blocks.MYCELIUM)
                    || block.equals(Blocks.MUD)) && mc.world.isAir(pos.up()) && sweetBerriesPlant.get()) {
                    int slot = InventoryUtils.getSlot(true, i -> mc.player.getInventory().getStack(i).getItem() == Items.SWEET_BERRIES);

                    if (slot != -1) {
                        WorldUtils.placeBlock(pos.up(), slot, 0, false, false, true);
                        return;
                    }
                }

                try {
                    if ((block instanceof GrassBlock
                        || block instanceof RootedDirtBlock
                        || block instanceof SandBlock
                        || block.equals(Blocks.DIRT)
                        || block.equals(Blocks.COARSE_DIRT)
                        || block.equals(Blocks.PODZOL)
                        || block.equals(Blocks.MOSS_BLOCK)
                        || block.equals(Blocks.MYCELIUM)
                        || block.equals(Blocks.MUD))
                        && mc.world.isAir(pos.up())
                        && (mc.world.getBlockState(pos.east()).getFluidState().isIn(FluidTags.WATER)
                        || mc.world.getBlockState(pos.west()).getFluidState().isIn(FluidTags.WATER)
                        || mc.world.getBlockState(pos.north()).getFluidState().isIn(FluidTags.WATER)
                        || mc.world.getBlockState(pos.south()).getFluidState().isIn(FluidTags.WATER))
                        && sugarCanePlant.get()) {
                        int slot = InventoryUtils.getSlot(true, i -> mc.player.getInventory().getStack(i).getItem() == Items.SUGAR_CANE);

                        if (slot != -1) {
                            WorldUtils.placeBlock(pos.up(), slot, 0, false, false, true);
                            return;
                        }
                    }
                } catch (IllegalArgumentException ignore) {}

                if (block instanceof SandBlock && mc.world.isAir(pos.up())
                    && mc.world.isAir(pos.up().north())
                    && mc.world.isAir(pos.up().east())
                    && mc.world.isAir(pos.up().west())
                    && mc.world.isAir(pos.up().south())
                    && cactusPlant.get()) {
                    int slot = InventoryUtils.getSlot(true, i -> mc.player.getInventory().getStack(i).getItem() == Items.CACTUS);

                    if (slot != -1) {
                        WorldUtils.placeBlock(pos.up(), slot, 0, false, false, true);
                        return;
                    }
                }

                if ((glowBerriesBlocks.get().contains(block))
                    && mc.world.isAir(pos.down())
                    && glowBerriesPlant.get()) {
                    int slot = InventoryUtils.getSlot(true, i -> mc.player.getInventory().getStack(i).getItem() == Items.GLOW_BERRIES);

                    if (slot != -1) {
                        WorldUtils.placeBlock(pos.down(), slot, 0, false, false, true);
                        return;
                    }
                }
            }

            if (bonemealSetting.get()) {
                int slot = InventoryUtils.getSlot(true, i -> mc.player.getInventory().getStack(i).getItem() == Items.BONE_MEAL);

                if (slot != -1) {
                    if ((cropsBonemeal.get() && block instanceof CropBlock && !((CropBlock) block).isMature(state))
                        || (stemCropsBonemeal.get() && block instanceof StemBlock && state.get(StemBlock.AGE) < StemBlock.MAX_AGE)
                        || (cocoaBonemeal.get() && block instanceof CocoaBlock && state.get(CocoaBlock.AGE) < 2)
                        || (sweetBerriesBonemeal.get() && block instanceof SweetBerryBushBlock && state.get(SweetBerryBushBlock.AGE) < 3)
                        || (mushroomsBonemeal.get() && block instanceof MushroomPlantBlock)
                        || (saplingsBonemeal.get() && (block instanceof SaplingBlock || block instanceof AzaleaBlock || block instanceof BambooSaplingBlock) && canPlaceSapling(pos))
                        || (glowBerriesBonemeal.get() && block instanceof CaveVines && !CaveVines.hasBerries(state))) {
                        Hand hand = InventoryUtils.selectSlot(slot);
                        mc.interactionManager.interactBlock(mc.player, hand,
                            new BlockHitResult(Vec3d.ofCenter(pos, 1), Direction.UP, pos, false));
                        return;
                    }
                }
            }
        }
    }

    private final Map<BlockPos, Integer> mossMap = new HashMap<>();

    private boolean shouldHarvestTallCrop(BlockPos pos, Block posBlock, Class<? extends Block> blockClass) {
        return posBlock.getClass().equals(blockClass)
            && mc.world.getBlockState(pos.down()).getBlock().getClass().equals(blockClass)
            && !mc.world.getBlockState(pos.down(2)).getBlock().getClass().equals(blockClass);
    }

    private int getMossSpots(BlockPos pos) {
        if (mc.world.getBlockState(pos).getBlock() != Blocks.MOSS_BLOCK
            || mc.world.getBlockState(pos.up()).getHardness(mc.world, pos) != 0f) {
            return 0;
        }

        return (int) BlockPos.streamOutwards(pos, 3, 4, 3)
            .filter(b -> isMossGrowableOn(mc.world.getBlockState(b).getBlock()) && mc.world.isAir(b.up()))
            .count();
    }

    private boolean isMossGrowableOn(Block block) {
        return block == Blocks.STONE || block == Blocks.GRANITE || block == Blocks.ANDESITE || block == Blocks.DIORITE
            || block == Blocks.DIRT || block == Blocks.COARSE_DIRT || block == Blocks.MYCELIUM || block == Blocks.GRASS_BLOCK
            || block == Blocks.PODZOL || block == Blocks.ROOTED_DIRT;
    }

    private boolean canPlaceSapling(BlockPos pos) {
        return BlockPos.stream(pos.getX() - 1, pos.getY() + 1, pos.getZ() - 1, pos.getX() + 1, pos.getY() + 5, pos.getZ() + 1)
            .allMatch(b -> TreeFeature.canReplace(mc.world, b));
    }

    private boolean canTill(Block block) {
        return block == Blocks.DIRT || block == Blocks.GRASS_BLOCK || block == Blocks.COARSE_DIRT
            || block == Blocks.ROOTED_DIRT || (tillPath.get() && block == Blocks.DIRT_PATH);
    }
}
