package pl.nightland.sunlighthomefix;

import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.sunlight.module.homes.event.PlayerHomeTeleportEvent;
import su.nightexpress.sunlight.module.homes.impl.Home;

/**
 * SunLight's {@code Home#updateLocation} changes the stored world name and coordinates but leaves the cached
 * {@link World} untouched, so a home moved to another world keeps teleporting players into the old one.
 * <p>
 * {@link PlayerHomeTeleportEvent} fires right before SunLight calls {@code Home#toLocation()}, which makes it the
 * place to bring the cached world back in line with the stored name.
 * <p>
 * KNOWN GAP: {@code HomesModule#handleRespawn} (respawning at a favorite home) also calls
 * {@code Home#toLocation()}, but fires no home event, so it is NOT covered here. A player whose favorite home was
 * moved to another world can still respawn in the wrong one until they teleport to that home once (which repairs the
 * cache) or SunLight is reloaded.
 */
final class HomeTeleportListener implements Listener {

    private final SunLightHomeFixPlugin plugin;

    HomeTeleportListener(@NotNull SunLightHomeFixPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onHomeTeleport(@NotNull PlayerHomeTeleportEvent event) {
        Home home = event.getHome();
        World cached = home.isActive() ? home.getWorld() : null;
        World real = Bukkit.getWorld(home.getWorldName());

        // Worlds are compared by identity: a reloaded world keeps its name but is a different instance.
        if (cached != real) {
            this.plugin.debug("Home world mismatch: player={}, home={}, cached={}, stored={}{}",
                event.getPlayer().getName(), home.getId(), cached == null ? "none" : cached.getName(),
                home.getWorldName(), real == null ? " (not loaded)" : "");
        }

        if (real == null) {
            event.setCancelled(true);
            this.plugin.sendMessage(event.getPlayer(), "world-not-loaded",
                Placeholder.unparsed("home", home.getName()),
                Placeholder.unparsed("world", home.getWorldName()));
            return;
        }

        home.activate(real);
    }
}
