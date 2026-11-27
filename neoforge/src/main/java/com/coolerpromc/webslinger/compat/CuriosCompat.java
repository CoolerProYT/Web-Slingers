package com.coolerpromc.webslinger.compat;

import com.coolerpromc.webslinger.item.custom.WebShooterItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

public class CuriosCompat {
    public static ItemStack findWornShooter(LivingEntity entity) {
        return CuriosApi.getCuriosInventory(entity)
                .flatMap(inventory -> inventory.findFirstCurio(stack -> stack.getItem() instanceof WebShooterItem))
                .map(SlotResult::stack)
                .orElse(ItemStack.EMPTY);
    }
}
