package fr.nocsy.mcpets.commands.mcpets;

import fr.nocsy.mcpets.data.Pet;
import fr.nocsy.mcpets.data.config.Language;
import fr.nocsy.mcpets.data.livingpets.PetLevel;
import fr.nocsy.mcpets.data.livingpets.PetStats;
import fr.nocsy.mcpets.data.sql.Databases;
import fr.nocsy.mcpets.utils.Chat;
import kr.gomsv.kokonutCore.api.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** 에고버스: /펫 경험치·/펫 레벨 이 바꿀 플레이어의 펫 통계. */
record PetStatsTarget(Player player, PetStats stats) {

    /** 없거나 바꿀 수 없으면 이유를 알리고 null. */
    static PetStatsTarget find(CommandSender sender, String playerName, String petId) {
        Player player = Bukkit.getPlayerExact(playerName);
        if (player == null) {
            Language.PLAYER_NOT_CONNECTED.sendMessage(sender);
            return null;
        }
        Pet pet = Pet.getFromId(petId);
        if (pet == null) {
            Chat.send(sender, Language.PLAYER_OR_PET_DOESNT_EXIST.getComponent());
            return null;
        }
        if (pet.getPetLevels() == null || pet.getPetLevels().isEmpty()) {
            MessageUtil.send(sender, "레벨이 없는 펫입니다.");
            return null;
        }
        if (!pet.has(player)) {
            MessageUtil.send(sender, player.getName() + "님이 가지고 있지 않은 펫입니다.");
            return null;
        }
        if (!Databases.isWritable(player.getUniqueId())) {
            MessageUtil.send(sender, "펫 데이터를 불러오는 중입니다. 잠시 뒤 다시 입력해 주세요.");
            return null;
        }

        // 소환 중이면 그 개체의 통계를 바꿔야 체력·피해량에 바로 반영된다
        Pet active = Pet.getActivePetsForOwner(player.getUniqueId()).stream()
                .filter(p -> p.getId().equals(petId)).findFirst().orElse(null);
        PetStats stats = active != null ? active.getPetStats() : null;
        if (stats == null) stats = PetStats.get(petId, player.getUniqueId());
        if (stats == null) {
            pet.setOwner(player.getUniqueId());
            PetLevel first = pet.getPetLevels().getFirst();
            stats = new PetStats(pet, 0, first.getMaxHealth(), first);
        }
        if (active != null) {
            stats.setPet(active);
            active.setPetStats(stats);
        }
        PetStats.register(stats);
        return new PetStatsTarget(player, stats);
    }

    /** 저장하고 바뀐 결과를 알린다. */
    void finish(CommandSender sender) {
        stats.save();
        MessageUtil.send(sender, player.getName() + "님의 " + stats.getPet().getId() + ": " + stats.getCurrentLevelIndex()
                + "레벨, 경험치 " + (long) stats.getExperience());
    }
}
