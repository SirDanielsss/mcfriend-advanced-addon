package net.donila.friend.debug;

import net.donila.friend.talk.PlayerLanguage;
import net.donila.friend.platform.Platform;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.donila.friend.skills.BoryaSkills;
import net.donila.friend.skills.BranchPoints;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.skills.SkillTiers;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public final class SkillsCommand {
    private SkillsCommand() {
    }

    public static void register() {
        Platform.get().events().registerCommands(
                (dispatcher, registry, environment) -> dispatcher.register(
                    (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("skills")
                                    .requires(who2 -> who2.hasPermission(2)))
                                .then(
                                    ((LiteralArgumentBuilder)Commands.literal("level").executes(c -> levelN((CommandSourceStack)c.getSource(), 1)))
                                        .then(
                                            Commands.argument("amount", IntegerArgumentType.integer(1, 100))
                                                .executes(c -> levelN((CommandSourceStack)c.getSource(), IntegerArgumentType.getInteger(c, "amount")))
                                        )
                                ))
                            .then(Commands.literal("reset").executes(c -> {
                                FightProgress.reset();
                                return say2((CommandSourceStack)c.getSource());
                            })))
                        .then(
                            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("mine")
                                        .then(
                                            ((LiteralArgumentBuilder)Commands.literal("level")
                                                    .executes(c -> levelNMine((CommandSourceStack)c.getSource(), 1)))
                                                .then(
                                                    Commands.argument("amount", IntegerArgumentType.integer(1, 100))
                                                        .executes(
                                                            c -> levelNMine((CommandSourceStack)c.getSource(), IntegerArgumentType.getInteger(c, "amount"))
                                                        )
                                                )
                                        ))
                                    .then(
                                        Commands.literal("xp")
                                            .then(Commands.argument("amount", IntegerArgumentType.integer(1, 100000)).executes(c -> {
                                                MineProgress.addExperience(IntegerArgumentType.getInteger(c, "amount"));
                                                return sayMine((CommandSourceStack)c.getSource());
                                            }))
                                    ))
                                .then(Commands.literal("reset").executes(c -> {
                                    MineProgress.reset();
                                    return sayMine((CommandSourceStack)c.getSource());
                                }))
                        )
                        .then(branchCommand("gardening", OpenSkills.GARDEN, BoryaSkills.BED))
                        .then(branchCommand("husbandry", OpenSkills.HERD, BoryaSkills.BEAST))
                )
            );
    }

    private static LiteralArgumentBuilder<CommandSourceStack> branchCommand(String name, String branch, String boryaNode) {
        return Commands.literal(name)
            .then(
                Commands.literal("point")
                    .executes(c -> pointsBranch(c.getSource(), branch, boryaNode, 1))
                    .then(
                        Commands.argument("amount", IntegerArgumentType.integer(1, 5))
                            .executes(c -> pointsBranch(c.getSource(), branch, boryaNode, IntegerArgumentType.getInteger(c, "amount")))
                    )
            )
            .then(
                Commands.literal("tier")
                    .then(
                        Commands.argument("amount", IntegerArgumentType.integer(0, 5))
                            .executes(c -> tierBranch(c.getSource(), branch, boryaNode, IntegerArgumentType.getInteger(c, "amount")))
                    )
            )
            .then(Commands.literal("unlock").executes(c -> {
                OpenSkills.opens2(OpenSkills.BORYA, boryaNode);
                return sayBranch(c.getSource(), branch);
            }))
            .then(Commands.literal("reset").executes(c -> {
                BranchPoints.reset(branch);
                return sayBranch(c.getSource(), branch);
            }));
    }

    private static int pointsBranch(CommandSourceStack fromWhere, String branch, String boryaNode, int howMany) {
        OpenSkills.opens2(OpenSkills.BORYA, boryaNode);
        BranchPoints.plusPoints(branch, howMany);
        return sayBranch(fromWhere, branch);
    }

    private static int tierBranch(CommandSourceStack fromWhere, String branch, String boryaNode, int howMany) {
        if (howMany > 0) {
            OpenSkills.opens2(OpenSkills.BORYA, boryaNode);
        }
        BranchPoints.setDownTier(branch, howMany);
        return sayBranch(fromWhere, branch);
    }

    private static int sayBranch(CommandSourceStack fromWhere, String branch) {
        String name = OpenSkills.GARDEN.equals(branch) ? tr(fromWhere, "Садовничество: ") : tr(fromWhere, "Животноводство: ");
        fromWhere.sendSuccess(
            () -> Component.literal(
                name
                    + tr(fromWhere, "ступень ")
                    + SkillTiers.tier(branch)
                    + tr(fromWhere, ", очков ")
                    + BranchPoints.points(branch)
                    + tr(fromWhere, ", заработано ")
                    + BranchPoints.earned(branch)
            ),
            false
        );
        return 1;
    }

    private static int levelN(CommandSourceStack fromWhere, int howMany) {
        for (int i = 0; i < howMany; i++) {
            FightProgress.plusLevelN();
        }

        return say2(fromWhere);
    }

    private static int say2(CommandSourceStack fromWhere) {
        fromWhere.sendSuccess(() -> Component.literal(tr(fromWhere, "Бой: уровень ") + FightProgress.levelN() + tr(fromWhere, ", очков ") + FightProgress.points()), false);
        return 1;
    }

    private static int levelNMine(CommandSourceStack fromWhere, int howMany) {
        for (int i = 0; i < howMany; i++) {
            MineProgress.plusLevelN();
        }

        return sayMine(fromWhere);
    }

    private static int sayMine(CommandSourceStack fromWhere) {
        fromWhere.sendSuccess(
            () -> Component.literal(
                tr(fromWhere, "Шахта: уровень ")
                    + MineProgress.levelN()
                    + tr(fromWhere, ", очков ")
                    + MineProgress.points()
                    + tr(fromWhere, ", опыт ")
                    + MineProgress.experience()
                    + tr(fromWhere, " из ")
                    + MineProgress.needExperience()
            ),
            false
        );
        return 1;
    }

    /** Ответ команды на языке того, кто её вызвал; из консоли — русский. */
    private static String tr(CommandSourceStack fromWhere, String russian) {
        return PlayerLanguage.tr(fromWhere.getPlayer(), russian);
    }
}
