package warne.veryloyaltridents.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.TridentItem;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import warne.veryloyaltridents.entity.ItemEntityInterface;
import warne.veryloyaltridents.util.InventoryUtil;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin extends Entity implements ItemEntityInterface {

    private static final TrackedData<Integer> DROPPED_SLOT = DataTracker.registerData(ItemEntity.class, TrackedDataHandlerRegistry.INTEGER);

    public ItemEntityMixin(EntityType<?> type, World world) {
        super(type, world);
    }

    @Inject(method = "initDataTracker", at = @At("TAIL"))
    private void injectedInitDataTracker(CallbackInfo cbi) {
        this.dataTracker.startTracking(DROPPED_SLOT, 0);
    }

    @Override
    public int veryloyaltridents$getDroppedSlot() {
        return this.dataTracker.get(DROPPED_SLOT);
    }

    @Override
    public void veryloyaltridents$setDroppedSlot(int count) {
        this.dataTracker.set(DROPPED_SLOT, count);
    }

    @Redirect(method = "onPlayerCollision", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerInventory;insertStack(Lnet/minecraft/item/ItemStack;)Z"))
    private boolean veryloyaltridents$returnItemToOriginalSlot(PlayerInventory instance, ItemStack stack) {
        InventoryUtil inventoryUtil = new InventoryUtil(instance.player);
        if (stack.getItem() instanceof TridentItem) {
            if (instance.getStack(this.veryloyaltridents$getDroppedSlot()).isEmpty()) {
                return inventoryUtil.insertStackToCombined(instance, this.veryloyaltridents$getDroppedSlot(), stack);
            }
            else if (!instance.getStack(this.veryloyaltridents$getDroppedSlot()).isEmpty()) {
                instance.insertStack(this.veryloyaltridents$getDroppedSlot(), stack);
                return true;
            }
        }
        return instance.insertStack(stack);
    }
}
