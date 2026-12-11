package warne.veryloyaltridents.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.TridentItem;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import warne.veryloyaltridents.entity.ItemEntityInterface;
import warne.veryloyaltridents.util.InventoryUtil;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin extends Entity implements ItemEntityInterface {

    @Unique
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

    @Unique
    private PlayerEntity player;

    @Inject(method = "onPlayerCollision", at = @At(value = "HEAD"))
    private void veryloyaltridents$getPlayer(PlayerEntity player, CallbackInfo ci) {
        this.player = player;
    }

    @ModifyArg(method = "onPlayerCollision", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerInventory;insertStack(Lnet/minecraft/item/ItemStack;)Z"))
    private ItemStack veryloyaltridents$returnItemToOriginalSlot2(ItemStack stack) {
        InventoryUtil inventoryUtil = new InventoryUtil(player);
        if (stack.getItem() instanceof TridentItem) {
            if (player.getInventory().getStack(this.veryloyaltridents$getDroppedSlot()).isEmpty()) {
                inventoryUtil.insertStackToCombined(player.getInventory(), this.veryloyaltridents$getDroppedSlot(), stack);
                return new ItemStack(ItemStack.EMPTY.getItem());
            }
        }
        return stack;
    }
}
