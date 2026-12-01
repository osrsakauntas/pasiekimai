package lt.kodari.pasiekimai;

import com.cryptomorin.xseries.XMaterial;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class AchievementMenu implements Listener {

    private static final int PAGE_SIZE = 28;
    private static final List<Integer> CONTENT_SLOTS = Arrays.asList(
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43);
    private static final List<Integer> SHOP_SLOTS = Arrays.asList(
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43);

    private final PasiekimaiPlugin plugin;
    private final AchievementManager achievementManager;
    private final CosmeticManager cosmeticManager;

    public AchievementMenu(PasiekimaiPlugin plugin, AchievementManager achievementManager,
                           CosmeticManager cosmeticManager) {
        this.plugin = plugin;
        this.achievementManager = achievementManager;
        this.cosmeticManager = cosmeticManager;
    }

    public void openMainMenu(Player player) {
        MenuHolder holder = new MenuHolder(MenuType.MAIN, 0);
        String title = plugin.getConfig().getString("menu.main-title", "&5✦ &fPasiekimų centras");
        Inventory inventory = plugin.getServer().createInventory(holder, 27, color(title));
        holder.setInventory(inventory);
        fillMain(inventory);

        List<AchievementDefinition> definitions = achievementManager.getDefinitions();
        long completed = definitions.stream().filter(definition -> achievementManager.hasCompleted(player, definition)).count();
        inventory.setItem(11, item("BOOK", "Pasiekimai", lore("PASIEKIMAI",
                "&7Peržiūrėk pasiekimus ir jų užduotis.",
                "&7Gauk kreditų už jų įvykdymą.",
                "",
                "&dPažanga",
                "&7Įvykdyta: &f" + completed + "&8 / &f" + definitions.size(),
                "",
                "&d▶ &fSpustelėk peržiūrėti")));
        inventory.setItem(13, item("CHEST", "Vardo spalvos", lore("PARDUOTUVĖ",
                "&7Išleisk uždirbtus kreditus vardo spalvoms.",
                "&7Spalva matoma pokalbiuose, TAB ir virš galvos.",
                "",
                "&dKolekcija",
                "&7Spalvų: &f" + Cosmetic.values().length,
                "&7Tvarka: &fNuo pigiausios iki brangiausios",
                "",
                "&d▶ &fSpustelėk peržiūrėti")));
        inventory.setItem(15, item("GOLD_INGOT", "Tavo kreditai", lore("KREDITAI",
                "&7Peržiūrėk savo kreditų balansą.",
                "",
                "&dBalansas",
                "&7Kreditai: &f" + achievementManager.getCredits(player),
                "",
                "&d▶ &fSpustelėk peržiūrėti")));
        player.openInventory(inventory);
    }

    public void openAchievements(Player player, int page) {
        List<AchievementDefinition> definitions = achievementManager.getDefinitions();
        int maxPage = Math.max(0, (definitions.size() - 1) / PAGE_SIZE);
        page = Math.max(0, Math.min(page, maxPage));

        MenuHolder holder = new MenuHolder(MenuType.ACHIEVEMENTS, page);
        String title = plugin.getConfig().getString("menu.title", "&5✦ &fPasiekimai");
        Inventory inventory = plugin.getServer().createInventory(holder, 54,
                color(title + " &8| &f" + (page + 1) + "&8 / &f" + (maxPage + 1)));
        holder.setInventory(inventory);
        fill(inventory);

        int start = page * PAGE_SIZE;
        for (int index = 0; index < PAGE_SIZE && start + index < definitions.size(); index++) {
            AchievementDefinition definition = definitions.get(start + index);
            inventory.setItem(CONTENT_SLOTS.get(index), achievementItem(player, definition));
        }

        inventory.setItem(45, button("ARROW", "Puslapis atgal", page > 0));
        inventory.setItem(49, item("NETHER_STAR", "Pagrindinis meniu", lore("NAVIGACIJA",
                "&7Grįžk į pasiekimų centrą.", "", "&d▶ &fSpustelėk grįžti")));
        inventory.setItem(53, button("ARROW", "Kitas puslapis", page < maxPage));
        player.openInventory(inventory);
    }

    public void openShop(Player player, int page) {
        Cosmetic[] cosmetics = Cosmetic.values();
        int maxPage = Math.max(0, (cosmetics.length - 1) / SHOP_SLOTS.size());
        page = Math.max(0, Math.min(page, maxPage));
        MenuHolder holder = new MenuHolder(MenuType.SHOP, page);
        String title = plugin.getConfig().getString("menu.shop-title", "&5✦ &fVardo spalvos");
        Inventory inventory = plugin.getServer().createInventory(holder, 54,
                color(title + " &8| &f" + (page + 1) + "&8 / &f" + (maxPage + 1)));
        holder.setInventory(inventory);
        fill(inventory);

        int start = page * SHOP_SLOTS.size();
        for (int index = 0; index < SHOP_SLOTS.size() && start + index < cosmetics.length; index++) {
            Cosmetic cosmetic = cosmetics[start + index];
            boolean purchased = cosmeticManager.isPurchased(player, cosmetic);
            boolean active = cosmeticManager.isActive(player, cosmetic);
            int credits = achievementManager.getCredits(player);
            String rarity = cosmetic.getPrice() <= 35 ? "Įprasta"
                    : cosmetic.getPrice() <= 75 ? "Reta" : cosmetic.getPrice() <= 120 ? "Epinė" : "Legendinė";
            String action = purchased ? (active ? "Spustelėk išjungti" : "Spustelėk įjungti")
                    : credits >= cosmetic.getPrice() ? "Spustelėk įsigyti"
                    : "Trūksta " + (cosmetic.getPrice() - credits) + " kreditų";
            inventory.setItem(SHOP_SLOTS.get(index), item(cosmetic.getIcon(), cosmetic.getDisplayName(), lore("VARDO SPALVA",
                    "&7" + cosmetic.getDescription() + ".",
                    "&7Matoma pokalbiuose, TAB ir virš galvos.",
                    "",
                    "&dPeržiūra",
                    "&7Vardas: " + cosmetic.getChatValue() + player.getName(),
                    "&7Retumas: &f" + rarity,
                    "",
                    "&dĮsigijimas",
                    "&7Kaina: &f" + cosmetic.getPrice() + " kreditų",
                    "&7Tavo balansas: &f" + credits + " kreditų",
                    "&7Būsena: &f" + (active ? "Įjungta" : purchased ? "Įsigyta" : "Neįsigyta"),
                    "",
                    "&d▶ &f" + action)));
        }

        inventory.setItem(49, item("GOLD_INGOT", "Tavo kreditai", lore("KREDITAI",
                "&7Uždirbk kreditų įvykdydamas pasiekimus.",
                "", "&dBalansas", "&7Kreditai: &f" + achievementManager.getCredits(player))));
        inventory.setItem(45, item("NETHER_STAR", "Pagrindinis meniu", lore("NAVIGACIJA",
                "&7Grįžk į pasiekimų centrą.", "", "&d▶ &fSpustelėk grįžti")));
        inventory.setItem(48, button("ARROW", "Puslapis atgal", page > 0));
        inventory.setItem(50, button("ARROW", "Kitas puslapis", page < maxPage));
        player.openInventory(inventory);
    }

    public void openCredits(Player player) {
        MenuHolder holder = new MenuHolder(MenuType.CREDITS, 0);
        String title = plugin.getConfig().getString("menu.credits-title", "&5✦ &fTavo kreditai");
        Inventory inventory = plugin.getServer().createInventory(holder, 27, color(title));
        holder.setInventory(inventory);
        fillMain(inventory);

        inventory.setItem(13, item("GOLD_INGOT", "Kreditų balansas", lore("KREDITAI",
                "&7Kreditus gausi įvykdęs Minecraft pasiekimus.",
                "&7Juos gali išleisti vardo spalvų parduotuvėje.",
                "",
                "&dBalansas",
                "&7Kreditai: &f" + achievementManager.getCredits(player),
                "",
                "&dAtlygis už pasiekimą",
                "&7Lengvas: &f" + plugin.getConfig().getInt("reward-values.easy", 2) + " kreditų",
                "&7Vidutinis: &f" + plugin.getConfig().getInt("reward-values.medium", 3) + " kreditų",
                "&7Sunkus: &f" + plugin.getConfig().getInt("reward-values.hard", 6) + " kreditų",
                "&7Eksperto: &f" + plugin.getConfig().getInt("reward-values.expert", 10) + " kreditų",
                "",
                "&7Atlygis už kiekvieną pasiekimą skiriamas vieną kartą.")));
        inventory.setItem(22, item("ARROW", "Pagrindinis meniu", lore("NAVIGACIJA",
                "&7Grįžk į pasiekimų centrą.", "", "&d▶ &fSpustelėk grįžti")));
        player.openInventory(inventory);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof MenuHolder holder)) {
            return;
        }
        if (event.getRawSlot() < 0 || event.getRawSlot() >= top.getSize()) {
            return;
        }
        event.setCancelled(true);

        if (holder.type == MenuType.MAIN) {
            if (event.getRawSlot() == 11) {
                openAchievements(player, 0);
            } else if (event.getRawSlot() == 13) {
                openShop(player, 0);
            } else if (event.getRawSlot() == 15) {
                openCredits(player);
            }
            return;
        }

        if (holder.type == MenuType.ACHIEVEMENTS) {
            if (event.getRawSlot() == 45 && holder.page > 0) {
                openAchievements(player, holder.page - 1);
            } else if (event.getRawSlot() == 53) {
                openAchievements(player, holder.page + 1);
            } else if (event.getRawSlot() == 49) {
                openMainMenu(player);
            }
            return;
        }

        if (holder.type == MenuType.CREDITS) {
            if (event.getRawSlot() == 22) {
                openMainMenu(player);
            }
            return;
        }

        if (event.getRawSlot() == 45) {
            openMainMenu(player);
            return;
        }
        if (event.getRawSlot() == 48) {
            if (holder.page > 0) {
                openShop(player, holder.page - 1);
            }
            return;
        }
        if (event.getRawSlot() == 50) {
            openShop(player, holder.page + 1);
            return;
        }
        int cosmeticIndex = SHOP_SLOTS.indexOf(event.getRawSlot());
        int absoluteCosmeticIndex = holder.page * SHOP_SLOTS.size() + cosmeticIndex;
        if (cosmeticIndex < 0 || absoluteCosmeticIndex >= Cosmetic.values().length) {
            return;
        }

        Cosmetic cosmetic = Cosmetic.values()[absoluteCosmeticIndex];
        if (cosmeticManager.isPurchased(player, cosmetic)) {
            if (cosmeticManager.isActive(player, cosmetic)) {
                cosmeticManager.deactivate(player, cosmetic);
                sendMessage(player, plugin.getConfig().getString("messages.cosmetic-disabled",
                        "&7Išjungta vardo spalva: &f%cosmetic%&7.").replace("%cosmetic%", cosmetic.getDisplayName()));
            } else {
                cosmeticManager.activate(player, cosmetic);
                sendMessage(player, plugin.getConfig().getString("messages.cosmetic-enabled",
                        "&7Įjungta vardo spalva: &f%cosmetic%&7.").replace("%cosmetic%", cosmetic.getDisplayName()));
            }
            openShop(player, 0);
            return;
        }

        if (!cosmeticManager.buy(player, cosmetic)) {
            sendMessage(player, plugin.getConfig().getString("messages.not-enough-credits",
                    "&7Nepakanka kreditų. Reikia: &f%price% kreditų&7.").replace("%price%", String.valueOf(cosmetic.getPrice())));
            return;
        }
        sendMessage(player, plugin.getConfig().getString("messages.cosmetic-purchased",
                "&7Įsigyta vardo spalva: &f%cosmetic% &7už &f%price% kreditų&7.")
                .replace("%cosmetic%", cosmetic.getDisplayName())
                .replace("%price%", String.valueOf(cosmetic.getPrice())));
        openShop(player, 0);
    }

    private ItemStack achievementItem(Player player, AchievementDefinition definition) {
        boolean completed = achievementManager.hasCompleted(player, definition);
        String description = ChatColor.stripColor(color(definition.getDescription()));
        List<String> lore = lore("PASIEKIMAS",
                "&7" + description,
                "",
                "&dPažanga",
                "&7Būsena: &f" + (completed ? "Įvykdyta" : "Neįvykdyta"),
                "",
                "&dAtlygis",
                "&7Kreditai: &f+" + definition.getReward(),
                "&7Atlygis: &f" + (completed ? "Atsiimtas" : "Skiriamas automatiškai įvykdžius"));
        ItemStack item = definition.getIcon() == null ? item("BOOK", definition.getTitle(), lore)
                : definition.getIcon().clone();
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(displayName(definition.getTitle()));
            meta.setLore(colorList(lore));
            item.setItemMeta(meta);
        }
        return item;
    }

    private void fill(Inventory inventory) {
        ItemStack filler = item("GRAY_STAINED_GLASS_PANE", "&r", Collections.emptyList());
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            if (!CONTENT_SLOTS.contains(slot) && slot != 45 && slot != 48 && slot != 49 && slot != 50 && slot != 53) {
                inventory.setItem(slot, filler);
            }
        }
    }

    private void fillMain(Inventory inventory) {
        ItemStack filler = item("GRAY_STAINED_GLASS_PANE", "&r", Collections.emptyList());
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            if (slot != 11 && slot != 13 && slot != 15 && slot != 22) {
                inventory.setItem(slot, filler);
            }
        }
    }

    private ItemStack button(String material, String name, boolean enabled) {
        return item(material, name, lore("NAVIGACIJA",
                enabled ? "&7Perjunk pasiekimų centro puslapį." : "&7Daugiau puslapių nėra.",
                "", enabled ? "&d▶ &fSpustelėk perjungti" : "&7Šis puslapis nepasiekiamas."));
    }

    private List<String> lore(String category, String... lines) {
        List<String> lore = new ArrayList<>();
        lore.add("&8&m────────────────────────");
        lore.add("&8" + category);
        lore.add("");
        lore.addAll(Arrays.asList(lines));
        lore.add("&8&m────────────────────────");
        return lore;
    }

    private String displayName(String name) {
        String plain = ChatColor.stripColor(color(name));
        return plain.isEmpty() ? color("&r") : color("&d&l" + plain.toUpperCase(Locale.ROOT));
    }

    private void sendMessage(Player player, String message) {
        player.sendMessage(color(plugin.getConfig().getString("messages.prefix", "&5✦ &dPasiekimai &8» &7") + message));
    }

    private ItemStack item(String materialName, String name, List<String> lore) {
        ItemStack item = XMaterial.matchXMaterial(materialName).map(XMaterial::parseItem).orElse(null);
        if (item == null) {
            item = XMaterial.matchXMaterial("PAPER").map(XMaterial::parseItem).orElse(null);
        }
        if (item == null) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(displayName(name));
            meta.setLore(colorList(lore));
            item.setItemMeta(meta);
        }
        return item;
    }

    private List<String> colorList(List<String> lines) {
        List<String> colored = new ArrayList<>();
        for (String line : lines) {
            colored.add(color(line));
        }
        return colored;
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text == null ? "" : text);
    }

    private enum MenuType {
        MAIN,
        ACHIEVEMENTS,
        SHOP,
        CREDITS
    }

    private static final class MenuHolder implements InventoryHolder {
        private final MenuType type;
        private final int page;
        private Inventory inventory;

        private MenuHolder(MenuType type, int page) {
            this.type = type;
            this.page = page;
        }

        private void setInventory(Inventory inventory) {
            this.inventory = inventory;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
}