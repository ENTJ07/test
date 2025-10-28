package cdab.overenchant.logic;

import cdab.overenchant.OverEnchantPlugin;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.Material;

public class EnhancementCalculator {

    private final OverEnchantPlugin plugin;

    public EnhancementCalculator(OverEnchantPlugin plugin) {
        this.plugin = plugin;
    }

    public double getBaseChance(int stage) {
        FileConfiguration c = plugin.getConfig();
        return c.getDouble("base-success." + stage, 50);
    }

    public double getBoosterBonus(ItemStack booster) {
        if (booster == null || booster.getType() == Material.AIR) return 0;
        String type = booster.getType().name().toLowerCase();

        if (type.contains("paper"))
            return plugin.getConfig().getDouble("boosters.paper.bonus");
        if (type.contains("book") && !type.contains("enchanted"))
            return plugin.getConfig().getDouble("boosters.book.bonus");
        if (type.contains("enchanted_book"))
            return plugin.getConfig().getDouble("boosters.enchanted_book.bonus");

        return 0;
    }
}
