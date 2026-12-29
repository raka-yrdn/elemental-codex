package raka.lanoffline;

import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Turns off the Mojang account check for worlds hosted from this client (the LAN version of online-mode=false). */
@Mod("raka_lan_offline")
public class LanOfflineMod {
    private static final Logger LOG = LoggerFactory.getLogger("raka_lan_offline");

    public LanOfflineMod() {
        // Fires after IntegratedServer.initServer has set authentication to true, so this value wins.
        NeoForge.EVENT_BUS.addListener((ServerStartingEvent e) -> {
            if (e.getServer().isDedicatedServer()) return; // dedicated servers use server.properties
            e.getServer().setUsesAuthentication(false);
            LOG.info("LAN account check is OFF (usesAuthentication={})", e.getServer().usesAuthentication());
        });
    }
}
