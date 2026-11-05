package com.mochi_753.mekanismdelight.common.register;

import com.mochi_753.mekanismdelight.MekanismDelight;
import com.mochi_753.mekanismdelight.common.compat.mekanism.MekanismDelightItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class MekanismDelightCreativeTab {
    private static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MekanismDelight.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_MEKANISM_DELIGHT = CREATIVE_MODE_TABS.register(MekanismDelight.MOD_ID,
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.mekanismdelight"))
                    .icon(() -> new ItemStack(net.neoforged.fml.ModList.get().isLoaded("mekanism") ? MekanismDelightItems.POLONIUM_HAMBURGER.get() : net.minecraft.world.item.Items.GLASS_BOTTLE))
                    .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
