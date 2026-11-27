package com.coolerpromc.webslinger.datagen;

import com.coolerpromc.webslinger.Constants;
import com.coolerpromc.webslinger.item.ModItems;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.renderer.item.EmptyModel;
import net.minecraft.client.renderer.item.properties.select.DisplayContext;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;

import java.util.List;

public class ModModelProvider extends ModelProvider {
    public ModModelProvider(PackOutput output) {
        super(output, Constants.MODID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        Identifier shooter = ModelTemplates.FLAT_ITEM.create(ModItems.WEB_SHOOTER.get(), TextureMapping.layer0(ModItems.WEB_SHOOTER.get()), itemModels.modelOutput);
        itemModels.itemModelOutput.accept(ModItems.WEB_SHOOTER.get(), ItemModelUtils.select(new DisplayContext(), ItemModelUtils.plainModel(shooter),
                ItemModelUtils.when(List.of(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, ItemDisplayContext.FIRST_PERSON_LEFT_HAND, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, ItemDisplayContext.THIRD_PERSON_LEFT_HAND), new EmptyModel.Unbaked())));

        itemModels.generateFlatItem(ModItems.WEB_FLUID_CARTRIDGE.get(), ModelTemplates.FLAT_ITEM);
    }
}
