package com.mochi_753.mekanismdelight.common.compat.mekanismgenerators;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;

public class MekanismGeneratorsCompat {
    public MekanismGeneratorsCompat(IEventBus eventBus) {
        if (ModList.get().getModFileById("mekanismgenerators") != null) {
            MekanismGeneratorsDelightItems.register(eventBus);
            eventBus.addListener(MekanismGeneratorsDelightItems::onBuildCreativeModeTabContents);
        }
    }
}
