package fr.nocsy.mcpets.commands.mcpets;

import fr.nocsy.mcpets.PPermission;
import fr.nocsy.mcpets.commands.AArgument;
import fr.nocsy.mcpets.data.livingpets.PetLevel;
import kr.gomsv.kokonutCore.api.util.MessageUtil;
import org.bukkit.command.CommandSender;

import java.util.List;

/** 에고버스: 펫을 그 레벨이 시작되는 경험치로 바꾼다 (알림 없음). */
public class ArgumentLevel extends AArgument {

    public ArgumentLevel(CommandSender sender, String[] args) {
        super("level", new int[]{4}, sender, args, "/펫 레벨 <플레이어> <펫ID> <레벨>");
    }

    @Override
    public boolean additionalConditions() {
        return sender.hasPermission(PPermission.ADMIN.getPermission());
    }

    @Override
    public void commandEffect() {
        PetStatsTarget target = PetStatsTarget.find(sender, args[1], args[2]);
        if (target == null) return;

        List<PetLevel> levels = target.stats().getPet().getPetLevels();
        int level;
        try {
            level = Integer.parseInt(args[3]);
        } catch (NumberFormatException notNumber) {
            level = 0;
        }
        if (level < 1 || level > levels.size()) {
            MessageUtil.send(sender, "레벨은 1~" + levels.size() + " 사이로 입력해 주세요.");
            return;
        }
        target.stats().setExperience(levels.get(level - 1).getExpThreshold());
        target.finish(sender);
    }
}
