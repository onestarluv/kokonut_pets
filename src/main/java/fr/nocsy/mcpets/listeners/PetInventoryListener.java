package fr.nocsy.mcpets.listeners;

import fr.nocsy.mcpets.data.inventories.PetInventory;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;

public class PetInventoryListener implements Listener {

    /** 에고버스: 연 사람이 아니라 화면에 떠 있던 가방의 주인에게 저장한다 (관리자가 남의 가방을 볼 수 있다). */
    @EventHandler
    public void inventory(InventoryCloseEvent e) {
        PetInventory petInventory = PetInventory.of(e.getView().getTopInventory());
        if (petInventory != null) petInventory.close();
    }
}
