package lt.kodari.pasiekimai;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.UUID;

public final class CosmeticManager {

    private final JavaPlugin plugin;
    private final PlayerDataStore dataStore;
    private final Set<Team> nameTagTeams = new HashSet<>();
    private final Set<UUID> tabNameTagPlayers = new HashSet<>();

    public CosmeticManager(JavaPlugin plugin, PlayerDataStore dataStore) {
        this.plugin = plugin;
        this.dataStore = dataStore;
    }

    public Cosmetic getById(String id) {
        for (Cosmetic cosmetic : Cosmetic.values()) {
            if (cosmetic.getId().equalsIgnoreCase(id)) {
                return cosmetic;
            }
        }
        return null;
    }

    public Cosmetic getActive(Player player) {
        String id = dataStore.getActiveCosmetic(player.getUniqueId());
        return id == null ? null : getById(id);
    }

    public boolean isActive(Player player, Cosmetic cosmetic) {
        String id = dataStore.getActiveCosmetic(player.getUniqueId(), cosmetic.getCategory().name());
        return cosmetic.getId().equalsIgnoreCase(id);
    }

    public boolean isPurchased(Player player, Cosmetic cosmetic) {
        return dataStore.hasCosmetic(player.getUniqueId(), cosmetic.getId());
    }

    public boolean buy(Player player, Cosmetic cosmetic) {
        if (isPurchased(player, cosmetic)) {
            return false;
        }
        if (!dataStore.removeCredits(player.getUniqueId(), cosmetic.getPrice())) {
            return false;
        }
        dataStore.addCosmetic(player.getUniqueId(), cosmetic.getId());
        activate(player, cosmetic);
        dataStore.save();
        return true;
    }

    public boolean activate(Player player, Cosmetic cosmetic) {
        if (!isPurchased(player, cosmetic)) {
            return false;
        }
        dataStore.setActiveCosmetic(player.getUniqueId(), cosmetic.getCategory().name(), cosmetic.getId());
        dataStore.save();
        apply(player);
        applyNextTick(player);
        return true;
    }

    public boolean deactivate(Player player, Cosmetic cosmetic) {
        if (!isActive(player, cosmetic)) {
            return false;
        }
        dataStore.setActiveCosmetic(player.getUniqueId(), cosmetic.getCategory().name(), null);
        dataStore.save();
        apply(player);
        applyNextTick(player);
        return true;
    }

    public void apply(Player player) {
        String color = getChatColor(player);
        String currentDisplayName = player.getDisplayName();
        String displayPrefix = prefixBeforeName(currentDisplayName, player.getName());
        String displaySuffix = suffixAfterName(currentDisplayName, player.getName());
        String cosmeticPrefix = getChatPrefix(player);
        String displayName = displayPrefix + cosmeticPrefix + ChatColor.RESET
                + (color == null ? ChatColor.WHITE : color) + player.getName()
                + ChatColor.RESET + displaySuffix;
        if (!displayName.equals(currentDisplayName)) {
            player.setDisplayName(displayName);
        }
        applyTab(player);
        applyNameTag(player);
    }

    private void applyNameTag(Player player) {
        String color = getChatColor(player);
        if (applyTabPluginNameTag(player, color) || color == null) {
            removeNameTagTeams(player);
            return;
        }

        Set<Scoreboard> scoreboards = new HashSet<>();
        scoreboards.add(plugin.getServer().getScoreboardManager().getMainScoreboard());
        for (Player viewer : plugin.getServer().getOnlinePlayers()) {
            scoreboards.add(viewer.getScoreboard());
        }

        String teamName = "psn_" + player.getUniqueId().toString().replace("-", "").substring(0, 12);
        ChatColor nameColor = ChatColor.getByChar(color.charAt(color.length() - 1));
        for (Scoreboard scoreboard : scoreboards) {
            Team team = scoreboard.getEntryTeam(player.getName());
            if (team != null && !nameTagTeams.contains(team)) {
                continue;
            }
            if (team == null) {
                team = scoreboard.getTeam(teamName);
                if (team != null && !nameTagTeams.contains(team)) {
                    continue;
                }
                if (team == null) {
                    team = scoreboard.registerNewTeam(teamName);
                    nameTagTeams.add(team);
                }
                team.addEntry(player.getName());
            }
            if (!color.equals(team.getPrefix())) {
                team.setPrefix(color);
            }
            if (nameColor != null && nameColor.isColor() && team.getColor() != nameColor) {
                team.setColor(nameColor);
            }
        }
    }

    private boolean applyTabPluginNameTag(Player player, String color) {
        if (plugin.getServer().getPluginManager().getPlugin("TAB") == null) {
            return false;
        }

        try {
            Class<?> tabApiClass = Class.forName("me.neznamy.tab.api.TabAPI");
            Object tabApi = tabApiClass.getMethod("getInstance").invoke(null);
            Object nameTagManager = tabApiClass.getMethod("getNameTagManager").invoke(tabApi);
            if (nameTagManager == null) {
                return false;
            }
            Object tabPlayer = tabApiClass.getMethod("getPlayer", UUID.class)
                    .invoke(tabApi, player.getUniqueId());
            if (tabPlayer == null) {
                return true;
            }
            if (color == null && !tabNameTagPlayers.contains(player.getUniqueId())) {
                return true;
            }

            String desiredPrefix = null;
            if (color != null) {
                String originalPrefix = (String) findMethod(nameTagManager.getClass(), "getOriginalRawPrefix", 1)
                        .invoke(nameTagManager, tabPlayer);
                desiredPrefix = (originalPrefix == null ? "" : originalPrefix) + colorToAmpersand(color);
            }
            Object customPrefix = findMethod(nameTagManager.getClass(), "getCustomPrefix", 1)
                    .invoke(nameTagManager, tabPlayer);
            if (!java.util.Objects.equals(customPrefix, desiredPrefix)) {
                findMethod(nameTagManager.getClass(), "setPrefix", 2)
                        .invoke(nameTagManager, tabPlayer, desiredPrefix);
            }
            if (color == null) {
                tabNameTagPlayers.remove(player.getUniqueId());
            } else {
                tabNameTagPlayers.add(player.getUniqueId());
            }
            return true;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            return false;
        }
    }

    private void removeNameTagTeams(Player player) {
        Iterator<Team> iterator = nameTagTeams.iterator();
        while (iterator.hasNext()) {
            Team team = iterator.next();
            if (team.getScoreboard() == null) {
                iterator.remove();
                continue;
            }
            if (team.hasEntry(player.getName())) {
                team.removeEntry(player.getName());
            }
            if (team.getSize() == 0) {
                team.unregister();
                iterator.remove();
            }
        }
    }

    public void removeNameTag(Player player) {
        removeNameTagTeams(player);
        tabNameTagPlayers.remove(player.getUniqueId());
    }

    public void clearNameTags() {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            applyTabPluginNameTag(player, null);
        }
        for (Team team : nameTagTeams) {
            if (team.getScoreboard() != null) {
                team.unregister();
            }
        }
        nameTagTeams.clear();
        tabNameTagPlayers.clear();
    }

    public void applyTab(Player player) {
        if (applyTabPluginFormat(player)) {
            return;
        }

        String basePlayerListName = player.getPlayerListName() == null
                ? player.getName() : player.getPlayerListName();
        String listPrefix = prefixBeforeName(basePlayerListName, player.getName());
        String listSuffix = suffixAfterName(basePlayerListName, player.getName());
        String color = getChatColor(player);
        String playerListName = listPrefix + getChatPrefix(player) + ChatColor.RESET
                + (color == null ? ChatColor.WHITE : color) + player.getName() + ChatColor.RESET + listSuffix;
        if (!playerListName.equals(player.getPlayerListName())) {
            player.setPlayerListName(playerListName);
        }
    }

    private boolean applyTabPluginFormat(Player player) {
        if (plugin.getServer().getPluginManager().getPlugin("TAB") == null) {
            return false;
        }

        try {
            Class<?> tabApiClass = Class.forName("me.neznamy.tab.api.TabAPI");
            Object tabApi = tabApiClass.getMethod("getInstance").invoke(null);
            Object tabPlayer = tabApiClass.getMethod("getPlayer", UUID.class)
                    .invoke(tabApi, player.getUniqueId());
            if (tabPlayer == null) {
                return true;
            }

            Object formatManager = tabApiClass.getMethod("getTabListFormatManager").invoke(tabApi);
            if (formatManager == null) {
                return true;
            }

            String originalPrefix = (String) findMethod(formatManager.getClass(), "getOriginalRawPrefix", 1)
                    .invoke(formatManager, tabPlayer);
            String originalName = (String) findMethod(formatManager.getClass(), "getOriginalRawName", 1)
                    .invoke(formatManager, tabPlayer);
            if (originalName == null || originalName.isBlank()) {
                originalName = "%player%";
            }

            String symbol = toAmpersand(getChatPrefix(player));
            String color = getChatColor(player);
            String desiredPrefix = symbol.isEmpty()
                    ? null
                    : (originalPrefix == null ? "" : originalPrefix) + symbol;
            String desiredName = color == null
                    ? null
                    : colorToAmpersand(color) + originalName.replace("%player%", "%player%&r");

            java.lang.reflect.Method getCustomPrefix = findMethod(formatManager.getClass(), "getCustomPrefix", 1);
            java.lang.reflect.Method getCustomName = findMethod(formatManager.getClass(), "getCustomName", 1);
            java.lang.reflect.Method setPrefix = findMethod(formatManager.getClass(), "setPrefix", 2);
            java.lang.reflect.Method setName = findMethod(formatManager.getClass(), "setName", 2);

            if (!java.util.Objects.equals(getCustomPrefix.invoke(formatManager, tabPlayer), desiredPrefix)) {
                setPrefix.invoke(formatManager, tabPlayer, desiredPrefix);
            }
            if (!java.util.Objects.equals(getCustomName.invoke(formatManager, tabPlayer), desiredName)) {
                setName.invoke(formatManager, tabPlayer, desiredName);
            }
            return true;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            return false;
        }
    }

    private java.lang.reflect.Method findMethod(Class<?> type, String name, int parameterCount)
            throws NoSuchMethodException {
        for (java.lang.reflect.Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == parameterCount) {
                return method;
            }
        }
        throw new NoSuchMethodException(name);
    }

    private String toAmpersand(String value) {
        return value.replace(ChatColor.COLOR_CHAR, '&');
    }

    private String colorToAmpersand(String value) {
        return value.replace(ChatColor.COLOR_CHAR, '&');
    }

    public void applyNextTick(Player player) {
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (player.isOnline()) {
                apply(player);
            }
        });
    }

    private String prefixBeforeName(String displayName, String playerName) {
        int nameIndex = displayName.indexOf(playerName);
        return nameIndex < 0 ? "" : displayName.substring(0, nameIndex);
    }

    private String suffixAfterName(String displayName, String playerName) {
        int nameIndex = displayName.indexOf(playerName);
        return nameIndex < 0 ? "" : displayName.substring(nameIndex + playerName.length());
    }

    public String getFormattedName(Player player) {
        String color = getChatColor(player);
        String currentDisplayName = player.getDisplayName();
        String displayPrefix = prefixBeforeName(currentDisplayName, player.getName());
        String suffix = suffixAfterName(currentDisplayName, player.getName());
        String prefix = getChatPrefix(player);
        return displayPrefix + prefix + (color == null ? ChatColor.WHITE : color) + player.getName()
                + ChatColor.RESET + suffix;
    }

    public String formatChatName(Player player, String existingName) {
        String name = player.getName();
        int nameIndex = existingName.indexOf(name);
        if (nameIndex < 0) {
            return getFormattedName(player);
        }

        String existingPrefix = existingName.substring(0, nameIndex);
        String existingSuffix = existingName.substring(nameIndex + name.length());

        String color = getChatColor(player);
        return existingPrefix + getChatPrefix(player)
                + (color == null ? ChatColor.WHITE : color) + name
                + ChatColor.RESET + existingSuffix;
    }

    public String getChatColor(Player player) {
        String id = dataStore.getActiveCosmetic(player.getUniqueId(), Cosmetic.Category.COLOR.name());
        Cosmetic cosmetic = id == null ? null : getById(id);
        if (cosmetic == null) {
            return null;
        }
        return ChatColor.translateAlternateColorCodes('&', cosmetic.getChatValue());
    }

    public String getChatPrefix(Player player) {
        return "";
    }

    public String message(String path, String fallback) {
        return plugin.getConfig().getString(path, fallback);
    }
}