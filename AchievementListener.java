package lt.kodari.pasiekimai;

import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import org.bukkit.event.player.PlayerJoinEvent;

public final class AchievementListener implements Listener {

    private final AchievementManager achievementManager;

    public AchievementListener(AchievementManager achievementManager) {
        this.achievementManager = achievementManager;
    }

    @EventHandler
    public void onAdvancementDone(PlayerAdvancementDoneEvent event) {
        if (!achievementManager.award(event.getPlayer(), event.getAdvancement())) {
            return;
        }

        String title = event.getAdvancement().getKey().toString();
        for (AchievementDefinition definition : achievementManager.getDefinitions()) {
            if (definition.getKey().equals(event.getAdvancement().getKey().toString())) {
                title = definition.getTitle();
                break;
            }
        }
        int reward = achievementManager.getDefinitions().stream()
                .filter(definition -> definition.getKey().equals(event.getAdvancement().getKey().toString()))
                .mapToInt(AchievementDefinition::getReward)
                .findFirst()
                .orElse(0);
        String message = achievementManager.getPlugin().getConfig().getString(
                "messages.achievement-completed", "&7Įvykdytas pasiekimas: &f%achievement%&7. &d+ &f%credits% kreditų&7.");
        message = message.replace("%credits%", String.valueOf(reward)).replace("%achievement%", title);
        String prefix = achievementManager.getPlugin().getConfig().getString("messages.prefix", "&5✦ &dPasiekimai &8» &7");
        event.getPlayer().sendMessage(ChatColor.translateAlternateColorCodes('&', prefix + message));
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        achievementManager.synchronize(event.getPlayer());
    }
}