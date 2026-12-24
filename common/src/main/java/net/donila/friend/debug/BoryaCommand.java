package net.donila.friend.debug;

import net.donila.friend.platform.Platform;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.talk.PlayerLanguage;
import net.donila.friend.task.Burrow;
import net.donila.friend.task.Spots;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.SummonCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Unbreakable;
import net.minecraft.world.phys.Vec3;

public final class BoryaCommand {
    private static final int FAR_NOT_MORE = 64;
    private static final int ALONG_HEIGHT = 12;
    private static final float SCATTER_DEGREES = 30.0F;
    private static final int SCATTER_BLOCK = 3;
    private static final int LOT = 24;
    private static final double NOT_CLOSE = 1.5;
    private static final boolean FOR_KIDS = BoryaCommand.class.getClassLoader().getResource("mcfriend-dlya-rebyat.txt") != null;

    private BoryaCommand() {
    }

    public static void register() {
        Platform.get().events().registerCommands(
                (dispatcher, registry, environment) -> dispatcher.register(
                    (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("borya")
                                .requires(who2 -> FOR_KIDS || who2.hasPermission(2)))
                            .then(Commands.literal("wakeup").executes(c -> wakeUp((CommandSourceStack)c.getSource()))))
                        .then(
                            ((LiteralArgumentBuilder)Commands.literal("mob").requires(who2 -> who2.hasPermission(2)))
                                .then(
                                    ((RequiredArgumentBuilder)((RequiredArgumentBuilder)place2(
                                                Commands.argument(
                                                        "entity", ResourceArgument.resource(registry, Registries.ENTITY_TYPE)
                                                    )
                                                    .suggests(SuggestionProviders.SUMMONABLE_ENTITIES),
                                                false
                                            ))
                                            .then(word2("home", false, BoryaCommand.Where.HOME)))
                                        .then(place2(Commands.argument("blocks", IntegerArgumentType.integer(1, 64)), true))
                                )
                        )
                )
            );
    }

    private static <T extends ArgumentBuilder<CommandSourceStack, T>> T place2(T node, boolean withNumber) {
        return (T)node.executes(c -> mob(c, withNumber, BoryaCommand.Where.BEFORE, false))
            .then(Commands.literal("helmet").executes(c -> mob(c, withNumber, BoryaCommand.Where.BEFORE, true)))
            .then(word2("behind", withNumber, BoryaCommand.Where.BEHIND_US))
            .then(word2("away", withNumber, BoryaCommand.Where.OFF_FROM_YOU_DAT))
            .then(word2("behind_you", withNumber, BoryaCommand.Where.BEHIND_BY_YOU))
            .then(word2("near", withNumber, BoryaCommand.Where.BY_YOU_DAT));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> word2(String word2, boolean withNumber, BoryaCommand.Where where) {
        return (LiteralArgumentBuilder<CommandSourceStack>)((LiteralArgumentBuilder)Commands.literal(word2).executes(c -> mob(c, withNumber, where, false)))
            .then(Commands.literal("helmet").executes(c -> mob(c, withNumber, where, true)));
    }

    private static int wakeUp(CommandSourceStack fromWhere) {
        int howMany = 0;

        for (ServerLevel world3 : fromWhere.getServer().getAllLevels()) {
            for (BoryaEntity borya : world3.getEntities(ModEntities.BORYA, BoryaEntity::perished)) {
                borya.wakeUp();
                howMany++;
            }
        }

        int all2 = howMany;
        fromWhere.sendSuccess(() -> Component.literal(tr(fromWhere, all2 == 0 ? "Боря и так в сознании" : "Боря очнулся")), false);
        return all2;
    }

    private static int mob(CommandContext<CommandSourceStack> c, boolean withNumber, BoryaCommand.Where where, boolean helmet) throws CommandSyntaxException {
        CommandSourceStack fromWhere = (CommandSourceStack)c.getSource();
        Reference<EntityType<?>> who2 = ResourceArgument.getSummonableEntityType(c, "entity");
        int block = withNumber ? IntegerArgumentType.getInteger(c, "blocks") : where.far;
        ServerLevel world3 = fromWhere.getLevel();
        Vec3 ya = fromWhere.getPosition();
        BoryaEntity borya = null;

        for (BoryaEntity any : world3.getEntities(ModEntities.BORYA, anyOne -> true)) {
            if (borya == null || any.distanceToSqr(ya) < borya.distanceToSqr(ya)) {
                borya = any;
            }
        }

        if (borya == null) {
            fromWhere.sendFailure(Component.literal(tr(fromWhere, "Бори в этом мире нет")));
            return 0;
        }

        if (where == BoryaCommand.Where.HOME && borya.home().home() == null) {
            fromWhere.sendFailure(Component.literal(tr(fromWhere, "У Бори нет дома")));
            return 0;
        }

        double growth = ((EntityType)who2.value()).getDimensions().height();
        RandomSource lot = world3.getRandom();
        BlockPos feet = where == BoryaCommand.Where.HOME ? inHome(world3, borya, growth, lot) : outside(fromWhere, borya, where, block, growth, lot);
        if (feet == null) {
            fromWhere.sendFailure(Component.literal(tr(fromWhere, where == BoryaCommand.Where.HOME ? "В доме Бори негде встать" : "Там негде встать: поверни Борю или поставь ближе")));
            return 0;
        }

        Entity mob = SummonCommand.createEntity(fromWhere, who2, Vec3.atBottomCenterOf(feet), new CompoundTag(), true);
        boolean wearingHelmet = helmet && mob instanceof Mob;
        if (wearingHelmet) {
            ItemStack helmetItem = new ItemStack(Items.LEATHER_HELMET);
            helmetItem.set(DataComponents.UNBREAKABLE, new Unbreakable(false));
            ((Mob)mob).setItemSlot(EquipmentSlot.HEAD, helmetItem);
            ((Mob)mob).setDropChance(EquipmentSlot.HEAD, 0.0F);
        }

        Vec3 offFrom = where.offFromYouDat() ? ya : borya.position();
        long cameOut = Math.round(Math.hypot(mob.getX() - offFrom.x, mob.getZ() - offFrom.z));
        String say2 = (where == BoryaCommand.Where.HOME ? ", " : ", " + cameOut + tr(fromWhere, " бл. ")) + tr(fromWhere, where.word) + (wearingHelmet ? tr(fromWhere, ", в шлеме") : "");
        fromWhere.sendSuccess(() -> Component.literal(tr(fromWhere, "Поставил: ")).append(mob.getDisplayName()).append(say2), false);
        return 1;
    }

    private static BlockPos outside(CommandSourceStack fromWhere, BoryaEntity borya, BoryaCommand.Where where, int block, double growth, RandomSource lot) {
        ServerLevel world3 = fromWhere.getLevel();
        Vec3 ya = fromWhere.getPosition();
        Vec3 middle = where.offFromYouDat() ? ya : borya.position();

        float course = switch (where) {
            case BEHIND_US -> borya.yBodyRot + 180.0F;
            case OFF_FROM_YOU_DAT -> Math.hypot(borya.getX() - ya.x, borya.getZ() - ya.z) < 0.5
                ? borya.yBodyRot
                : (float)Math.toDegrees(Math.atan2(-(borya.getX() - ya.x), borya.getZ() - ya.z));
            case BEHIND_BY_YOU -> fromWhere.getRotation().y + 180.0F;
            case BY_YOU_DAT -> lot.nextFloat() * 360.0F;
            default -> borya.yBodyRot;
        };
        int scatter = Math.min(3, block / 3);

        for (int timeN = 0; timeN < 24; timeN++) {
            float corner2 = where == BoryaCommand.Where.BY_YOU_DAT ? lot.nextFloat() * 360.0F : course + (lot.nextFloat() * 2.0F - 1.0F) * 30.0F;
            int far = Math.max(1, block + lot.nextInt(2 * scatter + 1) - scatter);
            BlockPos feet = gettingUp(world3, middle, corner2, far, growth);
            if (feet != null && notClose(feet, borya, ya)) {
                return feet;
            }
        }

        for (int far = block - 1; far >= Math.max(1, (block + 1) / 2); far--) {
            BlockPos feet = gettingUp(world3, middle, course, far, growth);
            if (feet != null && notClose(feet, borya, ya)) {
                return feet;
            }
        }

        return null;
    }

    private static BlockPos gettingUp(ServerLevel world3, Vec3 middle, float course, int far, double growth) {
        float corner2 = course * (float) (Math.PI / 180.0);
        return Spots.ground(
            world3,
            Mth.floor(middle.x - Mth.sin(corner2) * far),
            Mth.floor(middle.z + Mth.cos(corner2) * far),
            Mth.floor(middle.y),
            12,
            12,
            growth
        );
    }

    private static boolean notClose(BlockPos feet, BoryaEntity borya, Vec3 ya) {
        Vec3 there = Vec3.atBottomCenterOf(feet);
        return Math.hypot(there.x - borya.getX(), there.z - borya.getZ()) >= 1.5 && Math.hypot(there.x - ya.x, there.z - ya.z) >= 1.5;
    }

    private static BlockPos inHome(ServerLevel world3, BoryaEntity borya, double growth, RandomSource lot) {
        List<BlockPos> place2 = new ArrayList<>(Burrow.placeHome(borya, world3, Double.MAX_VALUE));
        place2.removeIf(
            p -> Math.hypot(p.getX() + 0.5 - borya.getX(), p.getZ() + 0.5 - borya.getZ()) < 1.5
                || Spots.ground(world3, p.getX(), p.getZ(), p.getY(), 0, 0, growth) == null
        );
        return place2.isEmpty() ? null : place2.get(lot.nextInt(place2.size()));
    }

    private enum Where {
        BEFORE("перед Борей", 20),
        BEHIND_US("за спиной у Бори", 20),
        OFF_FROM_YOU_DAT("за Борей, с дальней от тебя стороны", 10),
        BEHIND_BY_YOU("у тебя за спиной", 10),
        BY_YOU_DAT("рядом с тобой", 3),
        HOME("в доме Бори", 0);

        final String word;
        final int far;

        Where(String word, int far) {
            this.word = word;
            this.far = far;
        }

        boolean offFromYouDat() {
            return this == BEHIND_BY_YOU || this == BY_YOU_DAT;
        }
    }

    private static String tr(CommandSourceStack fromWhere, String russian) {
        return PlayerLanguage.tr(fromWhere.getPlayer(), russian);
    }
}
