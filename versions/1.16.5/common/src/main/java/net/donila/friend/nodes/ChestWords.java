/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.nodes;

import java.util.Set;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.donila.friend.nodes.Action;
import net.donila.friend.nodes.Question;
import net.donila.friend.nodes.Run;
import net.donila.friend.nodes.Step;
import net.donila.friend.place.Book;
import net.donila.friend.task.Gaze;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

final class ChestWords {
    static final String FULL = "полон";
    static final String UNREACHABLE = "не подойти";
    static final double REACH = 3.5;
    static final int INNER = 1;
    static final int OUTER = 2;
    static final int DOWN = 3;
    static final int UP = 3;
    static final int GIVE_UP = 1200;
    static final int BEFORE = 12;
    static final int AFTER = 8;
    static final int SLOT_PAUSE = 6;

    private ChestWords() {
    }

    private static Vec3d centre(BlockPos chest) {
        return Vec3d.ofCenter((Vec3i)chest);
    }

    static BlockPos where(BoryaEntity who, ServerWorld level, BlockPos chest) {
        BlockPos best = null;
        double closest = Double.MAX_VALUE;
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dz = -2; dz <= 2; ++dz) {
                int flat = dx * dx + dz * dz;
                if (flat < 1 || flat > 4) continue;
                for (int dy = -3; dy <= 3; ++dy) {
                    double away;
                    Vec3d eyes;
                    BlockPos spot = chest.add(dx, dy, dz);
                    if (!Terrain.standable((BlockView)level, spot, who.getHeight()) || !Box.visible((World)level, eyes = new Vec3d((double)spot.getX() + 0.5, (double)((float)spot.getY() + who.getStandingEyeHeight()), (double)spot.getZ() + 0.5), chest) || !((away = spot.getSquaredDistance((Vec3i)who.getBlockPos())) < closest)) continue;
                    closest = away;
                    best = spot;
                }
            }
        }
        return best;
    }

    static final class Put
    implements Action {
        private final Predicate<ItemStack> rule;
        private Phase phase = Phase.OPEN;
        private BlockPos chest;
        private int waited;
        private boolean lifted;
        private boolean over;

        Put(Predicate<ItemStack> rule) {
            this.rule = rule;
        }

        @Override
        public Step start(Run run) {
            this.chest = run.chest;
            this.waited = 0;
            this.over = false;
            this.phase = Phase.OPEN;
            if (this.chest == null) {
                return Step.DONE;
            }
            Box.open((World)run.level, this.chest);
            this.lifted = true;
            return Step.RUNNING;
        }

        @Override
        public Step tick(Run run) {
            if (this.over) {
                this.over = false;
                return Step.DONE;
            }
            BoryaEntity who = run.who;
            ServerWorld level = run.level;
            switch (this.phase.ordinal()) {
                case 0: {
                    Gaze.eye3(who, ChestWords.centre(this.chest));
                    if (++this.waited < 12) break;
                    this.phase = Phase.PUT;
                    break;
                }
                case 1: {
                    Gaze.eye3(who, ChestWords.centre(this.chest));
                    Inventory box = Box.at((World)level, this.chest);
                    if (box == null) {
                        this.shut(level);
                        this.finish(run);
                        break;
                    }
                    if (++this.waited < 6) break;
                    this.waited = 0;
                    int put = Box.moveOne(who.bag(), box, this.rule);
                    if (put > 0) {
                        who.swingHand(Hand.MAIN_HAND);
                        McFriend.LOGGER.info("Боря: убрал {} в сундук {}", put, this.chest.toShortString());
                        if (Box.has(who.bag(), this.rule)) {
                            break;
                        }
                    } else {
                        McFriend.LOGGER.info("Боря: сундук {} полон", this.chest.toShortString());
                        Book.of(level).looked(this.chest, Set.of(ChestWords.FULL), level.getTime());
                    }
                    this.waited = 0;
                    this.phase = Phase.CLOSE;
                    break;
                }
                case 2: {
                    Gaze.eye3(who, ChestWords.centre(this.chest));
                    if (++this.waited < 8) break;
                    this.shut(level);
                    this.finish(run);
                }
            }
            return Step.RUNNING;
        }

        @Override
        public void stop(Run run) {
            if (run.level != null) {
                this.shut(run.level);
            }
            if (this.chest != null) {
                Gaze.release2(run.who, ChestWords.centre(this.chest));
            }
        }

        @Override
        public String doing() {
            return this.phase.said;
        }

        @Override
        public boolean gazes() {
            return true;
        }

        private void finish(Run run) {
            if (this.chest != null) {
                Gaze.release2(run.who, ChestWords.centre(this.chest));
            }
            run.chest = null;
            this.over = true;
        }

        private void shut(ServerWorld level) {
            if (!this.lifted || this.chest == null) {
                return;
            }
            Box.close((World)level, this.chest);
            this.lifted = false;
        }

        private static enum Phase {
            OPEN("открывает"),
            PUT("складывает"),
            CLOSE("закрывает");

            final String said;

            private Phase(String said) {
                this.said = said;
            }
        }
    }

    static final class Walk
    implements Action {
        private int trip = -1;
        private int walked;
        private boolean failed;
        private Vec3d gaze;

        Walk() {
        }

        @Override
        public Step start(Run run) {
            this.trip = -1;
            this.walked = 0;
            this.failed = false;
            return this.go(run);
        }

        @Override
        public Step tick(Run run) {
            return this.go(run);
        }

        @Override
        public void stop(Run run) {
            if (this.mine(run.who)) {
                run.who.stop();
            }
            Gaze.release2(run.who, this.gaze);
        }

        @Override
        public String doing() {
            return "идёт к сундуку";
        }

        @Override
        public boolean gazes() {
            return true;
        }

        private boolean mine(BoryaEntity who) {
            return this.trip >= 0 && who.trip() == this.trip;
        }

        private Step go(Run run) {
            boolean close;
            if (this.failed) {
                this.failed = false;
                Gaze.release2(run.who, this.gaze);
                return Step.done("не дошёл");
            }
            BlockPos chest = run.chest;
            BoryaEntity who = run.who;
            ServerWorld level = run.level;
            if (chest == null) {
                Gaze.release2(who, this.gaze);
                return Step.done("не дошёл");
            }
            Gaze.eye3(who, ChestWords.centre(chest));
            this.gaze = who.eyes().point();
            boolean bl = close = who.squaredDistanceTo(ChestWords.centre(chest)) <= 12.25;
            if (close && Box.visible((World)level, new Vec3d(who.getX(), who.getEyeY(), who.getZ()), chest)) {
                if (this.mine(who)) {
                    who.stop();
                }
                return Step.done("дошёл");
            }
            if (this.mine(who)) {
                if (++this.walked <= 1200) {
                    return Step.RUNNING;
                }
                McFriend.LOGGER.info("Боря: до сундука в {} не дойти", chest.toShortString());
                this.skip(run, chest);
                return Step.RUNNING;
            }
            BlockPos spot = ChestWords.where(who, level, chest);
            if (spot == null) {
                McFriend.LOGGER.info("Боря: к сундуку в {} не подойти так, чтобы достать", chest.toShortString());
                this.skip(run, chest);
                return Step.RUNNING;
            }
            who.WalkTo(spot);
            this.trip = who.trip();
            this.walked = 0;
            return Step.RUNNING;
        }

        private void skip(Run run, BlockPos chest) {
            Book.of(run.level).looked(chest, Set.of(ChestWords.UNREACHABLE), run.level.getTime());
            run.chest = null;
            this.failed = true;
        }
    }

    static final class Near
    implements Question {
        private final double within;

        Near(double within) {
            this.within = within;
        }

        @Override
        public String ask(Run run) {
            if (run.chest != null) {
                return "да";
            }
            ServerWorld level = run.level;
            Book book = Book.of(level);
            long now = level.getTime();
            run.chest = book.nearestOwn(run.who.getBlockPos(), this.within, where -> !book.found((BlockPos)where, ChestWords.FULL, now) && !book.found((BlockPos)where, ChestWords.UNREACHABLE, now) && Box.at((World)level, where) != null);
            return run.chest != null ? "да" : "нет";
        }
    }
}

