package lt.kodari.pasiekimai;

import org.bukkit.command.PluginCommand;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class PasiekimaiPlugin extends JavaPlugin {

    private PlayerDataStore dataStore;
    private AchievementManager achievementManager;
    private CosmeticManager cosmeticManager;
    private AchievementMenu achievementMenu;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        if (!getConfig().isSet("balance-version") || getConfig().getInt("balance-version") < 2) {
            for (String path : new String[] {"reward-default", "reward-values.easy",
                    "reward-values.medium", "reward-values.hard", "reward-values.expert"}) {
                getConfig().set(path, getConfig().getDefaults().get(path));
            }
            getConfig().set("balance-version", 2);
            saveConfig();
        }
        if (!getConfig().isSet("style-version") || getConfig().getInt("style-version") < 1) {
            for (String section : new String[] {"menu", "messages"}) {
                for (String key : getConfig().getDefaults().getConfigurationSection(section).getKeys(false)) {
                    String path = section + "." + key;
                    getConfig().set(path, getConfig().getDefaults().get(path));
                }
            }
            getConfig().set("style-version", 1);
            saveConfig();
        }

        dataStore = new PlayerDataStore(this);
        dataStore.load();

        achievementManager = new AchievementManager(this, dataStore);
        achievementManager.loadAdvancements();

        cosmeticManager = new CosmeticManager(this, dataStore);
        achievementMenu = new AchievementMenu(this, achievementManager, cosmeticManager);

        getServer().getPluginManager().registerEvents(
                new AchievementListener(achievementManager), this);
        getServer().getPluginManager().registerEvents(achievementMenu, this);
        getServer().getPluginManager().registerEvents(new CosmeticListener(cosmeticManager), this);
        for (org.bukkit.entity.Player player : Bukkit.getOnlinePlayers()) {
            cosmeticManager.apply(player);
        }
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (org.bukkit.entity.Player player : Bukkit.getOnlinePlayers()) {
                cosmeticManager.apply(player);
            }
        }, 1L, 2L);
        PasiekimaiCommand command = new PasiekimaiCommand(achievementMenu);
        PluginCommand pluginCommand = getCommand("pasiekimai");
        if (pluginCommand != null) {
            pluginCommand.setExecutor(command);
            pluginCommand.setTabCompleter(command);
        }

        DuotiKredituCommand giveCreditsCommand = new DuotiKredituCommand(achievementManager);
        PluginCommand giveCreditsPluginCommand = getCommand("duotikreditu");
        if (giveCreditsPluginCommand != null) {
            giveCreditsPluginCommand.setExecutor(giveCreditsCommand);
            giveCreditsPluginCommand.setTabCompleter(giveCreditsCommand);
        }

        getLogger().info("Įkelta " + achievementManager.getDefinitions().size() + " Minecraft pasiekimų.");
    }

    @Override
    public void onDisable() {
        if (cosmeticManager != null) {
            cosmeticManager.clearNameTags();
        }
        if (dataStore != null) {
            dataStore.save();
        }
    }

    public AchievementManager getAchievementManager() {
        return achievementManager;
    }

    public CosmeticManager getCosmeticManager() {
        return cosmeticManager;
    }
}