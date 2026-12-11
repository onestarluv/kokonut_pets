package fr.nocsy.mcpets.utils;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.config.WorldConfiguration;
import io.lumine.mythic.api.exceptions.InvalidMobTypeException;
import fr.nocsy.mcpets.data.config.GlobalConfig;
import org.bukkit.Location;
import org.bukkit.entity.Entity;


/**
 * 에고버스: mob-spawning deny 구역에서도 펫·탈것이 소환되게 한다.
 *
 * <p>MythicMobs는 몹을 만들기 전에 WorldGuard 월드 설정 {@code block-plugin-spawning}이 켜져 있으면
 * 그 위치의 {@code mob-spawning} 플래그를 직접 보고, deny면 엔티티를 만들지 않는다
 * ({@code MobType.spawn} → {@code WorldGuardSupport.getLocationAllowsMobSpawning}).
 * Kokonut_Guard도 같은 설정으로 CUSTOM 스폰을 취소한다.
 * 그래서 펫을 소환하는 동안에만 그 월드의 {@code blockPluginSpawning}을 끄고, 끝나면 원래 값으로 되돌린다.
 * 소환은 메인 스레드에서 동기로 끝나므로 다른 스폰에는 영향이 없다.</p>
 */
public final class PetSpawnAllowance {

    private PetSpawnAllowance() {
    }

    @FunctionalInterface
    public interface Spawner {
        Entity spawn() throws InvalidMobTypeException;
    }

    public static Entity spawn(final Location loc, final Spawner spawner) throws InvalidMobTypeException {
        if (loc == null || loc.getWorld() == null || !GlobalConfig.getInstance().isWorldGuardSupport()) {
            return spawner.spawn();
        }
        return Guarded.spawn(loc, spawner);
    }

    /** WorldGuard 클래스는 이 안에서만 참조한다(WorldGuard가 없을 때 클래스 로딩 오류 방지). */
    private static final class Guarded {
        static Entity spawn(final Location loc, final Spawner spawner) throws InvalidMobTypeException {
            final WorldConfiguration wcfg = WorldGuard.getInstance().getPlatform()
                    .getGlobalStateManager().get(BukkitAdapter.adapt(loc.getWorld()));
            final boolean previous = wcfg.blockPluginSpawning;
            wcfg.blockPluginSpawning = false;
            try {
                return spawner.spawn();
            } finally {
                wcfg.blockPluginSpawning = previous;
            }
        }
    }
}
