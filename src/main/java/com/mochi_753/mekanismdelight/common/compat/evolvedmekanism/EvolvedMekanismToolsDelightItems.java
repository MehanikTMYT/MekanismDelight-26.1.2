package com.mochi_753.mekanismdelight.common.compat.evolvedmekanism;

import com.mochi_753.mekanismdelight.MekanismDelight;
import com.mochi_753.mekanismdelight.common.register.MekanismDelightCreativeTab;

import mekanism.tools.common.material.MaterialCreator;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;


import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;
import vectorwing.farmersdelight.common.item.KnifeItem;

@SuppressWarnings("unused")
public class EvolvedMekanismToolsDelightItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MekanismDelight.MOD_ID);

    public static final DeferredItem<Item> BETTER_GOLD_KNIFE = ITEMS.registerItem("better_gold_knife",
            properties -> mekanismKnifeItem(properties, ToolMaterial.DIAMOND, evolvedMaterial("betterGold")));
    public static final DeferredItem<Item> PLASLITHERITE_KNIFE = ITEMS.registerItem("plaslitherite_knife",
            properties -> mekanismKnifeItem(properties, ToolMaterial.NETHERITE, evolvedMaterial("plaslitherite")));
    public static final DeferredItem<Item> REFINED_REDSTONE_KNIFE = ITEMS.registerItem("refined_redstone_knife",
            properties -> mekanismKnifeItem(properties, ToolMaterial.NETHERITE, evolvedMaterial("refinedRedstone")));

    private static KnifeItem mekanismKnifeItem(Item.Properties properties, ToolMaterial tier, MaterialCreator material) {
        ToolMaterial actual = new ToolMaterial(tier.incorrectBlocksForDrops(), material.getDurability(), material.getSpeed(),
                material.getAttackDamageBonus(), material.getEnchantmentValue(), material.getRepairItems());
        return new KnifeItem(actual, actual.applyToolProperties(properties, vectorwing.farmersdelight.common.tag.ModTags.Blocks.MINEABLE_WITH_KNIFE, tier.attackDamageBonus() - 1.0F, -2.0F, 0.0F)
                .component(net.minecraft.core.component.DataComponents.WEAPON, new net.minecraft.world.item.component.Weapon(0)));
    }

    // Only resolved when Evolved Mekanism Tools is installed. No emtools classes on the base classpath.
    private static MaterialCreator evolvedMaterial(String field) {
        try {
            Class<?> config = Class.forName("fr.iglee42.emtools.config.EMToolsConfig");
            Object tools = config.getField("tools").get(null);
            return (MaterialCreator) tools.getClass().getField(field).get(tools);
        } catch (ReflectiveOperationException | ClassCastException e) {
            throw new IllegalStateException("Unsupported Evolved Mekanism Tools material API: " + field, e);
        }
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }

    public static void onBuildCreativeModeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTab().equals(MekanismDelightCreativeTab.TAB_MEKANISM_DELIGHT.get())) {
            ITEMS.getEntries().forEach(registryObject -> event.accept(registryObject.get()));
        }
    }
}
