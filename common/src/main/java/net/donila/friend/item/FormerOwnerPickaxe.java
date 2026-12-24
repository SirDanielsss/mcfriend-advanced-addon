package net.donila.friend.item;

import java.util.List;
import net.donila.friend.skills.MineProgress;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;

public final class FormerOwnerPickaxe {
    private static final String MARK = "mcfriend_kirka_hozyaiki";
    public static final int BLOCK = 40;
    public static final int CRACKLE = 5;

    private FormerOwnerPickaxe() {
    }

    public static ItemStack newName() {
        ItemStack s = new ItemStack(Items.WOODEN_PICKAXE);
        s.set(DataComponents.ITEM_NAME, Component.translatable("item.mcfriend.former_owner_pickaxe"));
        s.set(
            DataComponents.LORE,
            new ItemLore(
                List.of(Component.translatable("item.mcfriend.former_owner_pickaxe.lore").withStyle(style -> style.withColor(ChatFormatting.GRAY).withItalic(false)))
            )
        );
        CompoundTag mark = new CompoundTag();
        mark.putBoolean("mcfriend_kirka_hozyaiki", true);
        s.set(DataComponents.CUSTOM_DATA, CustomData.of(mark));
        s.setDamageValue(Math.max(0, s.getMaxDamage() - 40));
        return s;
    }

    public static boolean she(ItemStack s) {
        if (!s.isEmpty() && s.is(Items.WOODEN_PICKAXE)) {
            CustomData d3 = (CustomData)s.get(DataComponents.CUSTOM_DATA);
            return d3 != null && d3.copyTag().getBoolean("mcfriend_kirka_hozyaiki");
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
