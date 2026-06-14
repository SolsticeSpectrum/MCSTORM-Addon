package org.darkreaper.darkhack.modules;

import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.darkreaper.darkhack.DarkHack;

import java.util.Random;

public class AirStrike extends Module {

    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();

    // General

    private final Setting<Integer> radiusSetting = sgGeneral.add(new IntSetting.Builder()
        .name("radius")
        .description("Radius around the player to spawn fireballs in.")
        .defaultValue(30)
        .min(1)
        .max(100)
        .sliderMax(100)
        .build()
    );

    private final Setting<Integer> powerSetting = sgGeneral.add(new IntSetting.Builder()
        .name("power")
        .description("Power of the explosion.")
        .defaultValue(10)
        .min(1)
        .max(127)
        .sliderMax(127)
        .build()
    );

    private final Setting<Integer> heightSetting = sgGeneral.add(new IntSetting.Builder()
        .name("height")
        .description("Height at which the fireballs spawn.")
        .defaultValue(100)
        .sliderRange(-63, 320)
        .min(-63)
        .sliderMin(-63)
        .max(320)
        .sliderMax(320)
        .build()
    );

    private final Setting<Integer> speedSetting = sgGeneral.add(new IntSetting.Builder()
        .name("speed")
        .description("Speed of the fireballs.")
        .defaultValue(10)
        .min(1)
        .max(10)
        .sliderMax(10)
        .build()
    );

    private final Setting<Integer> delaySetting = sgGeneral.add(new IntSetting.Builder()
        .name("delay")
        .description("Delay in ticks between fireballs.")
        .defaultValue(2)
        .min(0)
        .max(20)
        .sliderMax(20)
        .build()
    );

    // Constructor

    public AirStrike() {
        super(DarkHack.CATEGORY, "air-strike", "Makes fireballs rain from sky.");
    }

    // Post Tick Event

    @EventHandler
    private void onPostTick(TickEvent.Post event) {
        origin = mc.player.getPos();
        ItemStack bomb = new ItemStack(Items.SALMON_SPAWN_EGG);
        ItemStack handStack = mc.player.getMainHandStack();
        BlockHitResult hit = new BlockHitResult(mc.player.getPos(), Direction.UP, BlockPos.ofFloored(mc.player.getPos()), false);

        ++i;

        if (mc.player.getAbilities().creativeMode) {
            if (this.i >= delaySetting.get()) {
                Vec3d cpos = this.pickRandomPos();
                NbtCompound tag = new NbtCompound();
                NbtList speedList = new NbtList();
                NbtList pos = new NbtList();

                speedList.add(NbtDouble.of(0.0));
                speedList.add(NbtDouble.of(-speedSetting.get()));
                speedList.add(NbtDouble.of(0.0));

                pos.add(NbtDouble.of(cpos.x));
                pos.add(NbtDouble.of(heightSetting.get()));
                pos.add(NbtDouble.of(cpos.z));

                tag.put("ExplosionPower", NbtDouble.of(powerSetting.get()));
                tag.put("power", speedList);
                tag.put("Pos", pos);
                tag.putString("id", "minecraft:fireball");

                bomb.setSubNbt("EntityTag", tag);

                mc.interactionManager.clickCreativeStack(bomb, 36 + this.mc.player.getInventory().selectedSlot);
                mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
                mc.interactionManager.clickCreativeStack(handStack, 36 + mc.player.getInventory().selectedSlot);

                i = 0;
            }
        } else {
            ChatUtils.error("You need to be in creative mode.");
            toggle();
        }
    }

    // Random Pos Function

    private Vec3d pickRandomPos() {
        double x = new Random().nextDouble(radiusSetting.get() * 2) - radiusSetting.get() + origin.getX();
        double y = heightSetting.get();
        double z = new Random().nextDouble(radiusSetting.get() * 2) - radiusSetting.get() + origin.getZ();
        return new Vec3d(x, y, z);
    }

    private int i = 0;

    private Vec3d origin = null;
}
