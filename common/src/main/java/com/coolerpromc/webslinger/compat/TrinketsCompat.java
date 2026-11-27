package com.coolerpromc.webslinger.compat;

import com.coolerpromc.webslinger.item.custom.WebShooterItem;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.TrinketsApi;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class TrinketsCompat {
    public static ItemStack findWornShooter(LivingEntity entity) {
        return TrinketsApi.getAttachment(entity).findFirst(stack -> stack.getItem() instanceof WebShooterItem).map(TrinketSlotAccess::get).orElse(ItemStack.EMPTY);
    }
}
