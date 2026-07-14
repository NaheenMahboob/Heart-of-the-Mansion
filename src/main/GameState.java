package main;

import java.util.*;
/**
 * Represents the mutable data that will be invovled in the game.
 * GameState will be used by the UI class to draw the current scene and will be updated by the Game class to represent the current scene
 *
 * @author Sachin Singh (ssing863) (251380484)
 * @author Mher Khatlyan (Mkhalaty) (251350840)
 * @version 1.1
 */
public class GameState {
    private Location currentLocation;
    private Inventory inventory;
    private Set<String> puzzleFlags;
    private boolean endGame;
    private int turnCount;
    private final int maxInvSize;

    /**
     * Constructs a new GameState with the given parameters
     *
     * @param startingLocation The starting location of the game
     * @param maxInvSize The max inventory size to create the inventory instance
     */
    public GameState(Location startingLocation, int maxInvSize) {
        if (startingLocation == null) {
            throw new IllegalArgumentException("startingLocation cannot be null");
        }
        this.maxInvSize = maxInvSize;
        this.currentLocation = startingLocation;
        this.inventory = new Inventory(maxInvSize);
        this.puzzleFlags = new HashSet<>();
        this.turnCount = 0;
        this.endGame = false;
    }

    /**
     * Will return the current location of the player
     *
     * @return The Location instance of the current location
     */
    public Location getCurrentLocation() {
        return currentLocation;
    }

    /**
     * This will set the current location to be a new one showing a change in location by user
     *
     * @param newLocation Location that user is moving to
     */
    public void setCurrentLocation(Location newLocation) {
        this.currentLocation = newLocation;
    }

    /**
     * Will return the current inventory instance
     *
     * @return The inventory instance
     */
    public Inventory getInventory() {
        return inventory;
    }

    /**
     * Will return the current turn count
     *
     * @return Turn count
     */
    public int getTurnCount() {
        return turnCount;
    }

    /**
     * Will increment the turn variable stating the user has completed a comamnd
     */
    public void nextTurn() {
        turnCount++;
    }

    /**
     * This will be used to change the current state of the game to the end
     */
    public void setEndGame() {
        this.endGame = true;
    }

    /**
     * Used to check if the game is over
     *
     * @return True or False depending on if the game is over
     */
    public boolean isEndGame() {
        return endGame;
    }

    /**
     * Will check if the user has unlocked a specific flag/puzzle in the game
     *
     * @param flag Flag that we are checking for
     * @return Return True or False
     */
    public boolean hasFlag(String flag) {
        return flag != null && puzzleFlags.contains(flag);
    }

    /**
     * Will add a flag to the puzzleFlags to denote completion of the puzzle
     *
     * @param flag Complete puzzle flag
     */
    public void setFlag(String flag) {
        if (flag != null) {
            puzzleFlags.add(flag);
        }
    }

    /**
     * Will remove a flag from puzzleFlags
     *
     * @param flag Flag we want to remove
     */
    public void clearFlag(String flag) {
        if (flag != null) {
            puzzleFlags.remove(flag);
        }
    }

    /**
     * Will return a view only version of puzzleFlags
     *
     * @return set of all puzzleFlags
     */
    public Set<String> getPuzzleFlags() {
        return Collections.unmodifiableSet(puzzleFlags);
    }
}
