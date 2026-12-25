package net.create12;

import net.create12.item.ItemWrench;
import net.minecraft.item.Item;

public class AllItems {

	public static final ItemWrench WRENCH = named(new ItemWrench(), "wrench");

	public static final Item ANDESITE_ALLOY = named(new Item().setCreativeTab(CreateTab.INSTANCE), "andesite_alloy");

	public static final Item[] ALL = { WRENCH, ANDESITE_ALLOY };

	private static <T extends Item> T named(T item, String name) {
		item.setRegistryName(Create12.MODID, name);
		item.setUnlocalizedName(Create12.MODID + "." + name);
		return item;
	}
}
