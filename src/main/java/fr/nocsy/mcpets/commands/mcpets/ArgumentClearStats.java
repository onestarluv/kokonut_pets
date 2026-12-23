package fr.nocsy.mcpets.commands.mcpets;

import fr.nocsy.mcpets.PPermission;
import fr.nocsy.mcpets.commands.AArgument;
import fr.nocsy.mcpets.data.Pet;
import fr.nocsy.mcpets.data.config.FormatArg;
import fr.nocsy.mcpets.data.config.Language;
import fr.nocsy.mcpets.data.livingpets.PetStats;
import fr.nocsy.mcpets.data.sql.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;

public class ArgumentClearStats extends AArgument {

    public ArgumentClearStats(CommandSender sender, String[] args) {
        super("clearStats", new int[]{3, 2}, sender, args, "/펫 통계초기화 <플레이어|펫ID> [펫ID]");
    }

    @Override
    public boolean additionalConditions() {
        return sender.hasPermission(PPermission.ADMIN.getPermission());
    }

    /** 에고버스: 이 서버가 데이터를 쥔 플레이어만 바꿀 수 있다 (아니면 빈 데이터로 덮거나 다른 서버의 저장에 묻힌다). */
    private boolean notWritable(OfflinePlayer player) {
        if (fr.nocsy.mcpets.data.sql.Databases.isWritable(player.getUniqueId())) return false;
        kr.gomsv.kokonutCore.api.util.MessageUtil.send(sender, "이 서버에 접속 중인 플레이어의 통계만 초기화할 수 있습니다.");
        return true;
    }

    @Override
    public void commandEffect() {
        if (args.length == 2) {
            // Either it's a player clear
            String playerName = args[1];
            OfflinePlayer player = Bukkit.getOfflinePlayer(playerName);
            if (player != null || !player.hasPlayedBefore()) {
                if (notWritable(player)) return;
                PlayerData pd = PlayerData.get(player.getUniqueId());

                PetStats.remove(player.getUniqueId());
                Language.STATS_CLEARED.sendMessage(sender);
                pd.save();
            }
            else {
                // Or it's a pet clear
                String petId = args[1];
                Pet pet = Pet.getFromId(petId);
                if (pet != null) {
                    PetStats.remove(petId);
                    Language.STATS_CLEARED_FOR_PET.sendMessageFormatted(sender, new FormatArg("%petId%", petId));
                    PlayerData.saveDB();
                    return;
                }

                // In that case it's not a pet clear so he probably failed to give a player name
                fr.nocsy.mcpets.utils.Chat.send(sender, Language.PLAYER_OR_PET_DOESNT_EXIST.getComponent());
            }
        }
        else if (args.length == 3) {
            String petId = args[2];
            Pet pet = Pet.getFromId(petId);

            if (pet != null) {
                String playerName = args[1];
                OfflinePlayer player = Bukkit.getOfflinePlayer(playerName);

                if (player != null || !player.hasPlayedBefore()) {
                    if (notWritable(player)) return;
                    PlayerData pd = PlayerData.get(player.getUniqueId()); // Start by loading the player data
                    PetStats.remove(petId, player.getUniqueId());
                    Language.STATS_CLEARED_FOR_PET_FOR_PLAYER.sendMessageFormatted(sender, new FormatArg("%petId%", petId),
                            new FormatArg("%player%", playerName));
                    pd.save();
                    return;
                }
            }

            fr.nocsy.mcpets.utils.Chat.send(sender, Language.PLAYER_OR_PET_DOESNT_EXIST.getComponent());
        }
    }
}
