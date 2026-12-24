package net.donila.friend.talk;

import net.donila.friend.platform.Platform;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import java.util.Locale;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mind.Settings;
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
                        .then(Commands.literal("ask")
                            .then(Commands.argument("message", StringArgumentType.greedyString())
                                .executes(TalkCommand::ask)))
                        .then(Commands.literal("reload").executes(TalkCommand::reload))
                        .then(Commands.literal("talk").executes(TalkCommand::test))
                )
            );
    }

    private static int ask(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayerOrException();
        String message = StringArgumentType.getString(context, "message").strip();
        if (message.isEmpty()) {
            player.sendSystemMessage(Component.literal("(пустой вопрос)").withStyle(ChatFormatting.GRAY));
            return 0;
        }
        return BoryaChat.ask(player, message) ? 1 : 0;
    }

    private static int reload(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        Settings.reload();
        Lines.load();
        source.sendSystemMessage(Component.literal(
            "MCFriend: настройки и реплики перечитаны (" + Lines.beast().size() + " наборов). "
                + "Промпт характера читается из config/mcfriend/borya-persona-ru.txt / borya-persona-en.txt при каждом запросе."
        ).withStyle(ChatFormatting.GRAY));
        return 1;
    }

    private static int answer(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayerOrException();
        Talk.Reply reply = Talk.answer(LongArgumentType.getLong(context, "line"), IntegerArgumentType.getInteger(context, "index"), player);
        player.sendSystemMessage(Component.literal(reply.taken() ? "→ " + PlayerLanguage.tr(player, reply.text()) : "(" + PlayerLanguage.tr(player, reply.text()) + ")").withStyle(ChatFormatting.GRAY));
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
            player.sendSystemMessage(Component.literal("(" + PlayerLanguage.tr(player, "Бори рядом нет") + ")").withStyle(ChatFormatting.GRAY));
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
            line.then = answer -> player.sendSystemMessage(Component.literal(String.format(Locale.ROOT, PlayerLanguage.tr(player, "<%s> понял: «%s»"), speaker.getName().getString(), PlayerLanguage.tr(player, answer))));
            return 1;
        }
    }
}
