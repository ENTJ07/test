package cdab.overenchant.logic;

import org.bukkit.Color;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.Location;

/**
 * 강화 성공/실패 시 파티클 및 사운드 효과 관리
 * Paper 1.21.4 호환 버전
 */
public class ParticleEffect {

    public static void success(Player p, FileConfiguration c) {
        World w = p.getWorld();
        Location loc = p.getLocation().add(0, 1.2, 0);
        String particle = c.getString("theme.success-particle", "FIREWORKS_SPARK");
        String sound = c.getString("theme.success-sound", "UI_TOAST_CHALLENGE_COMPLETE");

        try {
            w.spawnParticle(Particle.valueOf(particle), loc, 60, 0.3, 0.6, 0.3, 0.1);
        } catch (Exception ignored) {}

        try {
            p.playSound(loc, Sound.valueOf(sound), 1f, 1f);
        } catch (Exception ignored) {}
    }

    public static void fail(Player p, FileConfiguration c) {
        World w = p.getWorld();
        Location loc = p.getLocation().add(0, 1.2, 0);
        String particle = c.getString("theme.fail-particle", "DUST"); // ✅ REDSTONE → DUST
        String sound = c.getString("theme.fail-sound", "BLOCK_ANVIL_LAND");

        try {
            w.spawnParticle(
                    Particle.DUST, // ✅ 최신 이름
                    loc,
                    50,
                    0.25, 0.6, 0.25,
                    0,
                    new Particle.DustOptions(Color.RED, 1.5f)
            );
        } catch (Exception ignored) {}

        try {
            p.playSound(loc, Sound.valueOf(sound), 1f, 0.9f);
        } catch (Exception ignored) {}
    }
}
