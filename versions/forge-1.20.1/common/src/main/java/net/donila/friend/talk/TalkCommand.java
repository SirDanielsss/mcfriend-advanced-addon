package net.donila.friend.talk;

import net.donila.friend.platform.Platform;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class TalkCommand {
    private static final double NEAR = 32.0;

    private TalkCommand() {
    }

    public static void register() {
        Platform.get().events().registerCommands(
                (dispatcher, registry, environment) -> dispatcher.register(
                    (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("mcfriend")
                            .then(
                                Commands.literal("answer")
                                    .then(
                                        Commands.argument("line", LongArgumentType.longArg(1L))
                                            .then(Commands.argument("index", IntegerArgumentType.integer(-1)).executes(TalkCommand::answer))
                                    )
                            ))
                        .then(Commands.literal("talk").executes(TalkCommand::test))
                )
            );
    }

    private static int answer(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayerOrException();
        Talk.Reply reply = Talk.answer(LongArgumentType.getLong(context, "line"), IntegerArgumentType.getInteger(context, "index"), player);
        player.sendSystemMessage(Component.literal(reply.taken() ? "→ " + reply.text() : "(" + reply.text() + ")").withStyle(ChatFormatting.GRAY));
        return reply.taken() ? 1 : 0;
    }

    private static int test(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayerOrException();
        BoryaEntity who = null;
        double best = 1024.0;

        for (BoryaEntity one : player.serverLevel().getEntitiesOfClass(BoryaEntity.class, player.getBoundingBox().inflate(32.0))) {
            double distance = one.distanceToSqr(player);
            if (distance < best) {
                best = distance;
                who = one;
            }
        }

        if (who == null) {
            player.sendSystemMessage(Component.literal("(Бори рядом нет)").withStyle(ChatFormatting.GRAY));
            return 0;
        } else {
            BoryaEntity speaker = who;
            Talk.Line line = Talk.begin(
                speaker,
                player,
                "проверка",
                "Проверка разговора. Выбери ответ или промолчи.",
                List.of("да", "нет", "не знаю"),
                true,
                20,
                speaker.switched("говорить через ЛЛМ"),
                null
            );
            line.then = answer -> player.sendSystemMessage(Component.literal("<" + speaker.getName().getString() + "> понял: «" + answer + "»"));
            return 1;
        }
    }
}
