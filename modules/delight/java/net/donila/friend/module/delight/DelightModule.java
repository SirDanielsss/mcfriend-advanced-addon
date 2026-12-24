package net.donila.friend.module.delight;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.module.FriendModule;
import net.donila.friend.module.FriendModules;
import net.donila.friend.talk.Remark;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class DelightModule implements FriendModule {
    private static final String ID = "farmersdelight";
    private static final TagKey<Block> WILD = blockTag("wild_crops");
    private static final TagKey<Block> PIE = blockTag("pies");
    private static final TagKey<Block> FEAST = blockTag("feasts");
    private static final TagKey<Block> KNIFE_HARVEST = blockTag("mineable/knife");
    private static final TagKey<Item> KNIFE = TagKey.create(Registries.ITEM,
        ResourceLocation.tryParse("farmersdelight:tools/knives"));
    private static Interaction interaction;

    public interface Interaction {
        boolean perform(BoryaEntity borya, ServerLevel level, BlockPos pos, ItemStack tool);
    }

    public static void register(Interaction nativeInteraction) {
        FriendModules.register(ID, ID, () -> {
            interaction = nativeInteraction;
            return new DelightModule();
        });
    }

    @Override public String id() { return ID; }

    private static TagKey<Block> blockTag(String name) {
        return TagKey.create(Registries.BLOCK, ResourceLocation.tryParse(ID + ":" + name));
    }

    public static boolean tomato(BlockState state) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return ID.equals(id.getNamespace()) && switch (id.getPath()) {
            case "tomatoes", "budding_tomatoes", "tomatoes_on_rope" -> true;
            default -> false;
        };
    }

    public static boolean ripeTomato(BlockState state) {
        return FriendModules.enabled(ID) && FriendModules.option(ID + ".tomatoes", true)
            && tomato(state) && state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state);
    }

    public static boolean wild(BlockState state) {
        return FriendModules.enabled(ID) && FriendModules.option(ID + ".wildCrops", true) && state.is(WILD);
    }

    public static boolean knifeRequired(BlockState state) {
        return state.is(KNIFE_HARVEST);
    }

    public static boolean knife(ItemStack stack) {
        return stack.is(KNIFE);
    }

    public static boolean protectedFood(BlockState state) {
        return FriendModules.enabled(ID) && (state.is(PIE) || state.is(FEAST));
    }

    public static boolean act(BoryaEntity who, ServerLevel level, BlockPos pos, ItemStack tool) {
        if (interaction == null || !FriendModules.enabled(ID)) return false;
        return interaction.perform(who, level, pos, tool);
    }

    @Override
    public void tick(BoryaEntity who) {
        if (who.tickCount % 100 != 0 || !who.tasks().withoutDoes() || who.bubble().say()
                || who.getTarget() != null || who.isSleeping() || who.inFaint() || who.runsAwayNow()) return;
        BlockPos origin = who.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-2, -1, -2), origin.offset(2, 1, 2))) {
            if (!who.level().hasChunkAt(pos)) continue;
            BlockState frame = who.level().getBlockState(pos);
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(frame.getBlock());
            if (!ID.equals(id.getNamespace())) continue;
            String line = frame.is(PIE) ? "delight_pie" : frame.is(FEAST) ? "delight_feast" :
                ("stove".equals(id.getPath()) || "cooking_pot".equals(id.getPath())) ? "delight_pot" : null;
            if (line != null && Remark.say2(who, McFriend.id(line), null)) {
                who.eyes().feet(Vec3.atCenterOf(pos), true);
                return;
            }
        }
    }

    public static boolean ate(BoryaEntity who, ItemStack portion) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(portion.getItem());
        if (!FriendModules.enabled(ID) || !FriendModules.option(ID + ".food", true) || !ID.equals(id.getNamespace())) return false;
        String line = id.getPath().contains("stew") ? "delight_stew"
            : id.getPath().contains("soup") ? "delight_soup" : "delight_meal";
        say(who, line);
        who.diary().write(who.level().getGameTime(), "поел", "", portion.getHoverName().getString(), 1, "Farmer’s Delight");
        return true;
    }

    public static void say(BoryaEntity who, String line) {
        Remark.say2(who, McFriend.id(line), null);
    }
}
