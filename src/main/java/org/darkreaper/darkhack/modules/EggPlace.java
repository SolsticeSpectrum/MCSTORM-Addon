package org.darkreaper.darkhack.modules;

import meteordevelopment.meteorclient.events.meteor.MouseButtonEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.darkreaper.darkhack.DarkHack;

public class EggPlace extends Module {

    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();

    // General

    private final Setting<Boolean> fluidPlace = this.sgGeneral.add(new BoolSetting.Builder()
        .name("fluid-place")
        .description("Should place on fluids.")
        .defaultValue(true)
        .build()
    );

    // Constructor

    public EggPlace() {
        super(DarkHack.CATEGORY, "egg-place", "Place spawn eggs with infinite reach in creative.");
    }

    @Override
    public void onActivate() {
        if (!mc.player.getAbilities().creativeMode) {
            ChatUtils.error("You need to be in creative mode.");
            if (isActive()) toggle();
        }
    }

    // Mouse Button Event

    @EventHandler
    private void onMouseButton(MouseButtonEvent event) {
        HitResult hit = mc.getCameraEntity().raycast(300.0, 0.0f, fluidPlace.get());
        Vec3d hitPos = hit.getPos();

        if (mc.currentScreen == null && mc.player.getMainHandStack().getItem() instanceof SpawnEggItem && mc.options.useKey.isPressed()) {
            ItemStack egg = mc.player.getInventory().getMainHandStack();
            String nbt = mc.player.getInventory().getMainHandStack().getOrCreateNbt().toString();
            NbtCompound tag = egg.getOrCreateSubNbt("EntityTag");
            NbtList list = new NbtList();

            list.add(NbtDouble.of(hitPos.x));
            list.add(NbtDouble.of(hitPos.y));
            list.add(NbtDouble.of(hitPos.z));

            tag.put("Pos", list);

            mc.interactionManager.clickCreativeStack(egg, 36 + mc.player.getInventory().selectedSlot);
            BlockHitResult result = new BlockHitResult(mc.player.getPos(), Direction.UP, mc.player.getBlockPos(), false);
            mc.getNetworkHandler().sendPacket(new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, result, 0));

            try {
                ItemStack stack = new ItemStack(egg.getItem());
                stack.setNbt(StringNbtReader.parse(nbt));
                mc.interactionManager.clickCreativeStack(stack, 36 + mc.player.getInventory().selectedSlot);
            }
            catch (Exception ignore) {
                mc.interactionManager.clickCreativeStack(new ItemStack(egg.getItem()), 36 + mc.player.getInventory().selectedSlot);
            }
        }
    }
}
