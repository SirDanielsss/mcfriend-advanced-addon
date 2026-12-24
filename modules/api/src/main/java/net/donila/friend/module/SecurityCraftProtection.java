package net.donila.friend.module;

import java.util.Map;
import java.util.WeakHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.IntegrationWorld;
import net.donila.friend.talk.Remark;
import net.donila.friend.platform.Platform;

/** Recognises SecurityCraft protection without linking its classes when absent. */
public final class SecurityCraftProtection implements FriendModule {
    private static final String ID = "securitycraft";
    private static final String API = "net.geforcemods.securitycraft.api.";
    private static final String LASER_FIELD = "net.geforcemods.securitycraft.blocks.LaserFieldBlock";
    private static final int PROTECTED = 1;
    private static final int TRAP = 2;
    private static final ClassValue<Integer> CLASSIFICATION = new ClassValue<Integer>() {
        @Override
        protected Integer computeValue(Class<?> type) {
            int flags = 0;
            switch (type.getName()) {
                case API + "IReinforcedBlock":
                case API + "IOwnable":
                case API + "IPasscodeProtected":
                    flags = PROTECTED;
                    break;
                case "net.geforcemods.securitycraft.util.IBlockMine":
                case LASER_FIELD:
                    flags = PROTECTED | TRAP;
                    break;
                default:
                    break;
            }
            for (Class<?> contract : type.getInterfaces()) flags |= CLASSIFICATION.get(contract);
            return type.getSuperclass() == null ? flags : flags | CLASSIFICATION.get(type.getSuperclass());
        }
    };

    private final Map<BoryaEntity, Long> nextWarning = new WeakHashMap<>();

    static void register() {
        if (!Platform.get().isModLoaded(ID)) return;
        FriendModules.define(ID + ".warnings", "true");
        FriendModules.register(ID, ID, SecurityCraftProtection::new);
    }

    public static boolean trap(Object block) {
        return active() && (CLASSIFICATION.get(block.getClass()) & TRAP) != 0;
    }

    public static boolean protectedObject(Object value) {
        return value != null && active() && (CLASSIFICATION.get(value.getClass()) & PROTECTED) != 0;
    }

    public static boolean active() { return FriendModules.enabled(ID); }

    @Override public String id() { return ID; }
    @Override public void serverStarted() { this.nextWarning.clear(); }

    @Override
    public void tick(BoryaEntity borya) {
        if (!FriendModules.option(ID + ".warnings", true) || !IntegrationWorld.interval(borya, 20)
                || !borya.isAlive() || borya.perished() || borya.isSleeping() || borya.inFaint()
                || borya.bubble().say()) return;
        long now = IntegrationWorld.time(borya);
        if (now >= this.nextWarning.getOrDefault(borya, 0L) && IntegrationWorld.nearSecurityTrap(borya)
                && Remark.say2(borya, McFriend.id("securitycraft_trap"), null)) {
            this.nextWarning.put(borya, now + 200);
        }
    }
}
