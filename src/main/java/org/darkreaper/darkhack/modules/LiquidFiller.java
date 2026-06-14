package org.darkreaper.darkhack.modules;

import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.LavaFluid;
import net.minecraft.fluid.WaterFluid;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import org.darkreaper.darkhack.DarkHack;
import org.darkreaper.darkhack.utils.InventoryUtils;
import org.darkreaper.darkhack.utils.WorldUtils;

import java.util.List;

public class LiquidFiller extends Module {

    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgRender = settings.createGroup("Render");
    private final SettingGroup sgWater = settings.createGroup("Water");
    private final SettingGroup sgLava = settings.createGroup("Lava");

    // General

    private final Setting<Mode> liquidSetting = sgGeneral.add(new EnumSetting.Builder<Mode>()
        .name("liquid")
        .description("What liquids to fill.")
        .defaultValue(Mode.Water)
        .build()
    );

    private final Setting<Double> rangeSetting = sgGeneral.add(new DoubleSetting.Builder()
        .name("range")
        .description("How far to fill liquids.")
        .defaultValue(4.5)
        .min(1)
        .max(6)
        .sliderMax(6)
        .build()
    );

    private final Setting<Integer> bptSetting = sgGeneral.add(new IntSetting.Builder()
        .name("bpt")
        .description("How many blocks to place per tick.")
        .defaultValue(1)
        .min(1)
        .max(6)
        .sliderMax(6)
        .build()
    );

    private final Setting<Boolean> airPlaceSetting = sgGeneral.add(new BoolSetting.Builder()
        .name("air-place")
        .description("Places blocks in the air.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> legitPlaceSetting = sgGeneral.add(new BoolSetting.Builder()
        .name("legit-place")
        .description("Only places on sides of blocks you can see.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> filterSetting = sgGeneral.add(new BoolSetting.Builder()
        .name("filter")
        .description("Filters certain blocks from being placed.")
        .defaultValue(false)
        .build()
    );

    private final Setting<List<Item>> filterBlocksSetting = sgGeneral.add(new ItemListSetting.Builder()
        .name("filter-blocks")
        .description("Edit the filtered blocks.")
        .visible(filterSetting::get)
        .build()
    );

    private final Setting<FilterMode> filterModeSetting = sgGeneral.add(new EnumSetting.Builder<FilterMode>()
        .name("filter-mode")
        .description("How to handle the list.")
        .defaultValue(FilterMode.Blacklist)
        .visible(filterSetting::get)
        .build()
    );

    private final Setting<Boolean> rotateSetting = sgGeneral.add(new BoolSetting.Builder()
        .name("rotate")
        .description("Rotates when placing blocks.")
        .defaultValue(false)
        .build()
    );

    // Render

    private final Setting<Boolean> highlightSetting = sgRender.add(new BoolSetting.Builder()
        .name("highlight")
        .description("Highlights liquids to fill.")
        .defaultValue(true)
        .build()
    );

    // Water

    private final Setting<ShapeMode> waterShapeMode = sgWater.add(new EnumSetting.Builder<ShapeMode>()
        .name("shape-mode")
        .description("How the shapes are rendered.")
        .defaultValue(ShapeMode.Both)
        .visible(() -> highlightSetting.get() && (liquidSetting.get() == Mode.Water || liquidSetting.get() == Mode.Both))
        .build()
    );

    private final Setting<SettingColor> waterSideColor = sgWater.add(new ColorSetting.Builder()
        .name("side-color")
        .description("The side color.")
        .defaultValue(new SettingColor(0, 132, 255, 10))
        .visible(() -> highlightSetting.get() && (liquidSetting.get() == Mode.Water || liquidSetting.get() == Mode.Both))
        .build()
    );

    private final Setting<SettingColor> waterLineColor = sgWater.add(new ColorSetting.Builder()
        .name("line-color")
        .description("The line color.")
        .defaultValue(new SettingColor(0, 90, 255, 255))
        .visible(() -> highlightSetting.get() && (liquidSetting.get() == Mode.Water || liquidSetting.get() == Mode.Both))
        .build()
    );

    // Lava

    private final Setting<ShapeMode> lavaShapeMode = sgLava.add(new EnumSetting.Builder<ShapeMode>()
        .name("shape-mode")
        .description("How the shapes are rendered.")
        .defaultValue(ShapeMode.Both)
        .visible(() -> highlightSetting.get() && (liquidSetting.get() == Mode.Lava || liquidSetting.get() == Mode.Both))
        .build()
    );

    private final Setting<SettingColor> lavaSideColor = sgLava.add(new ColorSetting.Builder()
        .name("side-color")
        .description("The side color.")
        .defaultValue(new SettingColor(255, 150, 0, 10))
        .visible(() -> highlightSetting.get() && (liquidSetting.get() == Mode.Lava || liquidSetting.get() == Mode.Both))
        .build()
    );

    private final Setting<SettingColor> lavaLineColor = sgLava.add(new ColorSetting.Builder()
        .name("line-color")
        .description("The line color.")
        .defaultValue(new SettingColor(255, 150, 0, 255))
        .visible(() -> highlightSetting.get() && (liquidSetting.get() == Mode.Lava || liquidSetting.get() == Mode.Both))
        .build()
    );

    // Constructor

    public LiquidFiller() {
        super(DarkHack.CATEGORY, "liquid-filler", "Fills in liquids by placing blocks in them.");
    }

    // Pre Tick Event

    @EventHandler
    private void onPreTick(TickEvent.Pre event) {
        int cap = 0;
        int ceilRange = (int) Math.ceil(rangeSetting.get());
        for (BlockPos pos: BlockPos.iterateOutwards(mc.player.getBlockPos().up(), ceilRange, ceilRange, ceilRange)) {
            FluidState fluid = mc.world.getFluidState(pos);

            int slot = InventoryUtils.getSlot(true, i -> shouldUseItem(mc.player.getInventory().getStack(i).getItem()));
            if ((fluid.getFluid() instanceof WaterFluid.Still && liquidSetting.get() != Mode.Lava)
                || (fluid.getFluid() instanceof LavaFluid.Still && liquidSetting.get() != Mode.Water)) {
                if (WorldUtils.placeBlock(
                    pos, slot,
                    rotateSetting.get() ? 1 : 0,
                    legitPlaceSetting.get(),
                    airPlaceSetting.get(),
                    true)) {
                    cap++;

                    if (cap >= bptSetting.get()) {
                        return;
                    }
                }
            }
        }
    }

    // Render 3D Event

    @EventHandler
    private void onWorldRender(Render3DEvent event) {
        if (highlightSetting.get()) {
            int ceilRange = (int) Math.ceil(rangeSetting.get());
            for (BlockPos pos: BlockPos.iterateOutwards(mc.player.getBlockPos().up(), ceilRange, ceilRange, ceilRange)) {
                FluidState fluid = mc.world.getFluidState(pos);
                VoxelShape shape = fluid.getShape(mc.world, pos);

                if (shape.isEmpty()) shape = VoxelShapes.cuboid(0, 0, 0, 1, 1, 1);
                Box box = shape.getBoundingBox();

                if (fluid.getFluid() instanceof WaterFluid.Still && liquidSetting.get() != Mode.Lava) {
                    event.renderer.box(pos.getX() + box.minX, pos.getY() + box.minY, pos.getZ() + box.minZ, pos.getX() + box.maxX, pos.getY() + box.maxY, pos.getZ() + box.maxZ, waterSideColor.get(), waterLineColor.get(), waterShapeMode.get(), 0);
                } else if (fluid.getFluid() instanceof LavaFluid.Still && liquidSetting.get() != Mode.Water) {
                    event.renderer.box(pos.getX() + box.minX, pos.getY() + box.minY, pos.getZ() + box.minZ, pos.getX() + box.maxX, pos.getY() + box.maxY, pos.getZ() + box.maxZ, lavaSideColor.get(), lavaLineColor.get(), lavaShapeMode.get(), 0);
                }
            }
        }
    }

    // Item Use Check

    private boolean shouldUseItem(Item item) {
        if (!(item instanceof BlockItem)) {
            return false;
        }

        if (filterSetting.get()) {
            boolean contains = filterBlocksSetting.get().contains(item);

            return (filterModeSetting.get() == FilterMode.Blacklist && !contains)
                || (filterModeSetting.get() == FilterMode.Whitelist && contains);
        }

        return true;
    }

    public enum Mode {
        Water,
        Lava,
        Both
    }

    public enum FilterMode {
        Blacklist,
        Whitelist
    }
}
