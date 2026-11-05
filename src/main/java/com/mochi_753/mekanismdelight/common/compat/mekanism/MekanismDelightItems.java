package com.mochi_753.mekanismdelight.common.compat.mekanism;

import com.mochi_753.mekanismdelight.MekanismDelight;
import com.mochi_753.mekanismdelight.common.FoodValues;
import com.mochi_753.mekanismdelight.common.item.AntimatterStewItem;
import com.mochi_753.mekanismdelight.common.item.RadioactiveFoodItem;
import com.mochi_753.mekanismdelight.common.item.RobitStewItem;
import com.mochi_753.mekanismdelight.common.item.SPSPieItem;
import com.mochi_753.mekanismdelight.common.item.alloy.AlloyFoodTier;
import com.mochi_753.mekanismdelight.common.item.alloy.AlloyJellyItem;
import com.mochi_753.mekanismdelight.common.item.alloy.AlloyShakeItem;
import com.mochi_753.mekanismdelight.common.register.MekanismDelightCreativeTab;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;
import vectorwing.farmersdelight.common.item.ConsumableItem;

@SuppressWarnings("unused")
public class MekanismDelightItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MekanismDelight.MOD_ID);

    public static final DeferredItem<Item> ALLOY_JELLY_MEDLEY = ITEMS.registerItem("alloy_jelly_medley",
            properties -> new BlockItem(MekanismDelightBlocks.ALLOY_JELLY_MEDLEY.get(), properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE)));

    public static final DeferredItem<Item> FORMERLY_ROBIT = ITEMS.registerItem("formerly_robit",
            properties -> new Item(properties));

    // Foods
    public static final DeferredItem<Item> ROBIT_STEW = ITEMS.registerItem("robit_stew",
            properties -> new RobitStewItem(properties.craftRemainder(Items.BOWL).usingConvertsTo(Items.BOWL).stacksTo(16).food(FoodValues.ROBIT_STEW_FOOD_PROPERTY, FoodValues.consumable("ROBIT_STEW_FOOD_PROPERTY"))));
    public static final DeferredItem<Item> INFUSED_SHAKE = ITEMS.registerItem("infused_shake",
            properties -> new AlloyShakeItem(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE).stacksTo(16).food(FoodValues.ALLOY_SHAKE_FOOD_PROPERTY, FoodValues.consumable("ALLOY_SHAKE_FOOD_PROPERTY")), AlloyFoodTier.INFUSED));
    public static final DeferredItem<Item> REINFORCED_SHAKE = ITEMS.registerItem("reinforced_shake",
            properties -> new AlloyShakeItem(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE).stacksTo(16).food(FoodValues.ALLOY_SHAKE_FOOD_PROPERTY, FoodValues.consumable("ALLOY_SHAKE_FOOD_PROPERTY")), AlloyFoodTier.REINFORCED));
    public static final DeferredItem<Item> ATOMIC_SHAKE = ITEMS.registerItem("atomic_shake",
            properties -> new AlloyShakeItem(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE).stacksTo(16).food(FoodValues.ALLOY_SHAKE_FOOD_PROPERTY, FoodValues.consumable("ALLOY_SHAKE_FOOD_PROPERTY")), AlloyFoodTier.ATOMIC));
    public static final DeferredItem<Item> INFUSED_JELLY = ITEMS.registerItem("infused_jelly",
            properties -> new AlloyJellyItem(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE).stacksTo(16).food(FoodValues.ALLOY_JELLY_FOOD_PROPERTY, FoodValues.consumable("ALLOY_JELLY_FOOD_PROPERTY")), AlloyFoodTier.INFUSED));
    public static final DeferredItem<Item> REINFORCED_JELLY = ITEMS.registerItem("reinforced_jelly",
            properties -> new AlloyJellyItem(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE).stacksTo(16).food(FoodValues.ALLOY_JELLY_FOOD_PROPERTY, FoodValues.consumable("ALLOY_JELLY_FOOD_PROPERTY")), AlloyFoodTier.REINFORCED));
    public static final DeferredItem<Item> ATOMIC_JELLY = ITEMS.registerItem("atomic_jelly",
            properties -> new AlloyJellyItem(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE).stacksTo(16).food(FoodValues.ALLOY_JELLY_FOOD_PROPERTY, FoodValues.consumable("ALLOY_JELLY_FOOD_PROPERTY")), AlloyFoodTier.ATOMIC));
    public static final DeferredItem<Item> POLONIUM_ICE_CREAM = ITEMS.registerItem("polonium_ice_cream",
            properties -> new RadioactiveFoodItem(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE).stacksTo(16).food(FoodValues.POLONIUM_ICE_CREAM_FOOD_PROPERTY, FoodValues.consumable("POLONIUM_ICE_CREAM_FOOD_PROPERTY")), 50.0));
    public static final DeferredItem<Item> PLUTONIUM_HAMBURGER = ITEMS.registerItem("plutonium_hamburger",
            properties -> new RadioactiveFoodItem(properties.food(FoodValues.RADIATION_HAMBURGER_FOOD_PROPERTY, FoodValues.consumable("RADIATION_HAMBURGER_FOOD_PROPERTY")), 50.0));
    public static final DeferredItem<Item> POLONIUM_HAMBURGER = ITEMS.registerItem("polonium_hamburger",
            properties -> new RadioactiveFoodItem(properties.food(FoodValues.RADIATION_HAMBURGER_FOOD_PROPERTY, FoodValues.consumable("RADIATION_HAMBURGER_FOOD_PROPERTY")), 50.0));
    public static final DeferredItem<Item> SAWDUST_HAMBURGER = ITEMS.registerItem("sawdust_hamburger",
            properties -> new ConsumableItem(properties.food(FoodValues.SAWDUST_HAMBURGER_FOOD_PROPERTY, FoodValues.consumable("SAWDUST_HAMBURGER_FOOD_PROPERTY"))));
    public static final DeferredItem<Item> SALTED_RICE_BALL = ITEMS.registerItem("salted_rice_ball",
            properties -> new ConsumableItem(properties.food(FoodValues.SALTED_RICE_BALL_FOOD_PROPERTY, FoodValues.consumable("SALTED_RICE_BALL_FOOD_PROPERTY")), true));
    public static final DeferredItem<Item> SPS_PIE = ITEMS.registerItem("sps_pie",
            properties -> new SPSPieItem(properties.food(FoodValues.SPS_PIE_FOOD_PROPERTY, FoodValues.consumable("SPS_PIE_FOOD_PROPERTY"))));
    public static final DeferredItem<Item> ANTIMATTER_STEW = ITEMS.registerItem("antimatter_stew",
            properties -> new AntimatterStewItem(properties.craftRemainder(Items.BOWL).usingConvertsTo(Items.BOWL).stacksTo(16).food(FoodValues.ANTIMATTER_STEW_FOOD_PROPERTY, FoodValues.consumable("ANTIMATTER_STEW_FOOD_PROPERTY"))));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }

    public static void onBuildCreativeModeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTab().equals(MekanismDelightCreativeTab.TAB_MEKANISM_DELIGHT.get())) {
            ITEMS.getEntries().forEach(registryObject -> event.accept(registryObject.get()));
        }
    }
}
