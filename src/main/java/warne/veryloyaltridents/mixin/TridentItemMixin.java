package warne.veryloyaltridents.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.TridentItem;
import net.minecraft.item.Vanishable;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import warne.veryloyaltridents.entity.TridentEntityInterface;
import warne.veryloyaltridents.util.InventoryUtil;

@Mixin(TridentItem.class)
public abstract class TridentItemMixin extends Item implements Vanishable {

    @Unique
    private ItemStack stack;

    @Unique
    private LivingEntity user;

    public TridentItemMixin(Settings settings) {
        super(settings);
    }

    @Inject(method = "onStoppedUsing", at = @At(value = "HEAD"))
    private void veryloyaltridents$getStack(ItemStack stack, World world, LivingEntity user, int remainingUseTicks, CallbackInfo ci) {
        this.stack = stack;
    }

    @Inject(method = "onStoppedUsing", at = @At(value = "HEAD"))
    private void veryloyaltridents$getUser(ItemStack stack, World world, LivingEntity user, int remainingUseTicks, CallbackInfo ci) {
        this.user = user;
    }

    @ModifyArg(method = "onStoppedUsing", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnEntity(Lnet/minecraft/entity/Entity;)Z"))
    public Entity veryloyaltridents$setThrownSlot(Entity entity) {
        if (entity instanceof TridentEntity tridentEntity) {
            TridentEntityInterface tridentEntityInterface = (TridentEntityInterface) tridentEntity;
            if (user != null && user instanceof PlayerEntity player) {
                InventoryUtil inventoryUtil = new InventoryUtil(player);
                tridentEntityInterface.setThrownSlot(inventoryUtil.getSlotWithStackFromCombinedInventory(stack));
            }
        }
        return entity;
    }
}
