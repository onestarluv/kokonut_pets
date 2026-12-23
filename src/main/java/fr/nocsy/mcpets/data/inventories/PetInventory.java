package fr.nocsy.mcpets.data.inventories;

import fr.nocsy.mcpets.MCPets;
import fr.nocsy.mcpets.data.Pet;
import fr.nocsy.mcpets.data.config.FormatArg;
import fr.nocsy.mcpets.data.config.GlobalConfig;
import fr.nocsy.mcpets.data.config.Language;
import fr.nocsy.mcpets.data.sql.Databases;
import fr.nocsy.mcpets.data.sql.PlayerData;
import fr.nocsy.mcpets.data.sql.PlayerDataNoDatabase;
import fr.nocsy.mcpets.utils.BukkitSerialization;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Level;
import java.util.UUID;

public class PetInventory {

    @Getter
    private static HashMap<UUID, HashMap<String, PetInventory>> petInventories = new HashMap<>();

    @Getter
    private Inventory inventory;

    private final Pet pet;
    private final UUID owner;

    /**
     * Constructor
     * Inventory can either be forced or created automatically using null
     */
    private PetInventory(Pet pet, @Nullable Inventory premadeInventory, UUID owner) {
        if (pet == null)
            throw new NullPointerException("Pet can not be null.");
        this.pet = pet;
        this.pet.setOwner(owner);
        this.owner = owner;

        String title = Language.PET_INVENTORY_TITLE.getMessageFormatted(new FormatArg("%pet%", net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText().serialize(pet.getIcon().getItemMeta().displayName())));

        final int size = premadeInventory == null ? pet.getInventorySize()
                : BagSize.fit(pet.getInventorySize(), premadeInventory.getSize(), usedSlots(premadeInventory));
        final PetInventoryHolder holder = new PetInventoryHolder(size, title, PetInventoryHolder.Type.PET_INVENTORY_MENU);
        holder.setBag(this);
        this.inventory = holder.getInventory();
        if (premadeInventory != null) {
            if (premadeInventory.getContents().length <= inventory.getContents().length)
                inventory.setContents(premadeInventory.getContents());
            else {
                for(ItemStack it : premadeInventory.getContents()) {
                    if (it != null)
                        inventory.addItem(it);
                }
            }
        }

        HashMap<String, PetInventory> builtIn = petInventories.get(pet.getOwner());
        if (builtIn == null) {
            HashMap<String, PetInventory> map = new HashMap<>();
            map.put(pet.getId(), this);
            petInventories.put(pet.getOwner(), map);
        }
        else {
            builtIn.put(pet.getId(), this);
            petInventories.put(pet.getOwner(), builtIn);
        }
    }

    public static void removePlayer(UUID owner) {
        petInventories.remove(owner);
    }

    public static PetInventory get(UUID owner, String petId) {
        Pet pet = Pet.getFromId(petId);
        if (pet == null)
            return null;
        pet.setOwner(owner);
        return get(pet);
    }

    /**
     * Get the corresponding pet inventory of the said pet
     * null if the pet has no owner
     */
    public static PetInventory get(Pet pet) {
        if (pet.getOwner() == null)
            return null;
        // 에고버스: 불러오는 중에 연 가방은 곧 DB 내용으로 바뀌므로 주지 않는다 (넣은 아이템이 사라진다).
        if (Databases.isLoading(pet.getOwner()))
            return null;
        if (pet.getInventorySize() <= 0)
            return null;
        HashMap<String, PetInventory> registeredMap = petInventories.get(pet.getOwner());
        if (registeredMap != null
                && registeredMap.get(pet.getId()) != null
                && fits(registeredMap.get(pet.getId()).getInventory(), pet.getInventorySize())) {
            return registeredMap.get(pet.getId());
        }

        Inventory inv = null;
        if (registeredMap != null && registeredMap.get(pet.getId()) != null) {
            inv = registeredMap.get(pet.getId()).getInventory();
            // 에고버스: 크기를 바꾸면 새 객체가 된다. 보고 있던 화면은 옛 객체라 먼저 닫는다.
            closeViewers(inv);
        }
        return new PetInventory(pet, inv, pet.getOwner());
    }

    private static int usedSlots(final Inventory inventory) {
        int used = 0;
        for (final ItemStack it : inventory.getContents()) if (it != null && !it.isEmpty()) used++;
        return used;
    }

    private static boolean fits(final Inventory inventory, final int petSize) {
        return inventory.getSize() == BagSize.fit(petSize, inventory.getSize(), usedSlots(inventory));
    }

    /** 이 상자 화면이 펫 가방이면 그 가방, 아니면 null. */
    public static PetInventory of(final Inventory top) {
        return top.getHolder(false) instanceof final PetInventoryHolder holder ? holder.getBag() : null;
    }

    /** 지금도 주인의 가방으로 쓰이는 객체인지 (다시 불러오면 새 객체로 바뀐다). */
    public boolean isRegistered() {
        final HashMap<String, PetInventory> map = petInventories.get(owner);
        return map != null && map.get(pet.getId()) == this;
    }

    private static void closeViewers(final Inventory inventory) {
        for (final HumanEntity viewer : List.copyOf(inventory.getViewers())) viewer.closeInventory();
    }

    /** 이 플레이어의 가방을 보고 있는 모든 화면을 닫는다 (퇴장 저장 전, 관리자가 보고 있을 수 있다). */
    public static void closeViewers(final UUID owner) {
        final HashMap<String, PetInventory> map = petInventories.get(owner);
        if (map != null) for (final PetInventory bag : List.copyOf(map.values())) closeViewers(bag.getInventory());
    }

    /** 열려 있는 모든 펫 가방 화면을 닫는다 (/펫 리로드: 가방 객체가 모두 새로 만들어진다). */
    public static void closeAllViewers() {
        for (final Player p : Bukkit.getOnlinePlayers()) {
            if (of(p.getOpenInventory().getTopInventory()) != null) p.closeInventory();
        }
    }

    /**
     * 내용을 모두 {@code target} 으로 옮기고 이 가방을 비운다 (진화). 칸이 그대로 맞으면 자리도 유지하고, 다 들어가지 않으면
     * 주인 인벤토리로, 그것도 안 되면 발밑에 떨어뜨린다.
     */
    public void moveTo(final PetInventory target, final Player player) {
        if (target == this || target.inventory == inventory) return;
        closeViewers(inventory);
        final ItemStack[] items = inventory.getContents();
        inventory.clear();
        final boolean keepSlots = usedSlots(target.inventory) == 0 && target.inventory.getSize() >= items.length;
        for (int slot = 0; slot < items.length; slot++) {
            final ItemStack it = items[slot];
            if (it == null || it.isEmpty()) continue;
            if (keepSlots) {
                target.inventory.setItem(slot, it);
                continue;
            }
            for (final ItemStack rest : target.inventory.addItem(it).values()) {
                for (final ItemStack drop : player.getInventory().addItem(rest).values()) {
                    player.getWorld().dropItem(player.getLocation(), drop);
                }
            }
        }
        remember();
        target.remember();
    }

    /** 비우고 들어 있던 아이템을 돌려준다. */
    public List<ItemStack> takeAll() {
        final List<ItemStack> items = new java.util.ArrayList<>();
        for (final ItemStack it : inventory.getContents()) if (it != null && !it.isEmpty()) items.add(it);
        inventory.clear();
        remember();
        return items;
    }

    private void remember() {
        PlayerData.get(owner).setPetInventory(this);
    }

    /**
     * Unserialize the pet inventory from the DB
     * associate it to the said owner
     */
    public static PetInventory unserialize(String serialized, @NotNull UUID owner) {
        String[] data = serialized.split(";");
        if (data.length != 2)
            throw new IllegalArgumentException("Serialized doesn't match the data format : " + serialized);
        String petId = data[0];

        Pet pet = Pet.getFromId(petId);
        if (pet == null)
            return null;

        // 에고버스: 크기는 주인의 펫 레벨로 정해지므로 주인을 먼저 넣는다 (아니면 1레벨 크기로 잘린다).
        pet.setOwner(owner);
        if (pet.getInventorySize() <= 0)
            return null;

        String serializedInventory = data[1];
        try {
            Inventory inventory = unserializeInventory(serializedInventory);
            return new PetInventory(pet, inventory, owner);
        }
        catch(IOException ex) {
            return null;
        }
    }

    /**
     * Serialize the pet inventory formatted for the DB
     */
    public String serialize() {
        return serializeInventory();
    }

    /**
     * Open the inventory to the said player
     */
    public void open(Player p) {
        new BukkitRunnable() {
            @Override
            public void run() {
                // 그 사이 주인이 나갔거나 다시 불러왔으면 옛 객체라 열지 않는다
                if (p.isOnline() && isRegistered()) p.openInventory(inventory);
            }
        }.runTaskLater(MCPets.getInstance(), 2L);
    }

    /**
     * 가방 화면이 닫힐 때: 가방 주인의 데이터로 저장한다.
     */
    public void close() {
        if (!isRegistered()) {
            MCPets.getLog().log(Level.WARNING, "이미 바뀐 펫 가방 화면이라 저장하지 않았습니다: " + owner + " / " + pet.getId());
            return;
        }
        remember();
        // 에고버스: DB 는 이 플레이어 한 줄만 저장 (원본은 테이블 전체를 지우고 다시 썼다)
        if (GlobalConfig.getInstance().isDatabaseSupport()) {
            PlayerData.get(owner).save();
            return;
        }
        if (!MCPets.getInstance().isEnabled()) return;
        new BukkitRunnable() {
            @Override
            public void run() {
                PlayerDataNoDatabase.get(owner).save();
            }
        }.runTaskAsynchronously(MCPets.getInstance());
    }

    /**
     * Serialize the inventory only
     */
    private String serializeInventory() {
        return BukkitSerialization.toBase64(this.inventory);
    }

    /**
     * Unserialize the inventory only
     */
    private static Inventory unserializeInventory(String serialized) throws IOException {
        return BukkitSerialization.fromBase64(serialized);
    }

    /**
     * Get the pet ID
     */
    public String getPetId() {
        return pet.getId();
    }
}
