package lt.kodari.pasiekimai;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

public final class PasiekimaiCommand implements CommandExecutor, TabCompleter {

    private final AchievementMenu menu;

    public PasiekimaiCommand(AchievementMenu menu) {
        this.menu = menu;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    "&5✦ &dPasiekimai &8» &7Ši komanda skirta tik žaidėjams."));
            return true;
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("shop")) {
            menu.openShop(player, 0);
            return true;
        }
        if (args.length > 0 && args[0].equalsIgnoreCase("credits")) {
            menu.openCredits(player);
            return true;
        }

        menu.openMainMenu(player);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return List.of("shop", "credits");
        }
        return Collections.emptyList();
    }
}