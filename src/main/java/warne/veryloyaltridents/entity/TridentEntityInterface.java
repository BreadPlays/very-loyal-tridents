package warne.veryloyaltridents.entity;

public interface TridentEntityInterface {

    public int getThrownSlot();

    public void setThrownSlot(int slot);

    public boolean hasOwnerDied();

    public void setHasOwnerDied(boolean hasOwnerDied);
}