package fr.nocsy.mcpets.data.inventories;

import fr.nocsy.mcpets.data.Pet;
import fr.nocsy.mcpets.data.config.GlobalConfig;
import fr.nocsy.mcpets.data.sql.Databases;
import kr.gomsv.kokonutCore.api.pet.PetBagService;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * 에고버스: 다른 플러그인(자동 수리 각인)이 펫 가방의 재료를 쓰는 창구. {@link PetBagService} 로 등록한다.
 *
 * <p>복사·소실 방지:
 * <ul>
 *   <li>가방 화면이 보고 있는 것과 같은 {@link Inventory} 객체에서 직접 뺀다. 열린 화면에도 바로 보이고, 닫을 때 옛 내용으로
 *       덮이지 않는다. 등록이 바뀌어 화면이 옛 객체를 보고 있으면(크기 변경 직후 등) 닫을 때 그 내용이 저장되므로 쓰지 않는다.</li>
 *   <li>{@link PetInventory#get} 은 가방을 새로 만들거나 크기를 바꿀 수 있어 쓰지 않고, 이미 등록된 가방만 본다.</li>
 *   <li>접속 직후 불러오는 중이거나 {@code /펫 리로드} 중이면 쓰지 않는다 (불러온 내용이 덮어써 재료가 되살아난다).</li>
 *   <li>쓴 즉시 DB 저장을 맡긴다 (서버가 갑자기 꺼져도 수리한 만큼의 재료가 되살아나지 않게).</li>
 * </ul>
 */
public final class PetBags implements PetBagService {

    @Override
    public int take(final Player owner, final Predicate<ItemStack> wanted, final int amount) {
        if (amount <= 0 || !Bukkit.isPrimaryThread() || !owner.isOnline()) return 0;
        final UUID uuid = owner.getUniqueId();
        if (Databases.isLoading(uuid)) return 0;
        final Map<String, PetInventory> bags = PetInventory.getPetInventories().get(uuid);
        if (bags == null || viewingStaleBag(owner)) return 0;

        int taken = 0;
        for (final Pet pet : List.copyOf(Pet.getActivePetsForOwner(uuid))) {
            if (taken >= amount) break;
            if (!pet.isStillHere()) continue;
            final PetInventory bag = bags.get(pet.getId());
            if (bag == null) continue;
            final int used = takeFrom(bag.getInventory(), wanted, amount - taken);
            if (used == 0) continue;
            taken += used;
        }
        if (taken > 0 && GlobalConfig.getInstance().isDatabaseSupport()) Databases.savePlayerDataAsync(uuid);
        return taken;
    }

    private static int takeFrom(final Inventory bag, final Predicate<ItemStack> wanted, final int amount) {
        final int[] matching = new int[bag.getSize()];
        for (int slot = 0; slot < matching.length; slot++) {
            final ItemStack stack = bag.getItem(slot);
            if (stack != null && !stack.isEmpty() && wanted.test(stack)) matching[slot] = stack.getAmount();
        }
        final int[] plan = BagTaking.plan(matching, amount);
        int taken = 0;
        for (int slot = 0; slot < plan.length; slot++) {
            if (plan[slot] == 0) continue;
            final int left = matching[slot] - plan[slot];
            bag.setItem(slot, left == 0 ? null : bag.getItem(slot).asQuantity(left));
            taken += plan[slot];
        }
        return taken;
    }

    /** 지금 열어 둔 펫 가방 화면이 더는 쓰이지 않는 옛 가방이면 true. */
    private static boolean viewingStaleBag(final Player player) {
        final PetInventory open = PetInventory.of(player.getOpenInventory().getTopInventory());
        return open != null && !open.isRegistered();
    }
}
