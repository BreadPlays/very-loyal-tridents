package warne.veryloyaltridents.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.TridentItem;
import net.minecraft.util.Nameable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import warne.veryloyaltridents.entity.ItemEntityInterface;
import warne.veryloyaltridents.util.InventoryUtil;

@Mixin(PlayerInventory.class)
public abstract class PlayerInventoryMixin implements Inventory, Nameable {

    @WrapOperation(method = "dropAll", at = @At(value = "INVOKE", target = "net/minecraft/entity/player/PlayerEntity.dropItem (Lnet/minecraft/item/ItemStack;ZZ)Lnet/minecraft/entity/ItemEntity;"))
    private ItemEntity veryloyaltridents$saveDroppedItemSlot(PlayerEntity instance, ItemStack stack, boolean throwRandomly, boolean retainOwnership, Operation<ItemEntity> original) {
        ItemEntity itemEntity = original.call(instance, stack, throwRandomly, retainOwnership);
        if (itemEntity != null) {
            if (itemEntity.getStack().getItem() instanceof TridentItem) {
                InventoryUtil inventoryUtil = new InventoryUtil(instance);
                ((ItemEntityInterface) itemEntity).veryloyaltridents$setDroppedSlot(inventoryUtil.getSlotWithStackFromCombinedInventory(stack));
            }
        }

        return itemEntity;
    }
}
