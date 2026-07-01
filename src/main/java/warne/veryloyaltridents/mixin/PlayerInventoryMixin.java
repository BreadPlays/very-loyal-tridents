package warne.veryloyaltridents.mixin;

import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.TridentItem;
import net.minecraft.text.Text;
import net.minecraft.util.Nameable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import warne.veryloyaltridents.entity.ItemEntityInterface;
import warne.veryloyaltridents.util.InventoryUtil;

@Mixin(PlayerInventory.class)
public abstract class PlayerInventoryMixin implements Inventory, Nameable {

    @Shadow
    @Final
    public PlayerEntity player;

    @Redirect(method = "dropAll", at = @At(value = "INVOKE", target = "net/minecraft/entity/player/PlayerEntity.dropItem (Lnet/minecraft/item/ItemStack;ZZ)Lnet/minecraft/entity/ItemEntity;"))
    private ItemEntity veryloyaltidents$saveDroppedItemSlot(PlayerEntity player, ItemStack stack, boolean throwRandomly, boolean retainOwnership) {
        ItemEntity itemEntity = player.dropItem(stack, throwRandomly, retainOwnership);
        if (itemEntity != null) {
            if (itemEntity.getStack().getItem() instanceof TridentItem) {
                InventoryUtil inventoryUtil = new InventoryUtil(this.player);
                ((ItemEntityInterface) itemEntity).veryloyaltridents$setDroppedSlot(inventoryUtil.getSlotWithStackFromCombinedInventory(stack));
            }
        }

        return itemEntity;
    }
}
