package cdab.overenchant.util;

import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.stream.Collectors;

public class ItemBuilder {

    public static ItemStack boosterItem(FileConfiguration c, String type) {
        ItemStack item;
        switch (type.toLowerCase()) {
            case "paper" -> item = new ItemStack(Material.PAPER);
            case "book" -> item = new ItemStack(Material.BOOK);
            case "enchanted_book" -> item = new ItemStack(Material.ENCHANTED_BOOK);
            default -> item = new ItemStack(Material.PAPER);
        }

        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(c.getString("boosters." + type + ".name").replace("&", "§"));
        List<String> lore = c.getStringList("boosters." + type + ".lore").stream()
                .map(s -> s.replace("&", "§")).collect(Collectors.toList());
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    public static ItemStack recoverItem(FileConfiguration c) {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(c.getString("recovery.name").replace("&", "§"));
        List<String> lore = c.getStringList("recovery.lore").stream()
                .map(s -> s.replace("&", "§")).collect(Collectors.toList());
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }
}
