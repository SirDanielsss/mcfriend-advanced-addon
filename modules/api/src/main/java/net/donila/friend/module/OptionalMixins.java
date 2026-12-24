package net.donila.friend.module;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;

/** Select optional targets before Mixin attempts to resolve their classes. */
public final class OptionalMixins implements IMixinConfigPlugin {
    @Override
    public List<String> getMixins() {
        List<String> mixins = new ArrayList<>();
        for (String handler : Arrays.asList("carry", "handler")) {
            if (present("tschipp.carryon.common." + handler + ".PickupHandler")) {
                mixins.add("CarryOnPickup");
                mixins.add("CarryOnCapture");
                break;
            }
        }
        if (present("io.github.mortuusars.exposure.world.item.camera.Shutter")
                && present("net.donila.friend.mixin.ExposureShutter")) {
            mixins.add("ExposureShutter");
        }
        if (present("net.lopymine.patpat.server.packet.PatPatServerPacketManager")
                && present("net.donila.friend.mixin.PatPatReaction")) {
            mixins.add("PatPatReaction");
        }
        if (present("nx.pingwheel.common.core.ServerCore")
                && present("net.donila.friend.mixin.PingWheelReceiver")) {
            mixins.add("PingWheelReceiver");
        }
        if (present("de.maxhenkel.gravestone.tileentity.GraveStoneTileEntity")
                && present("net.donila.friend.mixin.RecoveryGravePlaced")) {
            mixins.add("RecoveryGravePlaced");
        }
        if (present("de.maxhenkel.corpse.entities.CorpseEntity")
                && present("net.donila.friend.mixin.RecoveryCorpseCreated")) {
            mixins.add("RecoveryCorpseCreated");
        }
        return mixins;
    }

    private static boolean present(String type) {
        try {
            MixinService.getService().getBytecodeProvider().getClassNode(type);
            return true;
        } catch (ClassNotFoundException absent) {
            return false;
        } catch (java.io.IOException failure) {
            throw new IllegalStateException("Cannot read " + type, failure);
        }
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public boolean shouldApplyMixin(String target, String mixin) { return true; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public void preApply(String target, ClassNode node, String name, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String name, IMixinInfo info) {}
}
