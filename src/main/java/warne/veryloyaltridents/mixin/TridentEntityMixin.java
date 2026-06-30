package warne.veryloyaltridents.mixin;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import warne.veryloyaltridents.entity.TridentEntityInterface;

@Mixin(TridentEntity.class)
public abstract class TridentEntityMixin extends PersistentProjectileEntity implements TridentEntityInterface {

    @Shadow
    public abstract boolean isOwnerAlive();

    @Unique
    private static final TrackedData<Integer> THROWN_SLOT = DataTracker.registerData(TridentEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> HAS_OWNER_DIED = DataTracker.registerData(TridentEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    protected TridentEntityMixin(EntityType<? extends PersistentProjectileEntity> entityType, World world) {
        super(entityType, world);
    }

    @Inject(method = "initDataTracker", at = @At("TAIL"))
    private void injectedInitDataTracker(CallbackInfo cbi) {
        this.dataTracker.startTracking(THROWN_SLOT, 0);
        this.dataTracker.startTracking(HAS_OWNER_DIED, false);
    }

    @Override
    public int getThrownSlot() {
        return this.dataTracker.get(THROWN_SLOT);
    }

    @Override
    public void setThrownSlot(int count) {
        this.dataTracker.set(THROWN_SLOT, count);
    }

    @Override
    public boolean hasOwnerDied() {
        return this.dataTracker.get(HAS_OWNER_DIED);
    }

    @Override
    public void setHasOwnerDied(boolean hasOwnerDied) {
        this.dataTracker.set(HAS_OWNER_DIED, hasOwnerDied);
    }

    @Inject(method = "tryPickup", at = @At("HEAD"), cancellable = true)
    private void veryloyaltridents$returnToOriginalSlot(PlayerEntity player, CallbackInfoReturnable<Boolean> cir) {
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

    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/projectile/TridentEntity;dropStack(Lnet/minecraft/item/ItemStack;F)Lnet/minecraft/entity/ItemEntity;"))
    private ItemEntity veryloyaltridents$doNotDropStack(TridentEntity instance, ItemStack itemStack, float v) {
        if (!this.hasOwnerDied()) {
            this.setVelocity(this.getVelocity().multiply(-0.01, -0.1, -0.01));
            this.setHasOwnerDied(true);
        }
        else {
            this.setHasOwnerDied(false);
        }
        return null;
    }

    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/projectile/TridentEntity;discard()V"))
    private void veryloyaltridents$fallInsteadOfDiscard(TridentEntity instance) {
    }
}