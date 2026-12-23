package fr.nocsy.mcpets.mythicmobs.mechanics;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

import fr.nocsy.mcpets.MCPets;
import fr.nocsy.mcpets.data.Pet;
import fr.nocsy.mcpets.data.inventories.PetInventory;

import io.lumine.mythic.bukkit.BukkitAdapter;
import io.lumine.mythic.api.skills.SkillResult;
import io.lumine.mythic.api.skills.SkillMetadata;
import io.lumine.mythic.core.skills.SkillMechanic;
import io.lumine.mythic.api.adapters.AbstractEntity;
import io.lumine.mythic.api.skills.ITargetedEntitySkill;
import io.lumine.mythic.core.utils.annotations.MythicMechanic;
import io.lumine.mythic.bukkit.events.MythicMechanicLoadEvent;

@MythicMechanic(
        name = "dropPetInventory"
)
public class DropPetInventoryMechanic extends SkillMechanic implements ITargetedEntitySkill {

    public DropPetInventoryMechanic(MythicMechanicLoadEvent event) {
        super(event.getContainer().getManager(), event.getContainer().getFile());
    }

    @Override
    public SkillResult castAtEntity(SkillMetadata data, AbstractEntity target) {
        AbstractEntity ent = data.getCaster().getEntity();

        Pet pet = Pet.getFromEntity(ent.getBukkitEntity());
        if (pet == null) return SkillResult.CONDITION_FAILED;

        try {
            Location loc = BukkitAdapter.adapt(pet.getActiveMob().getLocation());
            // 에고버스: 비우기와 떨어뜨리기를 같은 틱에 한다 (가방을 열어 둔 사람이 옛 상자에서 꺼내 복사하지 못하게)
            Runnable drop = () -> {
                PetInventory petInventory = PetInventory.get(pet);
                if (petInventory == null) return;
                for (ItemStack item : petInventory.takeAll()) loc.getWorld().dropItemNaturally(loc, item);
            };
            if (Bukkit.isPrimaryThread()) drop.run();
            else Bukkit.getScheduler().runTask(MCPets.getInstance(), drop);
        } catch (Exception ex) {
            MCPets.getLog().log(java.util.logging.Level.SEVERE, "Failed to drop pet inventory", ex);
            return SkillResult.CONDITION_FAILED;
        }

        return SkillResult.SUCCESS;
    }

}
