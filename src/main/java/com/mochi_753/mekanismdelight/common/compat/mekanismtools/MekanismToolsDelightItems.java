package com.mochi_753.mekanismdelight.common.compat.mekanismtools;

import com.mochi_753.mekanismdelight.MekanismDelight;
import com.mochi_753.mekanismdelight.common.register.MekanismDelightCreativeTab;
import mekanism.tools.common.config.MekanismToolsConfig;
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
public class MekanismToolsDelightItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MekanismDelight.MOD_ID);

    public static final DeferredItem<Item> BRONZE_KNIFE = ITEMS.registerItem("bronze_knife",
            properties -> mekanismKnifeItem(properties, ToolMaterial.IRON, MekanismToolsConfig.materials.bronze));
    public static final DeferredItem<Item> LAPIS_LAZULI_KNIFE = ITEMS.registerItem("lapis_lazuli_knife",
            properties -> mekanismKnifeItem(properties, ToolMaterial.STONE, MekanismToolsConfig.materials.lapisLazuli));
    public static final DeferredItem<Item> OSMIUM_KNIFE = ITEMS.registerItem("osmium_knife",
            properties -> mekanismKnifeItem(properties, ToolMaterial.IRON, MekanismToolsConfig.materials.osmium));
    public static final DeferredItem<Item> REFINED_GLOWSTONE_KNIFE = ITEMS.registerItem("refined_glowstone_knife",
            properties -> mekanismKnifeItem(properties, ToolMaterial.DIAMOND, MekanismToolsConfig.materials.refinedGlowstone));
    public static final DeferredItem<Item> REFINED_OBSIDIAN_KNIFE = ITEMS.registerItem("refined_obsidian_knife",
            properties -> mekanismKnifeItem(properties, ToolMaterial.NETHERITE, MekanismToolsConfig.materials.refinedObsidian));
    public static final DeferredItem<Item> STEEL_KNIFE = ITEMS.registerItem("steel_knife",
            properties -> mekanismKnifeItem(properties, ToolMaterial.DIAMOND, MekanismToolsConfig.materials.steel));

    private static KnifeItem mekanismKnifeItem(Item.Properties properties, ToolMaterial tier, MaterialCreator material) {
        ToolMaterial actual = new ToolMaterial(tier.incorrectBlocksForDrops(), material.getDurability(), material.getSpeed(),
                material.getAttackDamageBonus(), material.getEnchantmentValue(), material.getRepairItems());
        return new KnifeItem(actual, actual.applyToolProperties(properties, vectorwing.farmersdelight.common.tag.ModTags.Blocks.MINEABLE_WITH_KNIFE, tier.attackDamageBonus() - 1.0F, -2.0F, 0.0F)
                .component(net.minecraft.core.component.DataComponents.WEAPON, new net.minecraft.world.item.component.Weapon(0)));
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
