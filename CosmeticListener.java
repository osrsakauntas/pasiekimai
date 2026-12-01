package lt.kodari.pasiekimai;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import io.papermc.paper.chat.ChatRenderer;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class CosmeticListener implements Listener {

    private final CosmeticManager cosmeticManager;

    public CosmeticListener(CosmeticManager cosmeticManager) {
        this.cosmeticManager = cosmeticManager;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        if (cosmeticManager.getChatColor(event.getPlayer()) == null
                && cosmeticManager.getChatPrefix(event.getPlayer()).isEmpty()) {
            return;
        }

        String format = event.getFormat();
        if (format.contains("%1$s")) {
            event.setFormat(format.replace("%1$s",
                    cosmeticManager.getFormattedName(event.getPlayer())));
        } else if (format.contains("%s")) {
            event.setFormat(format.replace("%s",
                    cosmeticManager.getFormattedName(event.getPlayer())));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPaperChat(AsyncChatEvent event) {
        if (cosmeticManager.getChatColor(event.getPlayer()) == null
                && cosmeticManager.getChatPrefix(event.getPlayer()).isEmpty()) {
            return;
        }

        ChatRenderer originalRenderer = event.renderer();
        event.renderer((source, sourceDisplayName, message, viewer) -> {
            String existingName = LegacyComponentSerializer.legacySection().serialize(sourceDisplayName);
            String formattedName = cosmeticManager.formatChatName(source, existingName);
            Component formattedSourceName = LegacyComponentSerializer.legacySection().deserialize(formattedName);
            return originalRenderer.render(source, formattedSourceName, message, viewer);
        });
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onJoin(PlayerJoinEvent event) {
        cosmeticManager.applyNextTick(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        cosmeticManager.removeNameTag(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onWorldChange(PlayerChangedWorldEvent event) {
        cosmeticManager.applyNextTick(event.getPlayer());
    }
}