package org.darkreaper.darkhack.modules;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringSetting;
import meteordevelopment.meteorclient.systems.modules.Module;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.nbt.StringNbtReader;
import org.darkreaper.darkhack.DarkHack;

public class VillagerSpawner extends Module {

    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();
    private final SettingGroup sgItem = this.settings.createGroup("Item");

    // General

    private final Setting<Integer> spawnCount = sgGeneral.add(new IntSetting.Builder()
        .name("spawn-count")
        .description("Maximum number of villager to spawn at once.")
        .defaultValue(4)
        .min(1)
        .max(16)
        .sliderMax(16)
        .build()
    );

    private final Setting<Integer> spawnRange = sgGeneral.add(new IntSetting.Builder()
        .name("spawn-range")
        .description("Range withing the villager can spawn.")
        .defaultValue(4)
        .min(1)
        .max(16)
        .sliderMax(16)
        .build()
    );

    private final Setting<Integer> delaySetting = sgGeneral.add(new IntSetting.Builder()
        .name("delay")
        .description("Delay between spawn in ticks.")
        .defaultValue(210)
        .min(1)
        .max(2000)
        .sliderMax(2000)
        .build()
    );

    private final Setting<Integer> minSpawnDelay = sgGeneral.add(new IntSetting.Builder()
        .name("min-spawn-delay")
        .description("Minimum delay between spawn in ticks picked randomly.")
        .defaultValue(200)
        .min(1)
        .max(2000)
        .sliderMax(2000)
        .build()
    );

    private final Setting<Integer> maxSpawnDelay = sgGeneral.add(new IntSetting.Builder()
        .name("max-spawn-delay")
        .description("Maximum delay between spawn in ticks picked randomly.")
        .defaultValue(800)
        .min(1)
        .max(2000)
        .sliderMax(2000)
        .build()
    );

    private final Setting<Integer> maxNearbyEntities = sgGeneral.add(new IntSetting.Builder()
        .name("max-nearby-entities")
        .description("Maximum entities around spawner to allow spawn.")
        .defaultValue(6)
        .min(1)
        .max(16)
        .sliderMax(16)
        .build()
    );

    private final Setting<Integer> requiredPlayerRange = sgGeneral.add(new IntSetting.Builder()
        .name("required-player-range")
        .description("The range within the player needs to be to spawn.")
        .defaultValue(16)
        .min(1)
        .max(32)
        .sliderMax(32)
        .build()
    );

    // Item

    private final Setting<String> itemSetting = sgItem.add(new StringSetting.Builder()
        .name("item")
        .description("The item sold by villager.")
        .defaultValue("tripwire_hook")
        .build()
    );

    private final Setting<String> nbtData = sgItem.add(new StringSetting.Builder()
        .name("nbt-data")
        .description("NBT data of the item.")
        .defaultValue(defaultItemNBT())
        .build()
    );

    // Constructor

    public VillagerSpawner() {
        super(DarkHack.CATEGORY, "villager-spawner", "Creates a spawner with special villagers.");
    }

    @Override
    public void onActivate() {
        ItemStack spawner = new ItemStack(Items.SPAWNER);

        NbtCompound nbtDataCompound = null;
        try {
            nbtDataCompound = StringNbtReader.parse(nbtData.get());
        } catch (CommandSyntaxException ignore) {}

        NbtCompound blockEntityTag = new NbtCompound();
        blockEntityTag.put("SpawnData", nbtDataCompound);
        blockEntityTag.putInt("SpawnCount", spawnCount.get());
        blockEntityTag.putInt("SpawnRange", spawnRange.get());
        blockEntityTag.putInt("Delay", delaySetting.get());
        blockEntityTag.putInt("MinSpawnDelay", minSpawnDelay.get());
        blockEntityTag.putInt("MaxSpawnDelay", maxSpawnDelay.get());
        blockEntityTag.putInt("MaxNearbyEntities", maxNearbyEntities.get());
        blockEntityTag.putInt("RequiredPlayerRange", requiredPlayerRange.get());

        NbtCompound villagerData = new NbtCompound();
        villagerData.putInt("level", 99);
        villagerData.putString("profession", "minecraft:farmer");
        villagerData.putString("type", "minecraft:desert");

        NbtCompound buyItem = new NbtCompound();
        NbtCompound sellItem = new NbtCompound();
        NbtCompound recipe = new NbtCompound();

        buyItem.putString("id", "minecraft:dirt");
        buyItem.putByte("Count", (byte) 1);
        recipe.put("buy", buyItem);

        sellItem.putString("id", "minecraft:" + itemSetting.get());
        sellItem.putByte("Count", (byte) 64);
        sellItem.put("tag", nbtDataCompound);
        recipe.put("sell", sellItem);

        recipe.putInt("maxUses", 9999);

        NbtList recipes = new NbtList();
        recipes.add(recipe);

        NbtCompound villagerOffers = new NbtCompound();
        villagerOffers.put("Recipes", recipes);

        NbtCompound villagerEntity = new NbtCompound();
        villagerEntity.putString("id", "minecraft:villager");
        villagerEntity.putByte("PersistenceRequired", (byte) 1);
        villagerEntity.putByte("Willing", (byte) 1);
        villagerEntity.put("VillagerData", villagerData);
        villagerEntity.put("Offers", villagerOffers);

        NbtCompound entity = new NbtCompound();
        entity.put("entity" ,villagerEntity);

        blockEntityTag.put("SpawnData", entity);

        NbtCompound nbt = new NbtCompound();
        nbt.put("BlockEntityTag", blockEntityTag);

        spawner.setNbt(nbt);

        mc.interactionManager.clickCreativeStack(spawner, 36 + mc.player.getInventory().selectedSlot);

        if (isActive()) toggle();
    }

    // Default Item NBT

    private String defaultItemNBT() {
        NbtCompound display = new NbtCompound();
        display.putString("Name", "{\"text\":\"Special VIP Key\",\"color\":\"green\",\"bold\":true,\"italic\":false}");

        NbtList lore = new NbtList();
        lore.add(NbtString.of("{\"text\":\" \"}"));
        lore.add(NbtString.of("{\"text\":\"Special item on those\",\"color\":\"gray\",\"italic\":true}"));
        lore.add(NbtString.of("{\"text\":\"nasty p2w servers that you\",\"color\":\"gray\",\"italic\":true}"));
        lore.add(NbtString.of("{\"text\":\"usually buy for money!\",\"color\":\"gray\",\"italic\":true}"));
        lore.add(NbtString.of("{\"text\":\" \"}"));
        lore.add(NbtString.of("{\"text\":\"FUCK P2W\",\"color\":\"red\",\"bold\":true,\"italic\":false,\"underlined\":true}"));

        display.put("Lore", lore);

        NbtList enchantments = new NbtList();
        enchantments.add(new NbtCompound());

        NbtCompound itemNBT = new NbtCompound();
        itemNBT.put("display", display);
        itemNBT.put("Enchantments", enchantments);

        return itemNBT.toString();
    }
}
