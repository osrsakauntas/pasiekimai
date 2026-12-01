package lt.kodari.pasiekimai;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public final class PlayerDataStore {

    private final JavaPlugin plugin;
    private final File file;
    private FileConfiguration data;
    private final Set<UUID> loadedPlayers = new HashSet<>();
    private final Map<UUID, Integer> credits = new HashMap<>();
    private final Map<UUID, Set<String>> completed = new HashMap<>();
    private final Map<UUID, Set<String>> purchasedCosmetics = new HashMap<>();
    private final Map<UUID, Map<String, String>> activeCosmetics = new HashMap<>();

    public PlayerDataStore(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "data.yml");
    }

    public void load() {
        if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
            plugin.getLogger().warning("Nepavyko sukurti plugin aplanko.");
        }
        data = YamlConfiguration.loadConfiguration(file);
    }

    public synchronized int getCredits(UUID uuid) {
        ensureLoaded(uuid);
        return credits.get(uuid);
    }

    public synchronized void addCredits(UUID uuid, int amount) {
        ensureLoaded(uuid);
        credits.put(uuid, Math.max(0, credits.get(uuid) + amount));
    }

    public synchronized boolean removeCredits(UUID uuid, int amount) {
        ensureLoaded(uuid);
        if (credits.get(uuid) < amount) {
            return false;
        }
        credits.put(uuid, credits.get(uuid) - amount);
        return true;
    }

    public synchronized boolean hasCompleted(UUID uuid, String key) {
        ensureLoaded(uuid);
        return completed.get(uuid).contains(key);
    }

    public synchronized boolean addCompleted(UUID uuid, String key) {
        ensureLoaded(uuid);
        return completed.get(uuid).add(key);
    }

    public synchronized boolean hasCosmetic(UUID uuid, String cosmeticId) {
        ensureLoaded(uuid);
        return purchasedCosmetics.get(uuid).contains(cosmeticId);
    }

    public synchronized void addCosmetic(UUID uuid, String cosmeticId) {
        ensureLoaded(uuid);
        purchasedCosmetics.get(uuid).add(cosmeticId);
    }

    public synchronized String getActiveCosmetic(UUID uuid) {
        ensureLoaded(uuid);
        Map<String, String> cosmetics = activeCosmetics.get(uuid);
        return cosmetics == null ? null : cosmetics.get("COLOR");
    }

    public synchronized void setActiveCosmetic(UUID uuid, String cosmeticId) {
        ensureLoaded(uuid);
        if (cosmeticId == null) {
            Map<String, String> cosmetics = activeCosmetics.get(uuid);
            if (cosmetics != null) {
                cosmetics.remove("COLOR");
            }
        } else {
            activeCosmetics.computeIfAbsent(uuid, ignored -> new HashMap<>()).put("COLOR", cosmeticId);
        }
    }

    public synchronized String getActiveCosmetic(UUID uuid, String category) {
        ensureLoaded(uuid);
        Map<String, String> cosmetics = activeCosmetics.get(uuid);
        return cosmetics == null ? null : cosmetics.get(category);
    }

    public synchronized void setActiveCosmetic(UUID uuid, String category, String cosmeticId) {
        ensureLoaded(uuid);
        Map<String, String> cosmetics = activeCosmetics.computeIfAbsent(uuid, ignored -> new HashMap<>());
        if (cosmeticId == null) {
            cosmetics.remove(category);
        } else {
            cosmetics.put(category, cosmeticId);
        }
    }

    public synchronized void save() {
        if (data == null) {
            return;
        }

        for (UUID uuid : loadedPlayers) {
            String path = "players." + uuid;
            data.set(path + ".credits", credits.getOrDefault(uuid, 0));
            data.set(path + ".completed", new ArrayList<>(completed.getOrDefault(uuid, Set.of())));
            data.set(path + ".cosmetics", new ArrayList<>(purchasedCosmetics.getOrDefault(uuid, Set.of())));
            data.set(path + ".active-cosmetic", getActiveCosmetic(uuid));
            data.set(path + ".active-cosmetics", activeCosmetics.getOrDefault(uuid, new HashMap<>()));
        }

        try {
            data.save(file);
        } catch (IOException exception) {
            plugin.getLogger().warning("Nepavyko išsaugoti žaidėjų duomenų: " + exception.getMessage());
        }
    }

    private void ensureLoaded(UUID uuid) {
        if (loadedPlayers.contains(uuid)) {
            return;
        }

        String path = "players." + uuid;
        credits.put(uuid, data.getInt(path + ".credits", 0));
        completed.put(uuid, new HashSet<>(data.getStringList(path + ".completed")));
        purchasedCosmetics.put(uuid, new HashSet<>(data.getStringList(path + ".cosmetics")));

        Map<String, String> active = new HashMap<>();
        if (data.isConfigurationSection(path + ".active-cosmetics")) {
            for (String category : data.getConfigurationSection(path + ".active-cosmetics").getKeys(false)) {
                String cosmeticId = data.getString(path + ".active-cosmetics." + category);
                if (cosmeticId != null && !cosmeticId.isBlank()) {
                    active.put(category.toUpperCase(Locale.ROOT), cosmeticId);
                }
            }
        }
        String oldActiveCosmetic = data.getString(path + ".active-cosmetic");
        if (active.get("COLOR") == null && oldActiveCosmetic != null && !oldActiveCosmetic.isBlank()) {
            active.put("COLOR", oldActiveCosmetic);
        }
        if (!active.isEmpty()) {
            activeCosmetics.put(uuid, active);
        }
        loadedPlayers.add(uuid);
    }
}