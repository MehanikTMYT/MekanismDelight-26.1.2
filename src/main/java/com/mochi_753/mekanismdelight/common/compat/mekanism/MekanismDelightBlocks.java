package com.mochi_753.mekanismdelight.common.compat.mekanism;

import com.mochi_753.mekanismdelight.MekanismDelight;
import com.mochi_753.mekanismdelight.common.block.AlloyJellyMedleyBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredBlock;

public class MekanismDelightBlocks {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MekanismDelight.MOD_ID);

    public static final DeferredBlock<Block> ALLOY_JELLY_MEDLEY = BLOCKS.registerBlock("alloy_jelly_medley",
            properties -> new AlloyJellyMedleyBlock(properties.strength(2.0F).noOcclusion()));

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
