package cdab.overenchant.items;

import org.bukkit.Material;
import java.util.List;

public record BoosterItem(String id, Material material, String displayName, List<String> lore, int bonus) {}
