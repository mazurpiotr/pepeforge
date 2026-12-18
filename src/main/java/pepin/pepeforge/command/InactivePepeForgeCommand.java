package pepin.pepeforge.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.lang.PluginLang;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Handles {@code /pepeforge} while the runtime is inactive after a failed reload. Only {@code reload} is
 * available, so an administrator can recover once the reported problem is fixed.
 */
public final class InactivePepeForgeCommand implements CommandExecutor, TabCompleter {

    private static final String RELOAD = "reload";

    private final PepeForgePlugin plugin;
    private final PluginLang lang;

    public InactivePepeForgeCommand(PepeForgePlugin plugin, PluginLang lang) {
        this.plugin = Objects.requireNonNull(plugin);
        this.lang = Objects.requireNonNull(lang);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && RELOAD.equalsIgnoreCase(args[0])) {
            if (!canReload(sender)) {
                sender.sendMessage(lang.message("messages.command.no_permission"));
                return true;
            }
            sender.sendMessage(lang.message(plugin.reloadPlugin().messageKey()));
            return true;
        }
        sender.sendMessage(lang.message("messages.config.runtime_inactive"));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1 && canReload(sender) && RELOAD.startsWith(args[0].toLowerCase(Locale.ROOT))) {
            return List.of(RELOAD);
        }
        return List.of();
    }

    private static boolean canReload(CommandSender sender) {
        return sender.hasPermission("pepeforge.reload") || sender.isOp();
    }
}
