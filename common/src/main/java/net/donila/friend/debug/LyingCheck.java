package net.donila.friend.debug;

import java.util.List;
import net.donila.friend.McFriend;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;

final class LyingCheck {
    static final int X = -48;
    static final int Z = -240;
    static final List<Check.Entry> ITEM = List.of(
        new Check.Entry(
            "Без сознания: лежит, как упал",
            "Боря без сознания у тебя под ногами, в 10 блоках за ним стоит кадавр: это он его уложил. У тебя в руке 3 алмаза и доски. Брось Боре алмаз и пару досок, ударь его пару раз, походи вокруг. Потом напиши /borya wakeup.",
            "Пока лежит, тело и голова не поворачиваются ни к кадавру, ни на брошенное, ни на тебя. Руки и ноги не покачиваются. Алмаз и доски лежат рядом, он их не подбирает. Очнулся: кадавр пропадает, Боря встаёт, оглядывается как обычно и подбирает алмаз.",
            LyingCheck::lying2
        )
    );

    private LyingCheck() {
    }

    private static int ground(ServerLevel world3, int x, int z) {
        world3.getChunk(x >> 4, z >> 4);
        return world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    private static Check.Scene lying2(Check.Scene with) {
        ServerLevel world3 = with.world3;
        int y = ground(world3, -45, -240);
        with.onPrepPlace(new BlockPos(-45, y, -240), 90.0F);

        for (Animal beast : world3.getEntitiesOfClass(Animal.class, new AABB(-72.0, y - 16, -264.0, -24.0, y + 16, -216.0))) {
            beast.discard();
        }

        with.you.getInventory().setItem(with.you.getInventory().selected, new ItemStack(Items.DIAMOND, 3));
        with.you.getInventory().add(new ItemStack(Items.OAK_PLANKS, 16));
        Husk[] corpses = new Husk[]{null};
        return with.then(b -> b.teleportTo(-47.5, ground(world3, -48, -240), -239.5)).whenName(b -> corpses[0] != null && !b.perished(), b -> {
            corpses[0].discard();
            McFriend.LOGGER.info("ПРОВЕРКА | лёжа: очнулся — кадавр прочь");
        }).acrossPrep(20, b -> {
            Husk cadaver = (Husk)EntityType.HUSK.create(world3);
            if (cadaver != null) {
                corpses[0] = cadaver;
                cadaver.moveTo(-57.5, ground(world3, -58, -240), -239.5, 270.0F, 0.0F);
                cadaver.setNoAi(true);
                cadaver.setSilent(true);
                world3.addFreshEntity(cadaver);
                b.setHealth(1.0F);
                b.hurt(b.damageSources().mobAttack(cadaver), 100.0F);
                McFriend.LOGGER.info("ПРОВЕРКА | лёжа: кадавр уложил Борю, без сознания {}", b.perished());
            }
        });
    }
}
