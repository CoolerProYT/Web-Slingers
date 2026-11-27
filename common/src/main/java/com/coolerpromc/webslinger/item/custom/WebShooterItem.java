package com.coolerpromc.webslinger.item.custom;

import com.coolerpromc.webslinger.component.ModDataComponents;
import com.coolerpromc.webslinger.item.ModItems;
import com.coolerpromc.webslinger.platform.Services;
import com.coolerpromc.webslinger.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

public class WebShooterItem extends Item {
    public static final int RELOAD_COOLDOWN = 20;
    private static final int BAR_COLOR = 0xDDE3EE;

    public WebShooterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        return refill(level, player, player.getItemInHand(hand));
    }

    public static InteractionResult refill(Level level, Player player, ItemStack shooter) {
        if (player.getCooldowns().isOnCooldown(shooter)) {
            return InteractionResult.PASS;
        }

        if (ModDataComponents.getFluid(shooter) >= ModDataComponents.MAX_FLUID) {
            if (!level.isClientSide()) {
                player.sendOverlayMessage(Component.translatable("message.webslinger.full"));
            }
            return InteractionResult.FAIL;
        }

        ItemStack cartridge = findCartridge(player);
        if (cartridge == null && !player.hasInfiniteMaterials()) {
            if (level instanceof ServerLevel server) {
                player.sendOverlayMessage(Component.translatable("message.webslinger.no_cartridge"));
                server.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.WEB_EMPTY.get(), SoundSource.PLAYERS, 0.8F, 0.8F);
            }
            return InteractionResult.FAIL;
        }

        if (level instanceof ServerLevel server) {
            if (cartridge != null && !player.hasInfiniteMaterials()) {
                cartridge.shrink(1);
            }
            ModDataComponents.setFluid(shooter, ModDataComponents.MAX_FLUID);
            server.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.RELOAD.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            player.getCooldowns().addCooldown(shooter, RELOAD_COOLDOWN);
        }
        return InteractionResult.SUCCESS;
    }

    private static @Nullable ItemStack findCartridge(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(ModItems.WEB_FLUID_CARTRIDGE.get())) {
                return stack;
            }
        }
        return null;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return ModDataComponents.getFluid(stack) < ModDataComponents.MAX_FLUID;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * ModDataComponents.getFluid(stack) / ModDataComponents.MAX_FLUID);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable("tooltip.webslinger.web_fluid", ModDataComponents.getFluid(stack), ModDataComponents.MAX_FLUID).withStyle(ChatFormatting.WHITE));
        builder.accept(Component.translatable("tooltip.webslinger.web_shooter.wear").withStyle(ChatFormatting.GRAY));
        builder.accept(Component.translatable("tooltip.webslinger.web_shooter.swing").withStyle(ChatFormatting.GRAY));
        builder.accept(Component.translatable("tooltip.webslinger.web_shooter.zip").withStyle(ChatFormatting.GRAY));
        builder.accept(Component.translatable("tooltip.webslinger.web_shooter.reload").withStyle(ChatFormatting.GRAY));
    }

    public static ItemStack getEquipped(Player player) {
        ItemStack main = player.getMainHandItem();
        if (main.getItem() instanceof WebShooterItem) {
            return main;
        }
        ItemStack off = player.getOffhandItem();
        if (off.getItem() instanceof WebShooterItem) {
            return off;
        }
        return getWorn(player);
    }

    public static ItemStack getWorn(Player player) {
        return Services.ACCESSORIES.findWornShooter(player);
    }

    public static boolean showsOnWrist(Player player, HumanoidArm arm) {
        return !getEquipped(player).isEmpty();
    }

    public static boolean hasFluid(Player player, ItemStack shooter, int cost) {
        return player.hasInfiniteMaterials() || ModDataComponents.getFluid(shooter) >= cost;
    }
}
