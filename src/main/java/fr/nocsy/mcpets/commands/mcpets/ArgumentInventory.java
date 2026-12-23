package fr.nocsy.mcpets.commands.mcpets;

import fr.nocsy.mcpets.PPermission;
import fr.nocsy.mcpets.commands.AArgument;
import fr.nocsy.mcpets.data.Pet;
import fr.nocsy.mcpets.data.config.Language;
import fr.nocsy.mcpets.data.inventories.PetInventory;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ArgumentInventory extends AArgument {

    public ArgumentInventory(CommandSender sender, String[] args) {
        super("inventory", new int[]{3}, sender, args, "/펫 가방 <플레이어> <펫ID>");
    }

    @Override
    public boolean additionalConditions() {
        return sender instanceof Player && sender.hasPermission(PPermission.ADMIN.getPermission());
    }

    @Override
    public void commandEffect() {
        String playerName = args[1];
        String petId = args[2];
        Pet pet = Pet.getFromId(petId);

        if (pet == null) {
            Language.PET_DOESNT_EXIST.sendMessage(sender);
            return;
        }

        // 에고버스: 이 서버에 접속 중인 플레이어만. 접속하지 않은 사람의 가방은 다른 서버에서 바뀌었을 수 있고 저장할 수도 없다.
        Player playerToOpen = Bukkit.getPlayerExact(playerName);
        if (playerToOpen == null) {
            kr.gomsv.kokonutCore.api.util.MessageUtil.send(sender, "이 서버에 접속 중인 플레이어의 가방만 열 수 있습니다.");
            return;
        }

        PetInventory inventory = PetInventory.get(playerToOpen.getUniqueId(), petId);

        if (inventory == null) {
            Language.PET_INVENTORY_COULDNOT_OPEN.sendMessage(sender);
            return;
        }

        inventory.open((Player)sender);
    }
}
