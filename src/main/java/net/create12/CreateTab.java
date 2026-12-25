package net.create12;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;

public class CreateTab extends CreativeTabs {

	public static final CreateTab INSTANCE = new CreateTab();

	private CreateTab() {
		super("create");
	}

	@Override
	public ItemStack getTabIconItem() {
		return new ItemStack(AllBlocks.COGWHEEL);
	}
}
