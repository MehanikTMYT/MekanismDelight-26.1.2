package com.mochi_753.mekanismdelight.common.compat.mekanism_extras;

import com.mochi_753.mekanismdelight.MekanismDelight;
import com.mochi_753.mekanismdelight.common.FoodValues;
import com.mochi_753.mekanismdelight.common.item.alloy.AlloyFoodTier;
import com.mochi_753.mekanismdelight.common.item.alloy.AlloyJellyItem;
import com.mochi_753.mekanismdelight.common.item.alloy.AlloyShakeItem;
import com.mochi_753.mekanismdelight.common.register.MekanismDelightCreativeTab;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;

@SuppressWarnings("unused")
public class MekanismExtrasDelightItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MekanismDelight.MOD_ID);

    public static final DeferredItem<Item> RADIANCE_SHAKE = ITEMS.registerItem("radiance_shake",
            properties -> new AlloyShakeItem(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE).stacksTo(16).food(FoodValues.ALLOY_SHAKE_FOOD_PROPERTY, FoodValues.consumable("ALLOY_SHAKE_FOOD_PROPERTY")), AlloyFoodTier.RADIANCE));
    public static final DeferredItem<Item> THERMONUCLEAR_SHAKE = ITEMS.registerItem("thermonuclear_shake",
            properties -> new AlloyShakeItem(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE).stacksTo(16).food(FoodValues.ALLOY_SHAKE_FOOD_PROPERTY, FoodValues.consumable("ALLOY_SHAKE_FOOD_PROPERTY")), AlloyFoodTier.THERMONUCLEAR));
    public static final DeferredItem<Item> SHINING_SHAKE = ITEMS.registerItem("shining_shake",
            properties -> new AlloyShakeItem(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE).stacksTo(16).food(FoodValues.ALLOY_SHAKE_FOOD_PROPERTY, FoodValues.consumable("ALLOY_SHAKE_FOOD_PROPERTY")), AlloyFoodTier.SHINING));
    public static final DeferredItem<Item> SPECTRUM_SHAKE = ITEMS.registerItem("spectrum_shake",
            properties -> new AlloyShakeItem(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE).stacksTo(16).food(FoodValues.ALLOY_SHAKE_FOOD_PROPERTY, FoodValues.consumable("ALLOY_SHAKE_FOOD_PROPERTY")), AlloyFoodTier.SPECTRUM));

    public static final DeferredItem<Item> RADIANCE_JELLY = ITEMS.registerItem("radiance_jelly",
            properties -> new AlloyJellyItem(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE).stacksTo(16).food(FoodValues.ALLOY_JELLY_FOOD_PROPERTY, FoodValues.consumable("ALLOY_JELLY_FOOD_PROPERTY")), AlloyFoodTier.RADIANCE));
    public static final DeferredItem<Item> THERMONUCLEAR_JELLY = ITEMS.registerItem("thermonuclear_jelly",
            properties -> new AlloyJellyItem(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE).stacksTo(16).food(FoodValues.ALLOY_JELLY_FOOD_PROPERTY, FoodValues.consumable("ALLOY_JELLY_FOOD_PROPERTY")), AlloyFoodTier.THERMONUCLEAR));
    public static final DeferredItem<Item> SHINING_JELLY = ITEMS.registerItem("shining_jelly",
            properties -> new AlloyJellyItem(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE).stacksTo(16).food(FoodValues.ALLOY_JELLY_FOOD_PROPERTY, FoodValues.consumable("ALLOY_JELLY_FOOD_PROPERTY")), AlloyFoodTier.SHINING));
    public static final DeferredItem<Item> SPECTRUM_JELLY = ITEMS.registerItem("spectrum_jelly",
            properties -> new AlloyJellyItem(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE).stacksTo(16).food(FoodValues.ALLOY_JELLY_FOOD_PROPERTY, FoodValues.consumable("ALLOY_JELLY_FOOD_PROPERTY")), AlloyFoodTier.SPECTRUM));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }

    public static void onBuildCreativeModeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTab().equals(MekanismDelightCreativeTab.TAB_MEKANISM_DELIGHT.get())) {
            ITEMS.getEntries().forEach(registryObject -> event.accept(registryObject.get()));
        }
    }
}
