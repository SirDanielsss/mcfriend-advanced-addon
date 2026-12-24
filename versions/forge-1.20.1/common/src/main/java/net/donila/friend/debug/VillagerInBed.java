package net.donila.friend.debug;

import net.donila.friend.platform.Platform;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Comparator;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.PlayerLanguage;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;

public final class VillagerInBed {
    private static final double BORYA_NEAREST = 64.0;
    private static final double SIGHT = 6.0;

    private VillagerInBed() {
    }

    public static void register() {
        Platform.get().events().registerCommands(
                (dispatcher, registry, environment) -> dispatcher.register(
                    (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("villager").requires(who2 -> who2.hasPermission(2)))
                        .executes(c -> placed2((CommandSourceStack)c.getSource()))
                )
            );
    }

    private static int placed2(CommandSourceStack fromWhere) throws CommandSyntaxException {
        ServerPlayer you = fromWhere.getPlayerOrException();
        ServerLevel world3 = you.serverLevel();
        BlockPos bed = underSight(world3, you);
        boolean lookingAt = bed != null;
        if (bed == null) {
            BoryaEntity borya = world3.getEntitiesOfClass(BoryaEntity.class, you.getBoundingBox().inflate(64.0), LivingEntity::isAlive)
                .stream()
                .min(Comparator.comparingDouble(you::distanceToSqr))
                .orElse(null);
            if (borya == null) {
                fromWhere.sendFailure(Component.literal(tr(fromWhere, "Бори рядом нет (или посмотри на кровать)")));
                return 0;
            }

            bed = borya.bed().where();
            if (bed == null) {
                fromWhere.sendFailure(Component.literal(tr(fromWhere, "У Бори нет своей кровати — назначь колесом «Это твоя кровать» или посмотри на кровать")));
                return 0;
            }
        }

        BlockState s = world3.getBlockState(bed);
        if (s.getBlock() instanceof BedBlock && !(Boolean)s.getValue(BedBlock.OCCUPIED)) {
            Villager villager = (Villager)EntityType.VILLAGER.create(world3);
            if (villager == null) {
                return 0;
            }

            villager.moveTo(bed.getX() + 0.5, bed.getY(), bed.getZ() + 0.5, 0.0F, 0.0F);
            world3.addFreshEntity(villager);
            BlockPos place3 = bed;
            world3.getPoiManager().take(type -> type.is(PoiTypes.HOME), (type, where) -> where.equals(place3), place3, 1);
            villager.getBrain().setMemory(MemoryModuleType.HOME, GlobalPos.of(world3.dimension(), bed));
            villager.startSleeping(bed);
            McFriend.LOGGER.info("Боря: /villager — житель лёг в {} {}", lookingAt ? "кровать под прицелом" : "кровать Бори", bed.toShortString());
            fromWhere.sendSuccess(
                () -> Component.literal(tr(fromWhere, lookingAt ? "Житель лёг в эту кровать." : "Житель лёг в кровать Бори. Ночью Боря придёт и прогонит его.")), false
            );
            return 1;
        } else {
            fromWhere.sendFailure(Component.literal(tr(fromWhere, lookingAt ? "Эта кровать занята" : "Кровать Бори занята или её нет")));
            return 0;
        }
    }

    private static BlockPos underSight(ServerLevel world3, ServerPlayer you) {
        if (you.pick(6.0, 1.0F, false) instanceof BlockHitResult landed && landed.getType() == Type.BLOCK) {
            BlockPos where = landed.getBlockPos();
            BlockState s = world3.getBlockState(where);
            if (!(s.getBlock() instanceof BedBlock)) {
                return null;
            } else {
                return s.getValue(BedBlock.PART) == BedPart.HEAD ? where : where.relative((Direction)s.getValue(BedBlock.FACING));
            }
        } else {
            return null;
        }
    }

    private static String tr(CommandSourceStack fromWhere, String russian) {
        return PlayerLanguage.tr(fromWhere.getPlayer(), russian);
    }
}
