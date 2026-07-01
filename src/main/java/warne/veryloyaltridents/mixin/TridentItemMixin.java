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
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import warne.veryloyaltridents.entity.TridentEntityInterface;
import warne.veryloyaltridents.util.InventoryUtil;

@Mixin(TridentItem.class)
public abstract class TridentItemMixin extends Item implements Vanishable {

    public TridentItemMixin(Settings settings) {
        super(settings);
    }

    @Redirect(method = "onStoppedUsing", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnEntity(Lnet/minecraft/entity/Entity;)Z"))
    public boolean veryloyaltridents$setThrownSlot(World instance, Entity entity) {
        if (entity instanceof TridentEntity tridentEntity) {
            TridentEntityInterface tridentEntityInterface = (TridentEntityInterface) tridentEntity;
            TridentEntityAccessor tridentEntityAccessor = (TridentEntityAccessor) tridentEntity;
            if (tridentEntity.getOwner() != null && tridentEntity.getOwner() instanceof PlayerEntity player) {
                InventoryUtil inventoryUtil = new InventoryUtil(player);
                tridentEntityInterface.veryloyaltridents$setThrownSlot(inventoryUtil.getSlotWithStackFromCombinedInventory(tridentEntityAccessor.veryloyaltridents$asItemStack()));
            }
        }
        return instance.spawnEntity(entity);
    }
}
