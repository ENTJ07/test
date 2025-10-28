package cdab.overenchant.items;

import cdab.overenchant.OverEnchantPlugin;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

public class BoosterManager {
    private final OverEnchantPlugin plugin;
    private final Map<String, BoosterItem> boosters = new HashMap<>();
    private final BoosterItem restoreToken;
    private final NamespacedKey keyBooster;
    private final NamespacedKey keyRestore;

    public BoosterManager(OverEnchantPlugin plugin) {
        this.plugin = plugin;
        FileConfiguration c = plugin.getConfig();

        keyBooster = plugin.keyBoosterBonus();
        keyRestore = new NamespacedKey(plugin, c.getString("restore-token.persistent-key", "restore_token"));

        ConfigurationSection sec = c.getConfigurationSection("boosters");
        if (sec != null) {
            for (String id : sec.getKeys(false)) {
                Material mat = Material.matchMaterial(sec.getString(id + ".material", "PAPER"));
                String name = translate(sec.getString(id + ".display-name", id));
                List<String> lore = sec.getStringList(id + ".lore").stream().map(BoosterManager::translate).toList();
                int bonus = sec.getInt(id + ".chance-bonus", 0);
                boosters.put(id, new BoosterItem(id, mat, name, lore, bonus));
            }
        }

        Material rMat = Material.matchMaterial(c.getString("restore-token.material", "BOOK"));
        String rName = translate(c.getString("restore-token.display-name", "Restore Token"));
        List<String> rLore = c.getStringList("restore-token.lore").stream().map(BoosterManager::translate).toList();
        restoreToken = new BoosterItem("restore-token", rMat, rName, rLore, 0);
    }

    private static String translate(String s) {
        return ChatColor.translateAlternateColorCodes('&', s == null ? "" : s);
    }

    public ItemStack makeBooster(String id, int amount) {
        BoosterItem bi = boosters.get(id);
        if (bi == null) return null;
        ItemStack is = new ItemStack(bi.material(), Math.max(1, amount));
        ItemMeta meta = is.getItemMeta();
        meta.setDisplayName(bi.displayName());
        meta.setLore(bi.lore());
        meta.getPersistentDataContainer().set(keyBooster, PersistentDataType.INTEGER, bi.bonus());
        is.setItemMeta(meta);
        return is;
    }

    public ItemStack makeRestoreToken(int amount) {
        ItemStack is = new ItemStack(restoreToken.material(), Math.max(1, amount));
        ItemMeta meta = is.getItemMeta();
        meta.setDisplayName(restoreToken.displayName());
        meta.setLore(restoreToken.lore());
        meta.getPersistentDataContainer().set(keyRestore, PersistentDataType.INTEGER, 1);
        is.setItemMeta(meta);
        return is;
    }

    public boolean isRestoreToken(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        Integer v = item.getItemMeta().getPersistentDataContainer().get(keyRestore, PersistentDataType.INTEGER);
        return v != null && v == 1;
    }

    public int getBonus(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return 0;
        Integer v = item.getItemMeta().getPersistentDataContainer().get(keyBooster, PersistentDataType.INTEGER);
        return v == null ? 0 : v;
        }
}
