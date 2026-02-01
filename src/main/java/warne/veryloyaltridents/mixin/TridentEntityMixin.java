package warne.veryloyaltridents.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import warne.veryloyaltridents.entity.TridentEntityInterface;

@Mixin(TridentEntity.class)
public abstract class TridentEntityMixin extends PersistentProjectileEntity implements TridentEntityInterface {

    @Unique
    private static final TrackedData<Integer> THROWN_SLOT = DataTracker.registerData(TridentEntity.class, TrackedDataHandlerRegistry.INTEGER);

    protected TridentEntityMixin(EntityType<? extends PersistentProjectileEntity> entityType, World world) {
        super(entityType, world);
    }

    @Inject(method = "initDataTracker", at = @At("TAIL"))
    private void injectedInitDataTracker(CallbackInfo cbi) {
        this.dataTracker.startTracking(THROWN_SLOT, 0);
    }

    @Override
    public int getThrownSlot() {
        return this.dataTracker.get(THROWN_SLOT);
    }

    @Override
    public void setThrownSlot(int count) {
        this.dataTracker.set(THROWN_SLOT, count);
    }

    @Inject(method = "tryPickup", at = @At("HEAD"), cancellable = true)
    private void enchantify$returnToOriginalSlot(PlayerEntity player, CallbackInfoReturnable<Boolean> cir) {
        if (this.pickupType == PickupPermission.ALLOWED) {
            if (player.getInventory().getStack(this.getThrownSlot()).isEmpty() && player == this.getOwner()) {
                player.getInventory().setStack(this.getThrownSlot(), this.asItemStack());
                cir.setReturnValue(true);
            } else if (!player.getInventory().getStack(this.getThrownSlot()).isEmpty() && player == this.getOwner()) {
                player.getInventory().insertStack(this.asItemStack());
                cir.setReturnValue(true);
            } else {
                cir.setReturnValue(false);
            }
        } else if (this.pickupType == PickupPermission.CREATIVE_ONLY) {
            cir.setReturnValue(player.getAbilities().creativeMode);
        } else {
            if (this.isNoClip() && this.isOwner(player)) {
                if (player.getInventory().getStack(this.getThrownSlot()).isEmpty() && player == this.getOwner()) {
                    player.getInventory().setStack(this.getThrownSlot(), this.asItemStack());
                    cir.setReturnValue(true);
                } else if (!player.getInventory().getStack(this.getThrownSlot()).isEmpty() && player == this.getOwner()) {
                    player.getInventory().insertStack(this.asItemStack());
                    cir.setReturnValue(true);
                } else {
                    cir.setReturnValue(false);
                }
            }
        }
        cir.cancel();
    }
}