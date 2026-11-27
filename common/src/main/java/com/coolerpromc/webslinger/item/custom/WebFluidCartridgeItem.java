package com.coolerpromc.webslinger.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class WebFluidCartridgeItem extends Item {
    public WebFluidCartridgeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack shooter = WebShooterItem.getEquipped(player);
        if (shooter.isEmpty()) {
            return InteractionResult.PASS;
        }
        return WebShooterItem.refill(level, player, shooter);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable("tooltip.webslinger.web_fluid_cartridge").withStyle(ChatFormatting.GRAY));
    }
}
