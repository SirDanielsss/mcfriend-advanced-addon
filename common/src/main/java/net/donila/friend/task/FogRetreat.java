package net.donila.friend.task;

import java.util.Objects;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.module.FriendModule;
import net.donila.friend.module.FriendModules;
import net.donila.friend.talk.Remark;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;

final class FogRetreat implements Task {
    private static final String ID = "watching";
    private static final String[] ENCOUNTERS = {"spotted_herobrine", "ghost_miner", "jumpscared"};
    private final Shelter shelter = new Shelter();
    private UUID observedPlayer;
    private int observedAdvancements;
    private long checkedAt = Long.MIN_VALUE;
    private long nextReaction;
    private long retreatUntil;
    private int trip = -1;

    static void register() {
        FriendModules.define(ID + ".fear", "true");
        FriendModules.define(ID + ".remarks", "true");
        FriendModules.define(ID + ".diary", "true");
        FriendModules.register(ID, ID, () -> () -> ID);
    }

    @Override public String name() { return "укрыться после странной встречи"; }
    @Override public int rank() { return 11; }

    @Override
    public boolean claims(BoryaEntity who) {
        if (!FriendModules.enabled(ID) || who.isSleeping() || who.inFaint() || who.perished()) return false;
        observe(who);
        return FriendModules.option(ID + ".fear", true) && who.level().getGameTime() < this.retreatUntil;
    }

    private void observe(BoryaEntity who) {
        long now = who.level().getGameTime();
        if (who.tickCount % 10 != 0 || this.checkedAt == now || !(who.level() instanceof ServerLevel level)) return;
        this.checkedAt = now;
        var nearby = level.getNearestPlayer(who, 12.0);
        if (!(nearby instanceof ServerPlayer player) || player.isSpectator()) return;

        int advancements = readAdvancements(level, player);
        boolean fresh = Objects.equals(this.observedPlayer, player.getUUID())
            && (advancements & ~this.observedAdvancements) != 0;
        this.observedPlayer = player.getUUID();
        this.observedAdvancements = advancements;
        if (now < this.nextReaction || (!fresh && !canSeeAppearance(who))) return;
        this.nextReaction = now + 1200;

        if (FriendModules.option(ID + ".fear", true)) this.retreatUntil = now + 200;
        if (FriendModules.option(ID + ".remarks", true) && !who.bubble().say()) {
            Remark.say2(who, McFriend.id("fog_encounter"), null);
        }
        if (FriendModules.option(ID + ".diary", true)) {
            who.diary().write(now, "странная встреча", "Поблизости случилось что-то жуткое", "", 1, "From The Fog");
        }
    }

    private static int readAdvancements(ServerLevel level, ServerPlayer player) {
        int observed = 0;
        for (int i = 0; i < ENCOUNTERS.length; ++i) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath("watching", "main/" + ENCOUNTERS[i]);
            var advancement = level.getServer().getAdvancements().get(id);
            if (advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone()) observed |= 1 << i;
        }
        return observed;
    }

    private static boolean canSeeAppearance(BoryaEntity who) {
        return !who.level().getEntities(who, who.getBoundingBox().inflate(10.0), entity ->
            entity.getTags().contains("herobrineEntity")
                && (!entity.isInvisible() || entity instanceof ArmorStand stand && !stand.getItemBySlot(EquipmentSlot.HEAD).isEmpty())
                && who.distanceToSqr(entity) <= 100 && who.hasLineOfSight(entity)).isEmpty();
    }

    @Override
    public void begin(BoryaEntity who) {
        this.shelter.search(who);
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.trip >= 0) return;
        this.shelter.tick(who);
        Shelter.Place place = this.shelter.place3();
        if (place == null) return;
        BlockPos target = place.where();
        if (!target.equals(who.blockPosition()) && who.sendTo(target)) this.trip = who.trip();
    }

    @Override
    public void end(BoryaEntity who) {
        if (this.trip >= 0 && this.trip == who.trip()) who.stop();
        this.trip = -1;
        this.shelter.throwName2();
    }

    @Override
    public boolean done(BoryaEntity who) {
        return who.level().getGameTime() >= this.retreatUntil;
    }
}
