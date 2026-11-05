package com.mochi_753.mekanismdelight.common.compat.mekanismgenerators;

import com.mochi_753.mekanismdelight.MekanismDelight;
import com.mochi_753.mekanismdelight.common.FoodValues;
import com.mochi_753.mekanismdelight.common.item.RadioactiveDrinkItem;
import com.mochi_753.mekanismdelight.common.register.MekanismDelightCreativeTab;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;
import vectorwing.farmersdelight.common.item.DrinkableItem;

@SuppressWarnings("unused")
public class MekanismGeneratorsDelightItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MekanismDelight.MOD_ID);

    public static final DeferredItem<Item> FISSION_FUEL_DRINK = ITEMS.registerItem("fissile_fuel_drink",
            properties -> new RadioactiveDrinkItem(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE).stacksTo(16).component(net.minecraft.core.component.DataComponents.CONSUMABLE, FoodValues.consumable("FISSILE_DRINK")), 20));
    public static final DeferredItem<Item> DT_DRINK = ITEMS.registerItem("dt_drink",
            properties -> new DrinkableItem(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE).stacksTo(16).food(FoodValues.DT_DRINK_FOOD_PROPERTY, FoodValues.consumable("DT_DRINK_FOOD_PROPERTY")), true));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }

    public static void onBuildCreativeModeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTab().equals(MekanismDelightCreativeTab.TAB_MEKANISM_DELIGHT.get())) {
            ITEMS.getEntries().forEach(registryObject -> event.accept(registryObject.get()));
        }
    }
}
