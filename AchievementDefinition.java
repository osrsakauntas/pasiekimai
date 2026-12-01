package lt.kodari.pasiekimai;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.inventory.ItemStack;

@Getter
@AllArgsConstructor
public final class AchievementDefinition {

    private final String key;
    private final String title;
    private final String description;
    private final ItemStack icon;
    private final int reward;
}