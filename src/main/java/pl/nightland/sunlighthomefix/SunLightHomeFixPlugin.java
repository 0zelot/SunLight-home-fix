package pl.nightland.sunlighthomefix;

import java.util.List;

import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

public final class SunLightHomeFixPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        this.saveDefaultConfig();
        this.getServer().getPluginManager().registerEvents(new HomeTeleportListener(this), this);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label,
                             @NotNull String @NotNull [] args) {
        if (args.length != 1 || !args[0].equalsIgnoreCase("reload")) return false;

        this.reloadConfig();
        this.sendMessage(sender, "reloaded");
        return true;
    }

    @Override
    public @NotNull List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                               @NotNull String alias, @NotNull String @NotNull [] args) {
        return args.length == 1 && "reload".startsWith(args[0].toLowerCase()) ? List.of("reload") : List.of();
    }

    void sendMessage(@NotNull CommandSender recipient, @NotNull String key, @NotNull TagResolver... placeholders) {
        String message = this.getConfig().getString("messages." + key, "");
        if (message.isEmpty()) return;

        recipient.sendMessage(MiniMessage.miniMessage().deserialize(message, placeholders));
    }

    void debug(@NotNull String format, @NotNull Object... args) {
        if (!this.getConfig().getBoolean("debug")) return;

        this.getSLF4JLogger().info("[DEBUG] " + format, args);
    }
}
