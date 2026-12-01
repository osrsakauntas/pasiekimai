package lt.kodari.pasiekimai;

import org.bukkit.Bukkit;
import org.bukkit.advancement.Advancement;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import io.papermc.paper.advancement.AdvancementDisplay;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class AchievementManager {

    private final JavaPlugin plugin;
    private final PlayerDataStore dataStore;
    private final Map<String, AchievementDefinition> definitions = new LinkedHashMap<>();

    public AchievementManager(JavaPlugin plugin, PlayerDataStore dataStore) {
        this.plugin = plugin;
        this.dataStore = dataStore;
    }

    public JavaPlugin getPlugin() {
        return plugin;
    }

    public void loadAdvancements() {
        definitions.clear();
        Iterator<Advancement> advancements = Bukkit.advancementIterator();
        while (advancements.hasNext()) {
            Advancement advancement = advancements.next();
            String key = advancement.getKey().toString();
            if (!key.startsWith("minecraft:") || key.startsWith("minecraft:recipes/")) {
                continue;
            }
            if (isExcluded(key)) {
                continue;
            }

            AdvancementDisplay display = advancement.getDisplay();
            if (display == null) {
                continue;
            }

            String displayTitle = LegacyComponentSerializer.legacySection().serialize(display.title());
            String displayDescription = LegacyComponentSerializer.legacySection().serialize(display.description());
            String title = AchievementTranslations.title(key, displayTitle);
            String description = AchievementTranslations.description(key, displayDescription);
            ItemStack icon = display.icon() == null ? null : display.icon().clone();
            int reward = getReward(key);

            definitions.put(key, new AchievementDefinition(
                    key,
                    title == null || title.isBlank() ? key : title,
                    description == null ? "" : description,
                    icon,
                    Math.max(0, reward)));
        }

        List<Map.Entry<String, AchievementDefinition>> sorted = new ArrayList<>(definitions.entrySet());
        sorted.sort(Map.Entry.comparingByKey());
        definitions.clear();
        for (Map.Entry<String, AchievementDefinition> entry : sorted) {
            definitions.put(entry.getKey(), entry.getValue());
        }
    }

    private boolean isExcluded(String key) {
        String path = key.substring("minecraft:".length());
        return path.startsWith("nether/")
                || path.startsWith("end/")
                || path.startsWith("husbandry/")
                || path.equals("story/enter_the_nether")
                || path.equals("story/enter_the_end")
                || path.equals("story/follow_ender_eye");
    }

    private int getReward(String key) {
        String overridePath = "rewards." + key;
        if (plugin.getConfig().contains(overridePath)) {
            return Math.max(0, plugin.getConfig().getInt(overridePath));
        }

        String difficulty = "medium";
        if (plugin.getConfig().getStringList("reward-difficulty.easy").contains(key)) {
            difficulty = "easy";
        } else if (plugin.getConfig().getStringList("reward-difficulty.hard").contains(key)) {
            difficulty = "hard";
        } else if (plugin.getConfig().getStringList("reward-difficulty.expert").contains(key)) {
            difficulty = "expert";
        }
        return Math.max(0, plugin.getConfig().getInt(
                "reward-values." + difficulty,
                plugin.getConfig().getInt("reward-default", 3)));
    }

    public List<AchievementDefinition> getDefinitions() {
        return new ArrayList<>(definitions.values());
    }

    public boolean hasCompleted(Player player, AchievementDefinition definition) {
        return dataStore.hasCompleted(player.getUniqueId(), definition.getKey());
    }

    public int getCredits(Player player) {
        return dataStore.getCredits(player.getUniqueId());
    }

    public boolean removeCredits(Player player, int amount) {
        boolean removed = dataStore.removeCredits(player.getUniqueId(), amount);
        if (removed) {
            dataStore.save();
        }
        return removed;
    }

    public void giveCredits(UUID uuid, int amount) {
        dataStore.addCredits(uuid, amount);
        dataStore.save();
    }

    public boolean award(Player player, Advancement advancement) {
        AchievementDefinition definition = definitions.get(advancement.getKey().toString());
        if (definition == null || !dataStore.addCompleted(player.getUniqueId(), definition.getKey())) {
            return false;
        }

        dataStore.addCredits(player.getUniqueId(), definition.getReward());
        dataStore.save();
        return true;
    }

    public void synchronize(Player player) {
        boolean changed = false;
        for (Map.Entry<String, AchievementDefinition> entry : definitions.entrySet()) {
            Advancement advancement = Bukkit.getAdvancement(org.bukkit.NamespacedKey.fromString(entry.getKey()));
            if (advancement == null || !player.getAdvancementProgress(advancement).isDone()) {
                continue;
            }
            if (dataStore.addCompleted(player.getUniqueId(), entry.getKey())) {
                dataStore.addCredits(player.getUniqueId(), entry.getValue().getReward());
                changed = true;
            }
        }
        if (changed) {
            dataStore.save();
        }
    }
}