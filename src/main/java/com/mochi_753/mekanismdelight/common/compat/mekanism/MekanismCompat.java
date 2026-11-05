package com.mochi_753.mekanismdelight.common.compat.mekanism;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;

public class MekanismCompat {
    public MekanismCompat(IEventBus eventBus) {
        if (ModList.get().getModFileById("mekanism") != null) {
            MekanismDelightBlocks.register(eventBus);
            MekanismDelightItems.register(eventBus);
            eventBus.addListener(MekanismDelightItems::onBuildCreativeModeTabContents);
        }
    }
}
