package fr.nocsy.mcpets.commands.mcpets;

import fr.nocsy.mcpets.PPermission;
import fr.nocsy.mcpets.commands.AArgument;
import kr.gomsv.kokonutCore.api.util.MessageUtil;
import org.bukkit.command.CommandSender;

/** 에고버스: 펫 경험치를 정하거나(알림 없음, 내리기 가능) 더한다(평소처럼 레벨업). */
public class ArgumentExperience extends AArgument {

    public ArgumentExperience(CommandSender sender, String[] args) {
        super("experience", new int[]{5}, sender, args, "/펫 경험치 <설정|추가> <플레이어> <펫ID> <값>");
    }

    @Override
    public boolean additionalConditions() {
        return sender.hasPermission(PPermission.ADMIN.getPermission());
    }

    @Override
    public void commandEffect() {
        boolean add = args[1].equalsIgnoreCase("add");
        if (!add && !args[1].equalsIgnoreCase("set")) {
            MessageUtil.send(sender, "사용법: " + usage);
            return;
        }
        int value;
        try {
            value = Integer.parseInt(args[4]);
        } catch (NumberFormatException notNumber) {
            value = -1;
        }
        if (value < 0 || add && value == 0) {
            MessageUtil.send(sender, add ? "값은 1 이상의 정수로 입력해 주세요." : "값은 0 이상의 정수로 입력해 주세요.");
            return;
        }

        PetStatsTarget target = PetStatsTarget.find(sender, args[2], args[3]);
        if (target == null) return;
        if (!add) target.stats().setExperience(value);
        else if (!target.stats().addExperience(value)) {
            MessageUtil.send(sender, "경험치를 더하지 못했습니다. 이미 최고 레벨인지 확인해 주세요.");
            return;
        }
        target.finish(sender);
    }
}
