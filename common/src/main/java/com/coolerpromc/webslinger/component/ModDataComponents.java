package com.coolerpromc.webslinger.component;

import com.coolerpromc.webslinger.platform.Services;
import com.coolerpromc.webslinger.platform.util.RegistryHandler;
import com.mojang.serialization.Codec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.ItemStack;

public class ModDataComponents {
    public static final int MAX_FLUID = 100;

    public static final RegistryHandler.Components<Integer> WEB_FLUID = Services.REGISTRY.registerDataComponent("web_fluid", builder -> builder.persistent(Codec.intRange(0, MAX_FLUID)).networkSynchronized(ByteBufCodecs.VAR_INT));

    public static int getFluid(ItemStack stack) {
        return stack.getOrDefault(WEB_FLUID.get(), MAX_FLUID);
    }

    public static void setFluid(ItemStack stack, int fluid) {
        stack.set(WEB_FLUID.get(), Math.clamp(fluid, 0, MAX_FLUID));
    }

    public static void load() {
    }
}
