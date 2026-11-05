package com.mochi_753.mekanismdelight.common.compat.mekanismtools;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;

public class MekanismToolsCompat {
    public MekanismToolsCompat(IEventBus eventBus) {
        if (ModList.get().getModFileById("mekanismtools") != null) {
            MekanismToolsDelightItems.register(eventBus);
            eventBus.addListener(MekanismToolsDelightItems::onBuildCreativeModeTabContents);
        }
    }
}
