/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.talk;
import net.donila.friend.platform.Platform;
import net.minecraft.text.LiteralText;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import java.util.Locale;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Talk;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class TalkCommand {
    private static final double NEAR = 32.0;

    private TalkCommand() {
    }

    public static void register() {
        Platform.get().events().registerCommands((dispatcher, registry, environment) -> dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)CommandManager.literal((String)"mcfriend").then(CommandManager.literal((String)"answer").then(CommandManager.argument((String)"line", (ArgumentType)LongArgumentType.longArg((long)1L)).then(CommandManager.argument((String)"index", (ArgumentType)IntegerArgumentType.integer((int)-1)).executes(TalkCommand::answer))))).then(CommandManager.literal((String)"talk").executes(TalkCommand::test))));
    }

    private static int answer(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = ((ServerCommandSource)context.getSource()).getPlayer();
        Talk.Reply reply = Talk.answer(LongArgumentType.getLong(context, (String)"line"), IntegerArgumentType.getInteger(context, (String)"index"), player);
        player.sendMessage((Text)new LiteralText(reply.taken() ? "→ " + PlayerLanguage.tr(player, reply.text()) : "(" + PlayerLanguage.tr(player, reply.text()) + ")").formatted(Formatting.GRAY), false);
        return reply.taken() ? 1 : 0;
    }

    private static int test(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = ((ServerCommandSource)context.getSource()).getPlayer();
        BoryaEntity who = null;
        double best = 1024.0;
        for (BoryaEntity one : player.getServerWorld().getNonSpectatingEntities(BoryaEntity.class, player.getBoundingBox().expand(32.0))) {
            double distance = one.squaredDistanceTo((Entity)player);
            if (!(distance < best)) continue;
            best = distance;
            who = one;
        }
        if (who == null) {
            player.sendMessage((Text)new LiteralText("(" + PlayerLanguage.tr(player, "Бори рядом нет") + ")").formatted(Formatting.GRAY), false);
            return 0;
        }
        BoryaEntity speaker = who;
        Talk.Line line = Talk.begin(speaker, player, "проверка", "Проверка разговора. Выбери ответ или промолчи.", List.of("да", "нет", "не знаю"), true, 20, speaker.switched("говорить через ЛЛМ"), null);
        line.then = answer -> player.sendMessage((Text)new LiteralText(String.format(Locale.ROOT, PlayerLanguage.tr(player, "<%s> понял: «%s»"), speaker.getName().getString(), PlayerLanguage.tr(player, answer))), false);
        return 1;
    }
}

