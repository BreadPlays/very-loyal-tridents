package warne.veryloyaltridents.util;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;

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

    public boolean insertStackToCombined(PlayerInventory playerInventory, int slot, ItemStack stack) {
        int mainSize = playerInventory.main.size();
        int armorSize = playerInventory.armor.size();
        int offHandSize = playerInventory.offHand.size();
        int combinedSize = mainSize + armorSize + offHandSize;
        if (stack.isEmpty()) {
            return false;
        } else {
            try {
                if (stack.isDamaged()) {
                    if (slot == -1) {
                        slot = playerInventory.getEmptySlot();
                    }

                    if (slot >= 0) {
                        if (slot < combinedSize-armorSize-offHandSize) {
                            playerInventory.main.set(slot, stack.copyAndEmpty());
                            playerInventory.main.get(slot).setBobbingAnimationTime(5);
                        } else if (slot < combinedSize-offHandSize) {
                            playerInventory.armor.set(slot-mainSize, stack.copyAndEmpty());
                            playerInventory.armor.get(slot-mainSize).setBobbingAnimationTime(5);
                        } else if (slot < combinedSize) {
                            playerInventory.offHand.set(slot-mainSize-armorSize, stack.copyAndEmpty());
                            playerInventory.offHand.get(slot-mainSize-armorSize).setBobbingAnimationTime(5);
                        } else {
                            playerInventory.insertStack(stack);
                        }
                        return true;
                    } else if (playerInventory.player.getAbilities().creativeMode) {
                        stack.setCount(0);
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    int i;
                    do {
                        i = stack.getCount();
                        if (slot == -1) {
                            stack.setCount(playerInventory.addStack(stack));
                        } else {
                            stack.setCount(playerInventory.addStack(slot, stack));
                        }
                    } while(!stack.isEmpty() && stack.getCount() < i);

                    if (stack.getCount() == i && playerInventory.player.getAbilities().creativeMode) {
                        stack.setCount(0);
                        return true;
                    } else {
                        return stack.getCount() < i;
                    }
                }
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.create(throwable, "Adding item to inventory");
                CrashReportSection crashReportSection = crashReport.addElement("Item being added");
                crashReportSection.add("Item ID", Item.getRawId(stack.getItem()));
                crashReportSection.add("Item data", stack.getDamage());
                crashReportSection.add("Item name", () -> stack.getName().getString());
                throw new CrashException(crashReport);
            }
        }
    }
}
