package com.mochi_753.mekanismdelight.common.compat.evolvedmekanism;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;

public class EvolvedMekanismCompat {
    public EvolvedMekanismCompat(IEventBus eventBus) {
        if (ModList.get().getModFileById("evolvedmekanism") != null) {
            EvolvedMekanismDelightItems.register(eventBus);
            eventBus.addListener(EvolvedMekanismDelightItems::onBuildCreativeModeTabContents);
            if (ModList.get().getModFileById("mekanismtools") != null && ModList.get().isLoaded("emtools")) {
                EvolvedMekanismToolsDelightItems.register(eventBus);
                eventBus.addListener(EvolvedMekanismToolsDelightItems::onBuildCreativeModeTabContents);
            }
        }
    }
}
