/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.function.Consumer;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Parcel;
import net.minecraft.block.BarrelBlock;
import net.minecraft.block.ChestBlock;
import net.minecraft.inventory.Inventory;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

final class ToTheChest {
    static final int WILL_REACH = 1200;
    static final int PAUSE = 10;
    private BlockPos chest;
    private int step2;
    private int pause;
    private int began;
    private final Parcel parcel = new Parcel();

    ToTheChest() {
    }

    void began2(BoryaEntity who, BlockPos chest) {
        this.chest = chest;
        this.step2 = 0;
        this.pause = 0;
        this.began = who.age;
        this.parcel.reset();
    }

    BlockPos chest() {
        return this.chest;
    }

    Result tick(ServerWorld world3, BoryaEntity who, Consumer<Inventory> task2) {
        if (this.chest == null) {
            return Result.NOT_STEPPED_TO;
        }
        if (this.step2 == 0) {
            double dz;
            double dx = who.getX() - ((double)this.chest.getX() + 0.5);
            if (Math.hypot(dx, dz = who.getZ() - ((double)this.chest.getZ() + 0.5)) <= 1.8 && Math.abs(who.getY() - (double)this.chest.getY()) < 2.5) {
                this.stop(who);
                // Бочку тоже: HouseholdChests.foundChest (семена, мотыга, корм, ножницы) выбирает и сундук, и бочку.
                if (!(world3.getBlockState(this.chest).getBlock() instanceof ChestBlock) && !(world3.getBlockState(this.chest).getBlock() instanceof BarrelBlock)
                    || Box.at((World)world3, this.chest) == null) {
                    return Result.NOT_STEPPED_TO;
                }
                Box.open((World)world3, this.chest);
                Gaze.eye3(who, Vec3d.ofCenter((Vec3i)this.chest));
                this.step2 = 1;
                this.pause = 10;
                return Result.GO;
            }
            if (who.age - this.began > 1200) {
                return Result.NOT_STEPPED_TO;
            }
            this.parcel.toward(who, this.chest, Vec3d.ofCenter((Vec3i)this.chest), 1.5);
            return Result.GO;
        }
        Gaze.eye3(who, Vec3d.ofCenter((Vec3i)this.chest));
        if (this.pause > 0) {
            --this.pause;
            return Result.GO;
        }
        if (this.step2 == 1) {
            Inventory boxN = Box.at((World)world3, this.chest);
            if (boxN != null) {
                task2.accept(boxN);
                boxN.markDirty();
                who.bag().markDirty();
            }
            who.swingHand(Hand.MAIN_HAND);
            this.step2 = 2;
            this.pause = 10;
            return Result.GO;
        }
        Box.close((World)world3, this.chest);
        this.step2 = 3;
        return Result.READY;
    }

    void closes2(ServerWorld world3) {
        if (this.chest != null && (this.step2 == 1 || this.step2 == 2)) {
            Box.close((World)world3, this.chest);
        }
        this.step2 = 0;
    }

    void stop(BoryaEntity who) {
        if (this.parcel.go2(who)) {
            who.stop();
        }
    }

    static enum Result {
        GO,
        READY,
        NOT_STEPPED_TO;

    }
}

