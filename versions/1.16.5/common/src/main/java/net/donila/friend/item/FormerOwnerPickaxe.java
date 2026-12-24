/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.item;
import net.minecraft.nbt.NbtString;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.TranslatableText;

import java.util.List;
import net.donila.friend.skills.MineProgress;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class FormerOwnerPickaxe {
    private static final String MARK = "mcfriend_kirka_hozyaiki";
    public static final int BLOCK = 40;
    public static final int CRACKLE = 5;

    private FormerOwnerPickaxe() {
    }

    public static ItemStack newName() {
        ItemStack s = new ItemStack((ItemConvertible)Items.WOODEN_PICKAXE);
        s.setCustomName(new TranslatableText("item.mcfriend.former_owner_pickaxe"));
        NbtList lore = new NbtList();
        lore.add(NbtString.of(Text.Serializer.toJson(new TranslatableText("item.mcfriend.former_owner_pickaxe.lore").styled(style -> style.withColor(Formatting.GRAY).withItalic(Boolean.valueOf(false))))));
        NbtCompound display = s.getOrCreateTag().getCompound("display");
        display.put("Lore", lore);
        s.getOrCreateTag().put("display", display);
        s.getOrCreateTag().putBoolean(MARK, true);
        s.setDamage(Math.max(0, s.getMaxDamage() - 40));
        return s;
    }

    public static boolean she(ItemStack s) {
        if (s.isEmpty() || !((s.getItem() == Items.WOODEN_PICKAXE))) {
            return false;
        }
        return s.getOrCreateTag().getBoolean(MARK);
    }

    public static boolean hid(ItemStack s) {
        return FormerOwnerPickaxe.she(s) && !MineProgress.take("к1");
    }

    public static int remained(ItemStack s) {
        return s.getMaxDamage() - s.getDamage();
    }
}

