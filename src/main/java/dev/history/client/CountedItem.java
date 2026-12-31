package dev.history.client;

import net.minecraft.item.Item;
import net.minecraft.item.Items;

public enum CountedItem {
    PEARL("Эндер перлы", Items.ENDER_PEARL),
    GAPPLE("Гэпплы", Items.GOLDEN_APPLE),
    CHARKA("Чарки", Items.ENCHANTED_GOLDEN_APPLE),
    TOTEM("Тотемы", Items.TOTEM_OF_UNDYING),
    XP("Опыт", Items.EXPERIENCE_BOTTLE),
    CHORUS("Хорусы", Items.CHORUS_FRUIT);

    public final String title;
    public final Item item;
    public boolean enabled = true;

    CountedItem(String title, Item item) {
        this.title = title;
        this.item = item;
    }
}
