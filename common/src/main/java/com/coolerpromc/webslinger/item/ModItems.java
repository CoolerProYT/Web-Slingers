package com.coolerpromc.webslinger.item;

import com.coolerpromc.webslinger.item.custom.WebFluidCartridgeItem;
import com.coolerpromc.webslinger.item.custom.WebShooterItem;
import com.coolerpromc.webslinger.platform.Services;
import com.coolerpromc.webslinger.platform.util.RegistryHandler;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public class ModItems {
    public static final RegistryHandler.Items<WebShooterItem> WEB_SHOOTER = Services.REGISTRY.registerItem("web_shooter", WebShooterItem::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final RegistryHandler.Items<WebFluidCartridgeItem> WEB_FLUID_CARTRIDGE = Services.REGISTRY.registerItem("web_fluid_cartridge", WebFluidCartridgeItem::new, new Item.Properties().stacksTo(16));

    public static void load() {
    }
}
