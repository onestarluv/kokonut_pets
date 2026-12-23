package fr.nocsy.mcpets.data.inventories;

import lombok.Getter;

import org.jetbrains.annotations.NotNull;

import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.InventoryHolder;

import fr.nocsy.mcpets.utils.Utils;

public class PetInventoryHolder implements InventoryHolder {
    private final Inventory inventory;
    @Getter
    private final Type type;
    /** 에고버스: 펫 가방 화면이면 그 가방 (누가 열었는지와 상관없이 주인을 안다). */
    @Getter
    @lombok.Setter
    private PetInventory bag;

    public PetInventoryHolder(final int size, @NotNull final Type type) {
        this.inventory = Bukkit.createInventory(this, size);
        this.type = type;
    }

    public PetInventoryHolder(final int size, @NotNull final String title, @NotNull final Type type) {
        this.inventory = Bukkit.createInventory(this, size, Utils.toComponent(title));
        this.type = type;
    }

    public PetInventoryHolder(final InventoryType inventoryType, @NotNull final String title, @NotNull final Type type) {
        this.inventory = Bukkit.createInventory(this, inventoryType, Utils.toComponent(title));
        this.type = type;
    }

    @NotNull
    @Override
    public Inventory getInventory() {
        return this.inventory;
    }

    public enum Type {
        CATEGORIES_MENU,
        CATEGORY_MENU,
        EDITOR_MENU,
        MOUNT_MENU,
        MOUNT_INTERACTION_MENU,
        PET_INTERACTION_MENU,
        PET_INVENTORY_MENU,
        PET_MENU,
        PET_SKINS_MENU,
    }
}
