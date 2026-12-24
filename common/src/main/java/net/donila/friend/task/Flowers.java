package net.donila.friend.task;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Drops;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public final class Flowers {
    public static final int USUALLY2 = 10;
    public static final int SPECIAL = 3;
    public static final long PAUSE = 1200L;
    public static final int IN_PLACE = 30;
    static final long WAIT = 300L;
    public static final float FACE_SKIN_SECONDS = 1.5F;
    private static final double NEARBY = 10.0;
    static final long ON_PREP_MOVE_WAIT = 200L;
    private final List<Flowers.Gift> wait = new ArrayList<>();
    private int said;
    private final Map<ResourceLocation, Integer> special = new HashMap<>();
    private long phraseIn = -4611686018427387904L;

    public int said() {
        return this.said;
    }

    public void said(int howMany) {
        this.said = howMany;
    }

    public int special3(String name) {
        return this.special.getOrDefault(Lines.flower(name), 0);
    }

    public void special3(String name, int howMany) {
        this.special.put(Lines.flower(name), howMany);
    }

    public void withoutPause() {
        this.phraseIn = -4611686018427387904L;
    }

    public static ResourceLocation kind(ItemStack what) {
        ResourceLocation name = BuiltInRegistries.ITEM.getKey(what.getItem());
        if (!"minecraft".equals(name.getNamespace())) {
            return null;
        }

        String path = name.getPath();
        return !Lines.FLOWERS_USUALLY.contains(path) && !Lines.FLOWERS_SPECIAL.contains(path) ? null : Lines.flower(path);
    }

    private static String name(ResourceLocation kind) {
        return kind.getPath().substring("flower_".length());
    }

    private static boolean special2(ResourceLocation kind) {
        return Lines.FLOWERS_SPECIAL.contains(name(kind));
    }

    private boolean ended(ResourceLocation kind) {
        return special2(kind) ? this.special.getOrDefault(kind, 0) >= 3 : this.said >= 10;
    }

    public static int faceSkin(ResourceLocation kind) {
        return switch (name(kind)) {
            case "wither_rose" -> 16;
            case "torchflower" -> 6;
            default -> 9;
        };
    }

    static boolean free(BoryaEntity who) {
        Task task2 = who.tasks().current();
        return !who.isInWater()
            && (
                task2 == null
                    || task2 instanceof NothingToDo
                    || task2 instanceof HomeIdle
                    || task2 instanceof AtEntrance
                    || task2 instanceof Pickup
                    || task2 instanceof Tell
                    || task2 instanceof Afar
                    || task2 instanceof Flower
                    || task2 instanceof Blocks
                    || Follow.standsWithYou(who)
            );
    }

    static boolean trouble(BoryaEntity who) {
        Task task2 = who.tasks().current();
        return who.isSleeping()
            || who.angry()
            || task2 instanceof Foe
            || task2 instanceof Fight
            || task2 instanceof Boom
            || task2 instanceof Faint
            || task2 instanceof Fallen
            || task2 instanceof Fear
            || task2 instanceof WalledIn
            || task2 instanceof Sleep;
    }

    public void pickedUp(BoryaEntity who, Drops.Taken take) {
        ResourceLocation kind = kind(take.what());
        if (kind != null && take.from() != null) {
            Toss.take(who.bag(), take.what(), take.what().getCount());
            long now2 = who.level().getGameTime();
            Task task2 = who.tasks().current();
            if (trouble(who)) {
                who.met().met(kind);
                McFriend.LOGGER.info("Боря: цветок {} молча, беда: {}", name(kind), task2 == null ? "-" : task2.name());
            } else if (task2 instanceof Follow && !free(who) && now2 - this.phraseIn >= 1200L && !this.ended(kind)) {
                who.eyes().antic(faceSkin(kind), 1.5F);
                this.wait.add(new Flowers.Gift(take.what().copyWithCount(1), kind, now2 - take.age(), now2, take.from(), now2 + 200L));
                McFriend.LOGGER.info("Боря: цветок {} на ходу: улыбка, встанете за 10 с — фраза", name(kind));
            } else if (now2 - this.phraseIn < 1200L || this.ended(kind) || !free(who) && !(task2 instanceof Grumble) && !(task2 instanceof GivesWay)) {
                who.met().met(kind);
                who.eyes().antic(faceSkin(kind), 1.5F);
                McFriend.LOGGER.info("Боря: цветок {} молча, лицом: {}", name(kind), task2 == null ? "-" : task2.name());
            } else {
                this.wait.add(new Flowers.Gift(take.what().copyWithCount(1), kind, now2 - take.age(), now2, take.from(), now2 + 300L));
                McFriend.LOGGER.info("Боря: цветок {} ждёт фразы", name(kind));
            }
        }
    }

    boolean wait2(long now2) {
        this.wait.removeIf(p -> now2 > p.to());
        return !this.wait.isEmpty();
    }

    Flowers.Gift first() {
        return this.wait.get(0);
    }

    void forgets() {
        this.wait.clear();
    }

    Flowers.Choice choice(BoryaEntity who) {
        long now2 = who.level().getGameTime();
        Flowers.Gift first = this.first();
        Set<ResourceLocation> kind2 = new LinkedHashSet<>();

        for (Flowers.Gift p : this.wait) {
            if (Math.abs(p.throwName() - first.throwName()) <= 30L) {
                kind2.add(p.kind());
            }
        }

        for (ItemEntity lying : who.level()
            .getEntitiesOfClass(ItemEntity.class, who.getBoundingBox().inflate(10.0), e -> e.isAlive() && e.getOwner() instanceof Player)) {
            ResourceLocation kind = kind(lying.getItem());
            if (kind != null && Math.abs(now2 - lying.getAge() - first.throwName()) <= 30L) {
                kind2.add(kind);
            }
        }

        for (ResourceLocation kind : kind2) {
            if (special2(kind) && !this.ended(kind)) {
                return new Flowers.Choice(
                    kind,
                    Set.of("раз " + (this.special.getOrDefault(kind, 0) + 1)),
                    new ItemStack((ItemLike)BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(name(kind))))
                );
            }
        }

        if (this.said >= 10) {
            return null;
        }

        if (kind2.size() > 1) {
            return new Flowers.Choice(Lines.FLOWERS_VARIOUS, Set.of(), first.what());
        }

        ResourceLocation kind = first.kind();
        return special2(kind) ? null : new Flowers.Choice(kind, who.met().met2(kind) == 0 ? Set.of("первый такой") : Set.of(), first.what());
    }

    void willSay(BoryaEntity who, Flowers.Choice choice) {
        this.phraseIn = who.level().getGameTime();
        if (special2(choice.kind())) {
            this.special.merge(choice.kind(), 1, Integer::sum);
        } else {
            this.said++;
        }

        for (Flowers.Gift p : this.wait) {
            who.met().met(p.kind());
        }

        McFriend.LOGGER.info("Боря: цветок, фраза из {}: обычных {} из {}, особые {}", new Object[]{choice.kind().getPath(), this.said, 10, this.special});
        this.wait.clear();
    }

    public void save(CompoundTag tag) {
        CompoundTag ts = new CompoundTag();
        CompoundTag o = new CompoundTag();
        ts.putInt("Сказано", this.said);
        ts.putLong("ФразаВ", this.phraseIn);

        for (Entry<ResourceLocation, Integer> one : this.special.entrySet()) {
            o.putInt(one.getKey().toString(), one.getValue());
        }

        ts.put("Особые", o);
        tag.put("Цветы", ts);
    }

    public void load(CompoundTag tag) {
        CompoundTag ts = tag.getCompound("Цветы");
        CompoundTag o = ts.getCompound("Особые");
        this.said = ts.getInt("Сказано");
        this.phraseIn = ts.contains("ФразаВ") ? ts.getLong("ФразаВ") : -4611686018427387904L;
        this.special.clear();

        for (String key : o.getAllKeys()) {
            ResourceLocation kind = ResourceLocation.tryParse(key);
            if (kind != null) {
                this.special.put(kind, o.getInt(key));
            }
        }
    }

    record Choice(ResourceLocation kind, Set<String> exists, ItemStack inHand) {
    }

    record Gift(ItemStack what, ResourceLocation kind, long throwName, long take, Player offFrom, long to) {
    }
}
