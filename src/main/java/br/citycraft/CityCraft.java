package br.citycraft;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.util.function.Function;

public class CityCraft implements ModInitializer {
    @Override
    public void onInitialize() {
        Item ruas = item("construtor_de_ruas", RoadItem::new);
        Item cidade = item("gerador_de_cidade", CityItem::new);
        Registry.register(Registries.ITEM_GROUP, Identifier.of("citycraft", "aba"), FabricItemGroup.builder()
                .displayName(Text.translatable("itemGroup.citycraft"))
                .icon(() -> new ItemStack(cidade))
                .entries((ctx, entries) -> { entries.add(ruas); entries.add(cidade); })
                .build());
        ServerTickEvents.END_SERVER_TICK.register(server -> BuildJob.tickAll());
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> BuildJob.clear());
    }

    private static Item item(String name, Function<Item.Settings, Item> factory) {
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, Identifier.of("citycraft", name));
        return Registry.register(Registries.ITEM, key, factory.apply(new Item.Settings().maxCount(1).registryKey(key)));
    }
}
