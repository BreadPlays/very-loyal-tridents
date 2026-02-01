package warne.veryloyaltridents.util;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;

public class InventoryUtil {

    public final PlayerEntity player;
    private final PlayerInventory playerInventory;

    public InventoryUtil(PlayerEntity player) {
        this.player = player;
        this.playerInventory = player.getInventory();
    }

    // main.size(): 36
    // armor.size(): 4
    // offhand.size(): 1

    public int getSlotWithStackFromCombinedInventory(ItemStack stack) {
        for(int i = 0; i < playerInventory.main.size()+playerInventory.armor.size()+playerInventory.offHand.size(); ++i) {
            if (i < playerInventory.main.size() && (!playerInventory.main.get(i).isEmpty() && ItemStack.canCombine(stack, playerInventory.main.get(i)))) {
                return i;
            }
            else if (i >= playerInventory.main.size() && i < playerInventory.main.size()+playerInventory.armor.size() && (!playerInventory.armor.get(i-playerInventory.main.size()).isEmpty() && ItemStack.canCombine(stack, playerInventory.armor.get(i-playerInventory.main.size())))) {
                return i;
            }

            else if (i >= playerInventory.main.size()+playerInventory.armor.size() && i < playerInventory.main.size()+playerInventory.armor.size()+playerInventory.offHand.size() && (!playerInventory.offHand.get(i-(playerInventory.main.size()+playerInventory.armor.size())).isEmpty() && ItemStack.canCombine(stack, playerInventory.offHand.get(i-(playerInventory.main.size()+playerInventory.armor.size()))))) {
                return i;
            }

        }

        return -1;
    }
}
