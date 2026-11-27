package com.coolerpromc.webslinger.item;

import com.coolerpromc.webslinger.platform.Services;
import com.coolerpromc.webslinger.platform.util.RegistryHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;

public class ModCreativeTabs {
    public static final RegistryHandler<CreativeModeTab, CreativeModeTab> WEB_SLINGER_TAB = Services.REGISTRY.registerCreativeTab("web_slinger", ModItems.WEB_SHOOTER::toStack, Component.translatable("creativetab.webslinger"),
            (output, parameters) -> {
                output.accept(ModItems.WEB_SHOOTER);
                output.accept(ModItems.WEB_FLUID_CARTRIDGE);
            });

    public static void load() {
    }
}
