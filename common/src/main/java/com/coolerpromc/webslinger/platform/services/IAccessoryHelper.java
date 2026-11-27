package com.coolerpromc.webslinger.platform.services;

import com.coolerpromc.webslinger.compat.TrinketsCompat;
import com.coolerpromc.webslinger.platform.Services;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public interface IAccessoryHelper {
    String TRINKETS_MODID = "trinkets_updated";

    ItemStack findWornShooter(LivingEntity entity);

    default ItemStack findWornShooterCommon(LivingEntity entity){
        return Services.PLATFORM.isModLoaded(TRINKETS_MODID) ? TrinketsCompat.findWornShooter(entity) : ItemStack.EMPTY;
    }
}
