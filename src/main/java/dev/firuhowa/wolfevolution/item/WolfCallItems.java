
package dev.firuhowa.wolfevolution.item;

import dev.firuhowa.wolfevolution.WolfEvolution;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public final class WolfCallItems {

    public static final ResourceKey<Item> WOLF_CALL_KEY =
            ResourceKey.create(
                    Registries.ITEM,
                    WolfEvolution.id("wolf_call")
            );

    public static final Item WOLF_CALL =
            Registry.register(
                    BuiltInRegistries.ITEM,
                    WOLF_CALL_KEY,
                    new WolfCallItem(
                            new Item.Properties()
                                    .durability(50)
                                    .setId(WOLF_CALL_KEY)
                    )
            );

    private WolfCallItems() {
    }

    public static void initialize() {
        WolfEvolution.LOGGER.info(
                "Wolf Call item registered!"
        );
    }
}
