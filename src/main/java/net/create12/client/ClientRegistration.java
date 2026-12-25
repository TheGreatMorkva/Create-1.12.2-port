package net.create12.client;

import net.create12.AllBlocks;
import net.create12.AllItems;
import net.create12.Create12;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Регистрация моделей предметов и вспомогательных моделей для TESR.
 */
@Mod.EventBusSubscriber(value = Side.CLIENT, modid = Create12.MODID)
public class ClientRegistration {

	@SubscribeEvent
	public static void registerModels(ModelRegistryEvent event) {
		for (Block block : AllBlocks.ALL) {
			Item item = Item.getItemFromBlock(block);
			ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
		}
		for (Item item : AllItems.ALL)
			ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));

		// вспомогательные модели для TESR: models/item/shaft_half.json и models/item/hand_crank_handle.json
		ModelLoader.registerItemVariants(Item.getItemFromBlock(AllBlocks.CREATIVE_MOTOR),
			new ResourceLocation(Create12.MODID, "shaft_half"));
		ModelLoader.registerItemVariants(Item.getItemFromBlock(AllBlocks.HAND_CRANK),
			new ResourceLocation(Create12.MODID, "hand_crank_handle"));
	}
}
