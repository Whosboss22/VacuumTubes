package me.whosboss22.vacuumtubes.network.payload;

import me.whosboss22.vacuumtubes.network.payload.item.PathProgrammerPayload;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class ModPayloads {
    public static void register(PayloadRegistrar registrar) {
        PathProgrammerPayload.register(registrar);
    }
}
