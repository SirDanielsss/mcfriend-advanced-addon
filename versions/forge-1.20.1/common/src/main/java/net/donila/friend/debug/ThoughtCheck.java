package net.donila.friend.debug;

import java.util.List;
import net.donila.friend.McFriend;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;

final class ThoughtCheck {
    static final int X = -48;
    static final int Z = -240;
    static final long SILENT = 3400L;
    static final List<Check.Entry> ITEM = List.of(
        new Check.Entry(
            "Мысли вслух: ты рядом",
            "Стой в 5 блоках от Бори и смотри на него. Сцена ставит, будто он молчит почти 3 минуты.",
            "Секунд через 15 Боря говорит мысль вслух, одну из 8. Смотрит в сторону, вдаль, не на тебя. Лицо по фразе: «Рыбки бы сейчас» с улыбкой, «Одно зелье хозяйки» со страхом. Договорил: живёт дальше как обычно. Постой рядом ещё 3 минуты: будет другая мысль.",
            with -> meadow(with, 5)
        ),
        new Check.Entry(
            "Мысли вслух: ты далеко, потом подходишь",
            "Стой в 28 блоках от Бори. Сцена ставит, будто он молчит почти 3 минуты. Жди 20 секунд на месте, потом подойди к нему на 10 блоков.",
            "Пока ты дальше 16 блоков, Боря молчит. Подошёл ближе: через секунду-две говорит мысль вслух. Наоборот к сцене «ты рядом».",
            with -> meadow(with, 28)
        )
    );

    private ThoughtCheck() {
    }

    private static int ground(ServerLevel world3, int x, int z) {
        world3.getChunk(x >> 4, z >> 4);
        return world3.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    private static Check.Scene meadow(Check.Scene with, int far) {
        ServerLevel world3 = with.world3;
        int y = ground(world3, -48 + far, -240);
        with.onPrepPlace(new BlockPos(-48 + far, y, -240), 90.0F);

        for (Animal beast : world3.getEntitiesOfClass(Animal.class, new AABB(-72.0, y - 16, -264.0, -48 + far + 24, y + 16, -216.0))) {
            beast.discard();
        }

        return with.then(b -> b.teleportTo(-47.5, ground(world3, -48, -240), -239.5)).whenName(b -> b.tickCount >= 100 && !b.bubble().say(), b -> {
            b.bubble().silentForCheck(3400L);
            McFriend.LOGGER.info("ПРОВЕРКА | мысли: будто молчит {} с", 170L);
        });
    }
}
