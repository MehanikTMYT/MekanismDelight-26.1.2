package com.mochi_753.mekanismdelight.common.compat.evolvedmekanism;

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
public class EvolvedMekanismDelightItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MekanismDelight.MOD_ID);

    public static final DeferredItem<Item> HYPERCHARGED_SHAKE = ITEMS.registerItem("hypercharged_shake",
            properties -> new AlloyShakeItem(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE).stacksTo(16).food(FoodValues.ALLOY_SHAKE_FOOD_PROPERTY, FoodValues.consumable("ALLOY_SHAKE_FOOD_PROPERTY")), AlloyFoodTier.HYPERCHARGED));
    public static final DeferredItem<Item> SUBATOMIC_SHAKE = ITEMS.registerItem("subatomic_shake",
            properties -> new AlloyShakeItem(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE).stacksTo(16).food(FoodValues.ALLOY_SHAKE_FOOD_PROPERTY, FoodValues.consumable("ALLOY_SHAKE_FOOD_PROPERTY")), AlloyFoodTier.SUBATOMIC));
    public static final DeferredItem<Item> SINGULAR_SHAKE = ITEMS.registerItem("singular_shake",
            properties -> new AlloyShakeItem(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE).stacksTo(16).food(FoodValues.ALLOY_SHAKE_FOOD_PROPERTY, FoodValues.consumable("ALLOY_SHAKE_FOOD_PROPERTY")), AlloyFoodTier.SINGULAR));
    public static final DeferredItem<Item> EXOVERSAL_SHAKE = ITEMS.registerItem("exoversal_shake",
            properties -> new AlloyShakeItem(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE).stacksTo(16).food(FoodValues.ALLOY_SHAKE_FOOD_PROPERTY, FoodValues.consumable("ALLOY_SHAKE_FOOD_PROPERTY")), AlloyFoodTier.EXOVERSAL));
    public static final DeferredItem<Item> CREATIVE_SHAKE = ITEMS.registerItem("creative_shake",
            properties -> new AlloyShakeItem(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE).stacksTo(16).food(FoodValues.ALLOY_SHAKE_FOOD_PROPERTY, FoodValues.consumable("ALLOY_SHAKE_FOOD_PROPERTY")), AlloyFoodTier.CREATIVE));
    public static final DeferredItem<Item> HYPERCHARGED_JELLY = ITEMS.registerItem("hypercharged_jelly",
            properties -> new AlloyJellyItem(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE).stacksTo(16).food(FoodValues.ALLOY_JELLY_FOOD_PROPERTY, FoodValues.consumable("ALLOY_JELLY_FOOD_PROPERTY")), AlloyFoodTier.HYPERCHARGED));
    public static final DeferredItem<Item> SUBATOMIC_JELLY = ITEMS.registerItem("subatomic_jelly",
            properties -> new AlloyJellyItem(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE).stacksTo(16).food(FoodValues.ALLOY_JELLY_FOOD_PROPERTY, FoodValues.consumable("ALLOY_JELLY_FOOD_PROPERTY")), AlloyFoodTier.SUBATOMIC));
    public static final DeferredItem<Item> SINGULAR_JELLY = ITEMS.registerItem("singular_jelly",
            properties -> new AlloyJellyItem(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE).stacksTo(16).food(FoodValues.ALLOY_JELLY_FOOD_PROPERTY, FoodValues.consumable("ALLOY_JELLY_FOOD_PROPERTY")), AlloyFoodTier.SINGULAR));
    public static final DeferredItem<Item> EXOVERSAL_JELLY = ITEMS.registerItem("exoversal_jelly",
            properties -> new AlloyJellyItem(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE).stacksTo(16).food(FoodValues.ALLOY_JELLY_FOOD_PROPERTY, FoodValues.consumable("ALLOY_JELLY_FOOD_PROPERTY")), AlloyFoodTier.EXOVERSAL));
    public static final DeferredItem<Item> CREATIVE_JELLY = ITEMS.registerItem("creative_jelly",
            properties -> new AlloyJellyItem(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE).stacksTo(16).food(FoodValues.ALLOY_JELLY_FOOD_PROPERTY, FoodValues.consumable("ALLOY_JELLY_FOOD_PROPERTY")), AlloyFoodTier.CREATIVE));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }

    public static void onBuildCreativeModeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTab().equals(MekanismDelightCreativeTab.TAB_MEKANISM_DELIGHT.get())) {
            ITEMS.getEntries().forEach(registryObject -> event.accept(registryObject.get()));
        }
    }
}
