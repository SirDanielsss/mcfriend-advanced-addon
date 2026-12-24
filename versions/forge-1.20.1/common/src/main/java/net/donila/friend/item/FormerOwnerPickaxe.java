package net.donila.friend.item;

import net.donila.friend.skills.MineProgress;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class FormerOwnerPickaxe {
    private static final String MARK = "mcfriend_kirka_hozyaiki";
    public static final int BLOCK = 40;
    public static final int CRACKLE = 5;

    private FormerOwnerPickaxe() {
    }

    public static ItemStack newName() {
        ItemStack s = new ItemStack(Items.WOODEN_PICKAXE);
        s.setHoverName(Component.translatable("item.mcfriend.former_owner_pickaxe"));
        ListTag lore = new ListTag();
        lore.add(StringTag.valueOf(Component.Serializer.toJson(
            Component.translatable("item.mcfriend.former_owner_pickaxe.lore")
                .withStyle(style -> style.withColor(ChatFormatting.GRAY).withItalic(false))
        )));
        s.getOrCreateTagElement("display").put("Lore", lore);
        s.getOrCreateTag().putBoolean(MARK, true);
        s.setDamageValue(Math.max(0, s.getMaxDamage() - 40));
        return s;
    }

    public static boolean she(ItemStack s) {
        if (!s.isEmpty() && s.is(Items.WOODEN_PICKAXE)) {
            CompoundTag d3 = s.getTag();
            return d3 != null && d3.getBoolean(MARK);
        } else {
            return false;
        }
    }

    public static boolean hid(ItemStack s) {
        return she(s) && !MineProgress.take("к1");
    }

    public static int remained(ItemStack s) {
        return s.getMaxDamage() - s.getDamageValue();
    }
}
