package com.bloxfruits.lightv2.mixin;

import com.bloxfruits.lightv2.data.LightPlayerData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MilkBucketItem;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MilkBucketItem.class)
public class MilkBucketItemMixin {
    @Inject(method = "finishUsing", at = @At("HEAD"))
    private void onDrinkMilk(ItemStack stack, World world, LivingEntity user, CallbackInfoReturnable<ItemStack> cir) {
        if (!world.isClient() && user instanceof ServerPlayerEntity player) {
            if (LightPlayerData.get(player).hasLightFruit) {
                LightPlayerData.resetFruit(player);
                player.sendMessage(Text.literal("Năng lực Trái Ánh Sáng đã bị xóa bỏ!").formatted(Formatting.RED), true);
            }
        }
    }
}
