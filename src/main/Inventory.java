package main;

import java.util.Arrays;

/**
 * Class that will represent the inventory and will contain an arrray of objects depicting which object is at each slot in the inventory
 *
 * @author Sachin Singh (ssng863) (251380484)
 * @version 1.1
 */
public class Inventory {
    private final int maxSize;
    private final GameObject[] slots;

    /**
     * Creates an inventory with the specified number of slots.
     *
     * @param maxSize the maximum number of items this inventory can hold
     */
    public Inventory(int maxSize) {
        if (maxSize <= 0) {
            throw new IllegalArgumentException("Inventory size must be positive.");
        }
        this.maxSize = maxSize;
        this.slots = new GameObject[maxSize];
    }

    /**
     * Will return the max size of the inventory
     *
     * @return Max inventory size
     */
    public int getMaxSize() {
        return maxSize;
    }

    /**
     * Will return the item at a specified slot in the inventory
     *
     * @param index Index at which we want to retrieve item
     * @return Will return GameObject at that slot
     */
    public GameObject getAtSlot(int index) {
        checkIndex(index);
        return slots[index];
    }

    /**
     * Attempts to add an item to the first available empty slot.
     *
     * @param item the GameObject to add
     * @return true if the item was added, false if the inventory is full
     */
    public boolean addItem(GameObject item) {
        for (int i = 0; i < maxSize; i++) {
            if (slots[i] == null) {
                slots[i] = item;
                return true;
            }
        }
        return false;
    }

    /**
     * Removes and returns the item in the specified slot.
     *
     * @param index the inventory slot index
     * @return the removed GameObject, or null if the slot was empty
     */
    public GameObject removeAtSlot(int index) {
        checkIndex(index);
        GameObject removed = slots[index];
        slots[index] = null;
        return removed;
    }

    /**
     * Finds the index of the first empty slot.
     *
     * @return index of empty slot, or -1 if inventory is full
     */
    public int firstEmptySlot() {
        for (int i = 0; i < maxSize; i++) {
            if (slots[i] == null) return i;
        }
        return -1;
    }

    /**
     * Returns whether or not the inventory is full
     *
     * @return True if inventory is full, False if inventory is not full
     */
    public boolean isFull() {
        return firstEmptySlot() == -1;
    }

    /**
     * Will return a filtered version of the slots array without the null entries to account for NPE
     *
     * @return slots[] array without null elements
     */
    public GameObject[] getSlots() {
        return Arrays.stream(slots)
                .filter(obj -> obj != null)
                .toArray(GameObject[]::new);
    }

    /**
     * Will check whether or not the GameObject is contained inside the inventory
     *
     * @param item Item to check inventory for
     * @return True or false depending on if the item is contained or not
     */
    public boolean contains(GameObject item) {
        for (GameObject obj : slots) {
            if (obj == item) return true;
        }
        return false;
    }

    /**
     * Utility class that will be used to verify provided indexes are in range
     *
     * @param index Index to check
     */
    private void checkIndex(int index) {
        if (index < 0 || index >= maxSize) {
            throw new IndexOutOfBoundsException(
                    "Inventory index out of range: " + index
            );
        }
    }

    /**
     * This method will remove an item from the inventory
     *
     * @param item Item to be removed
     * @return True or False depending on if the item was removed
     */
    public boolean removeItem(GameObject item) {
        if (item == null) return false;

        for (int i = 0; i < slots.length; i++) {
            if (slots[i] != null && slots[i].equals(item)) {
                slots[i] = null;
                return true;
            }
        }
        return false;
    }
}
