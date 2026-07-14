package main;

import java.util.Collections;
import java.util.Map;

/**
 * Represents all non-mutable data that the game will keep. This will be the list of locations, objects, and npcs
 * 
 * @author Sachin Singh (ssing863) (251380484)
 * @author Mher Khatlyan (Mkhalaty) (251350840)
 * @version 1.1
 */
public class GameData {
    private final Map<String, Location> locations;
    private final Map<String, GameObject> items;
    private final Map<String, Character> npcs;

    /**
     * Constructor that will initialize all variables
     * 
     * @param locations Location name mapped to location object
     * @param items Item name mapped to GameObject
     * @param npcs NPC name mapped to GameObject
     */
    public GameData(Map<String, Location> locations, Map<String, GameObject> items, Map<String, Character> npcs) {
        this.locations = locations;
        this.items = items;
        this.npcs = npcs;
    }

    /**
     * Returns an unmodifiable version of the locations map so that it can be read from but not edited
     * 
     * @return Unmodifiable locations map
     */
    public Map<String, Location> getAllLocations() {
        return Collections.unmodifiableMap(locations);
    }

    /**
     * Returrns the location object that has the name id
     * 
     * @param name Name of location
     * @return Returns location object with that name
     */
    public Location getLocation(String name) {
        return locations.get(name);
    }

    /**
     * Returns an unmodifiable view of the Objects map
     * 
     * @return Unmodifiable view of Objects map
     */
    public Map<String, GameObject> getAllObjects() {
        return Collections.unmodifiableMap(items);
    }

    /**
     * Retuns an Item with the given name
     * 
     * @param name Name of object to look fo
     * @return Object instance with that name
     */
    public GameObject getItem(String name) {
        return items.get(name);
    }

    /**
     * Returns an unmodifiable map of the NPCs
     * 
     * @return Unmodifiable map of NPCs
     */
    public Map<String, Character> getAllNpcs() {
        return Collections.unmodifiableMap(npcs);
    }

    /**
     * Returns the NPC with the given name
     * 
     * @param name
     * @return NPC object
     */
    public Character getNpc(String name) {
        return npcs.get(name);
    }
}