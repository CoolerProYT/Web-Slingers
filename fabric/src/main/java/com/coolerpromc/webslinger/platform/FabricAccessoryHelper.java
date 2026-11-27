package com.coolerpromc.webslinger.platform;

import com.coolerpromc.webslinger.platform.services.IAccessoryHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class FabricAccessoryHelper implements IAccessoryHelper {
    @Override
    public ItemStack findWornShooter(LivingEntity entity) {
        return findWornShooterCommon(entity);
    }
}
