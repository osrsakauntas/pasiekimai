package lt.kodari.pasiekimai;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class DuotiKredituCommand implements CommandExecutor, TabCompleter {

    private final AchievementManager achievementManager;

    public DuotiKredituCommand(AchievementManager achievementManager) {
        this.achievementManager = achievementManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("pasiekimai.admin")) {
            sendMessage(sender, "&7Neturi teisės naudoti šios komandos.");
            return true;
        }
        if (args.length != 2) {
            sendMessage(sender, "&7Naudojimas: &f/duotikreditu <žaidėjas> <kiekis>");
            return true;
        }

        OfflinePlayer target = Bukkit.getPlayerExact(args[0]);
        if (target == null) {
            target = Bukkit.getOfflinePlayer(args[0]);
        }
        if (!target.isOnline() && !target.hasPlayedBefore()) {
            sendMessage(sender, "&7Žaidėjas nerastas arba dar nėra prisijungęs.");
            return true;
        }

        int amount;
        try {
            amount = Integer.parseInt(args[1]);
        } catch (NumberFormatException exception) {
            sendMessage(sender, "&7Kreditų kiekis turi būti sveikasis skaičius.");
            return true;
        }
        if (amount <= 0 || amount > 1_000_000_000) {
            sendMessage(sender, "&7Kreditų kiekis turi būti nuo &f1 &7iki &f1 000 000 000&7.");
            return true;
        }

        achievementManager.giveCredits(target.getUniqueId(), amount);
        String targetName = target.getName() == null ? args[0] : target.getName();
        sendMessage(sender, "&7Žaidėjui &f" + targetName + " &7suteikta &f" + amount + " kreditų&7.");
        if (target.isOnline()) {
            sendMessage(target.getPlayer(), "&7Gavai &f" + amount + " kreditų&7.");
        }
        return true;
    }

    private void sendMessage(CommandSender sender, String message) {
        String prefix = achievementManager.getPlugin().getConfig().getString("messages.prefix", "&5✦ &dPasiekimai &8» &7");
        sender.sendMessage(ChatColor.translateAlternateColorCodes('&', prefix + message));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> names = new ArrayList<>();
            for (org.bukkit.entity.Player player : Bukkit.getOnlinePlayers()) {
                names.add(player.getName());
            }
            return names;
        }
        if (args.length == 2) {
            return List.of("100", "500", "1000");
        }
        return Collections.emptyList();
    }
}