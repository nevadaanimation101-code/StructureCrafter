package com.nevada.structurecrafter;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(StructureCrafter.MOD_ID)
public final class StructureCrafter {
    public static final String MOD_ID = "structurecrafter";

    public StructureCrafter(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.addListener(StructureCommands::register);
    }
}
