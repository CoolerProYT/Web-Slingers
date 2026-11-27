package com.coolerpromc.webslinger.platform;

import com.coolerpromc.webslinger.compat.CuriosCompat;
import com.coolerpromc.webslinger.platform.services.IAccessoryHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class NeoForgeAccessoryHelper implements IAccessoryHelper {
    @Override
    public ItemStack findWornShooter(LivingEntity entity) {
        if (Services.PLATFORM.isModLoaded("curios")) {
            ItemStack curio = CuriosCompat.findWornShooter(entity);
            if (!curio.isEmpty()) {
                return curio;
            }
        }
        return findWornShooterCommon(entity);
    }
}
