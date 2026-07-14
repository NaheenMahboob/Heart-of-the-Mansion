package main;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a location in the point-and-click adventure game.
 * A location can be a room, exterior locale, or any other place the player can navigate to.
 * Each location has a name, description, objects, connections to other locations, and an image.
 *
 * @author Muhammad Naheen Mahboob
 * @author Nikita Bajpai
 * @version 1.1
 */
public class Location {
    private String name;
    private String description;
    private List<GameObject> objects;
    private Map<String, Location> connections; // key: connection label, value: target Location object
    private String imagePath;
    private String secondImagePath; // second image path for alternate image
    private boolean isStartingLocation;
    private boolean isEndingLocation;
    private Map<String, DropZone> dropZones; // key: drop zone ID, value: DropZone object
    private List<GameObject> doorObjects; // list of door objects in this location
    private List<Character> characters; // characters currently in this location

    /**
     * Constructs a new Location with the specified parameters.
     *
     * @param name the unique name of the location
     * @param description the description of the location
     * @param imagePath the file path to the location's image
     * @param isStartingLocation true if this is the starting location
     * @param isEndingLocation true if this is an ending location
     */
    public Location(String name, String description, String imagePath,
                    boolean isStartingLocation, boolean isEndingLocation) {
        this.name = name;
        this.description = description;
        this.imagePath = imagePath;
        this.secondImagePath = null;
        this.isStartingLocation = isStartingLocation;
        this.isEndingLocation = isEndingLocation;
        this.objects = new ArrayList<>();
        this.connections = new HashMap<>();
        this.dropZones = new HashMap<>();
        this.doorObjects = new ArrayList<>();
        this.characters = new ArrayList<>();
    }

    /**
     * Constructs a new Location with basic parameters.
     * By default, the location is neither starting nor ending.
     *
     * @param name the unique name of the location
     * @param description the description of the location
     * @param imagePath the file path to the location's image
     */
    public Location(String name, String description, String imagePath) {
        this(name, description, imagePath, false, false);
    }

    /**
     * Constructs a new Location with both primary and secondary image paths.
     *
     * @param name the unique name of the location
     * @param description the description of the location
     * @param imagePath the file path to the location's primary image
     * @param secondImagePath the file path to the location's secondary image
     * @param isStartingLocation true if this is the starting location
     * @param isEndingLocation true if this is an ending location
     */
    public Location(String name, String description, String imagePath, String secondImagePath,
                    boolean isStartingLocation, boolean isEndingLocation) {
        this.name = name;
        this.description = description;
        this.imagePath = imagePath;
        this.secondImagePath = secondImagePath;
        this.isStartingLocation = isStartingLocation;
        this.isEndingLocation = isEndingLocation;
        this.objects = new ArrayList<>();
        this.connections = new HashMap<>();
        this.dropZones = new HashMap<>();
        this.doorObjects = new ArrayList<>();
        this.characters = new ArrayList<>();
    }

    /**
     * Constructs a new Location with both primary and secondary image paths.
     * By default, the location is neither starting nor ending.
     *
     * @param name the unique name of the location
     * @param description the description of the location
     * @param imagePath the file path to the location's primary image
     * @param secondImagePath the file path to the location's secondary image
     */
    public Location(String name, String description, String imagePath, String secondImagePath) {
        this(name, description, imagePath, secondImagePath, false, false);
    }

    /**
     * Returns the name of the location.
     *
     * @return the location's name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the location.
     *
     * @param name the new name for the location
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the description of the location.
     *
     * @return the location's description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the description of the location.
     *
     * @param description the new description for the location
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Returns the list of objects currently in this location.
     *
     * @return a list of GameObject objects in this location
     */
    public List<GameObject> getObjects() {
        return new ArrayList<>(objects); // Return a copy to maintain encapsulation
    }

    /**
     * Adds an object to this location.
     *
     * @param object the GameObject to add to this location
     */
    public void addObject(GameObject object) {
        if (object != null && !objects.contains(object)) {
            objects.add(object);
        }
    }

    /**
     * Adds a door object to this location with the specified connection label.
     * This method only adds the door to the doorObjects list.
     *
     * @param doorObject the door GameObject to add
     * @param connectionLabel the connection label this door represents
     */
    public void addDoorObject(GameObject doorObject, String connectionLabel) {
        if (doorObject != null && connectionLabel != null && doorObject.isDoor()) {
            doorObject.setConnectionLabel(connectionLabel);

            // Add to doorObjects list only
            if (!doorObjects.contains(doorObject)) {
                doorObjects.add(doorObject);
            }
        }
    }

    /**
     * Removes an object from this location entirely.
     * Also removes the object from any drop zone it was in.
     *
     * @param object the GameObject to remove from this location
     * @return true if the object was removed, false otherwise
     */
    public boolean removeObject(GameObject object) {
        // Remove from any drop zone if it was in one
        for (DropZone dropZone : dropZones.values()) {
            if (dropZone.isOccupied() && dropZone.getObject().equals(object)) {
                dropZone.removeObject();
                break;
            }
        }

        return objects.remove(object);
    }

    /**
     * Removes an object from this location by name.
     *
     * @param objectName the name of the GameObject to remove
     * @return true if an object was removed, false otherwise
     */
    public boolean removeObjectByName(String objectName) {
        GameObject object = findObjectByName(objectName);
        if (object != null) {
            return removeObject(object);
        }
        return false;
    }

    /**
     * Finds an object in this location by name.
     *
     * @param objectName the name of the object to find
     * @return the GameObject if found, null otherwise
     */
    public GameObject findObjectByName(String objectName) {
        return objects.stream()
                .filter(obj -> obj.getName().equals(objectName))
                .findFirst()
                .orElse(null);
    }

    /**
     * Returns all door objects in this location.
     *
     * @return a list of door GameObjects
     */
    public List<GameObject> getDoorObjects() {
        return new ArrayList<>(doorObjects);
    }

    /**
     * Finds a door object by its connection label.
     *
     * @param connectionLabel the connection label to search for
     * @return the door GameObject, or null if no door with that connection label exists
     */
    public GameObject getDoorByConnectionLabel(String connectionLabel) {
        for (GameObject door : doorObjects) {
            if (connectionLabel.equals(door.getConnectionLabel())) {
                return door;
            }
        }
        return null;
    }

    /**
     * Checks if this location contains a specific object.
     *
     * @param object the GameObject to check for
     * @return true if the object is in this location, false otherwise
     */
    public boolean containsObject(GameObject object) {
        return objects.contains(object);
    }

    /**
     * Checks if this location contains an object with the specified name.
     *
     * @param objectName the name of the object to check for
     * @return true if an object with the name exists in this location, false otherwise
     */
    public boolean containsObjectByName(String objectName) {
        return objects.stream().anyMatch(obj -> obj.getName().equals(objectName));
    }

    // Character methods

    /**
     * Returns the list of characters currently in this location.
     *
     * @return a list of gameWorld.Character objects in this location
     */
    public List<Character> getCharacters() {
        return new ArrayList<>(characters);
    }

    /**
     * Replaces the list of characters in this location.
     *
     * @param characters the new list of characters (null -> empty list)
     */
    public void setCharacters(List<Character> characters) {
        if (characters != null) {
            this.characters = new ArrayList<>(characters);
        } else {
            this.characters = new ArrayList<>();
        }
    }

    /**
     * Adds a character to this location.
     *
     * @param character the gameWorld.Character to add
     */
    public void addCharacter(Character character) {
        if (character != null && !characters.contains(character)) {
            characters.add(character);
        }
    }

    /**
     * Removes a character from this location.
     *
     * @param character the gameWorld.Character to remove
     * @return true if the character was removed, false otherwise
     */
    public boolean removeCharacter(Character character) {
        return characters.remove(character);
    }

    /**
     * Removes a character from this location by name.
     *
     * @param name the name of the character to remove
     * @return true if a character was removed, false otherwise
     */
    public boolean removeCharacterByName(String name) {
        Character c = findCharacterByName(name);
        if (c != null) {
            return characters.remove(c);
        }
        return false;
    }

    /**
     * Finds a character in this location by name.
     *
     * @param name the name of the character to find
     * @return the Character if found, null otherwise
     */
    public Character findCharacterByName(String name) {
        if (name == null) {
            return null;
        }
        for (Character c : characters) {
            if (name.equals(c.getName())) {
                return c;
            }
        }
        return null;
    }

    /**
     * Checks if this location contains a character with the given name.
     *
     * @param name the name of the character to check for
     * @return true if a character with this name is in the location, false otherwise
     */
    public boolean containsCharacterByName(String name) {
        return findCharacterByName(name) != null;
    }

    // Connection methods

    /**
     * Returns all connections from this location to other locations.
     * The map contains connection labels as keys and target Location objects as values.
     *
     * @return a map of connection labels to target Location objects
     */
    public Map<String, Location> getConnections() {
        return new HashMap<>(connections); // Return a copy to maintain encapsulation
    }

    /**
     * Adds a connection from this location to another location.
     *
     * @param connectionLabel the label for the connection (e.g., "north", "east")
     * @param targetLocation the target Location object
     */
    public void addConnection(String connectionLabel, Location targetLocation) {
        if (connectionLabel != null && targetLocation != null) {
            connections.put(connectionLabel, targetLocation);
        }
    }

    /**
     * Removes a connection from this location.
     *
     * @param connectionLabel the label of the connection to remove
     * @return true if the connection was removed, false otherwise
     */
    public boolean removeConnection(String connectionLabel) {
        return connections.remove(connectionLabel) != null;
    }

    /**
     * Gets the target Location object for a specific connection.
     *
     * @param connectionLabel the label of the connection
     * @return the target Location object, or null if the connection doesn't exist
     */
    public Location getConnectionTarget(String connectionLabel) {
        return connections.get(connectionLabel);
    }

    /**
     * Checks if this location has a connection with the specified label.
     *
     * @param connectionLabel the connection label to check
     * @return true if the connection exists, false otherwise
     */
    public boolean hasConnection(String connectionLabel) {
        return connections.containsKey(connectionLabel);
    }

    /**
     * Checks if a connection is blocked by a door.
     *
     * @param connectionLabel the connection label to check
     * @return true if there is a door object with this connection label, false otherwise
     */
    public boolean isConnectionBlockedByDoor(String connectionLabel) {
        return getDoorByConnectionLabel(connectionLabel) != null;
    }

    /**
     * Gets the target Location object for a specific connection label.
     * This method provides direct access to the Location object for navigation.
     *
     * @param connectionLabel the connection label to look up
     * @return the target Location object, or null if not found
     */
    public Location getLocationByConnectionLabel(String connectionLabel) {
        return getConnectionTarget(connectionLabel);
    }

    // Drop Zone Methods

    /**
     * Adds a drop zone to this location.
     *
     * @param dropZoneId the unique identifier for the drop zone
     * @param x the x-coordinate of the drop zone
     * @param y the y-coordinate of the drop zone
     * @return true if the drop zone was added, false if a drop zone with this ID already exists
     */
    public boolean addDropZone(String dropZoneId, double x, double y) {
        if (dropZoneId != null && !dropZones.containsKey(dropZoneId)) {
            dropZones.put(dropZoneId, new DropZone(dropZoneId, x, y));
            return true;
        }
        return false;
    }

    /**
     * Removes a drop zone from this location.
     *
     * @param dropZoneId the identifier of the drop zone to remove
     * @return true if the drop zone was removed, false otherwise
     */
    public boolean removeDropZone(String dropZoneId) {
        return dropZones.remove(dropZoneId) != null;
    }

    /**
     * Gets a drop zone by its identifier.
     *
     * @param dropZoneId the identifier of the drop zone
     * @return the DropZone object, or null if not found
     */
    public DropZone getDropZone(String dropZoneId) {
        return dropZones.get(dropZoneId);
    }

    /**
     * Returns all drop zones in this location.
     *
     * @return a map of drop zone IDs to DropZone objects
     */
    public Map<String, DropZone> getDropZones() {
        return new HashMap<>(dropZones);
    }

    /**
     * Adds an object to the first available drop zone.
     * The object is added to the location's object list and placed in the drop zone.
     *
     * @param object the GameObject to add to a drop zone
     * @return the DropZone where the object was placed, or null if no drop zones are available
     */
    public DropZone addObjectToDropZone(GameObject object) {
        DropZone availableDropZone = getFirstAvailableDropZone();
        if (availableDropZone == null) {
            return null; // No available drop zones
        }

        // Add the object to the location's object list
        addObject(object);

        // Place the object in the drop zone
        availableDropZone.placeObject(object);
        return availableDropZone;
    }

    /**
     * Gets the object currently in a specific drop zone.
     *
     * @param dropZoneId the identifier of the drop zone
     * @return the GameObject in the drop zone, or null if the drop zone doesn't exist or is empty
     */
    public GameObject getObjectInDropZone(String dropZoneId) {
        DropZone dropZone = dropZones.get(dropZoneId);
        return (dropZone != null) ? dropZone.getObject() : null;
    }

    /**
     * Gets the drop zone that contains a specific object.
     *
     * @param object the GameObject to find
     * @return the DropZone containing the object, or null if the object is not in any drop zone
     */
    public DropZone getDropZoneForObject(GameObject object) {
        for (DropZone dropZone : dropZones.values()) {
            if (dropZone.isOccupied() && dropZone.getObject().equals(object)) {
                return dropZone;
            }
        }
        return null;
    }

    /**
     * Gets the coordinates of the drop zone containing an object.
     *
     * @param object the GameObject to find
     * @return an array [x, y] of the drop zone coordinates, or null if the object is not in a drop zone
     */
    public double[] getObjectCoordinates(GameObject object) {
        DropZone dropZone = getDropZoneForObject(object);
        if (dropZone != null) {
            return new double[]{dropZone.getX(), dropZone.getY()};
        }
        return null;
    }

    /**
     * Gets the first available (empty) drop zone.
     *
     * @return the first available DropZone, or null if all drop zones are occupied
     */
    public DropZone getFirstAvailableDropZone() {
        for (DropZone dropZone : dropZones.values()) {
            if (!dropZone.isOccupied()) {
                return dropZone;
            }
        }
        return null;
    }

    /**
     * Checks if there are any available drop zones.
     *
     * @return true if at least one drop zone is empty, false otherwise
     */
    public boolean hasAvailableDropZones() {
        return getFirstAvailableDropZone() != null;
    }

    /**
     * Returns the image path for this location.
     *
     * @return the file path to the location's image
     */
    public String getImagePath() {
        return imagePath;
    }

    /**
     * Sets the image path for this location.
     *
     * @param imagePath the new file path to the location's image
     */
    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    /**
     * Returns the second image path for this location.
     *
     * @return the file path to the location's second image
     */
    public String getSecondImagePath() {
        return secondImagePath;
    }

    /**
     * Sets the second image path for this location.
     *
     * @param secondImagePath the new file path to the location's second image
     */
    public void setSecondImagePath(String secondImagePath) {
        this.secondImagePath = secondImagePath;
    }

    /**
     * Checks if this location has a second image.
     *
     * @return true if a second image path is set, false otherwise
     */
    public boolean hasSecondImage() {
        return secondImagePath != null && !secondImagePath.isEmpty();
    }

    /**
     * Checks if this is the starting location of the game.
     *
     * @return true if this is the starting location, false otherwise
     */
    public boolean isStartingLocation() {
        return isStartingLocation;
    }

    /**
     * Sets whether this location is the starting location.
     *
     * @param isStartingLocation true to set as starting location, false otherwise
     */
    public void setStartingLocation(boolean isStartingLocation) {
        this.isStartingLocation = isStartingLocation;
    }

    /**
     * Checks if this is an ending location of the game.
     *
     * @return true if this is an ending location, false otherwise
     */
    public boolean isEndingLocation() {
        return isEndingLocation;
    }

    /**
     * Sets whether this location is an ending location.
     *
     * @param isEndingLocation true to set as ending location, false otherwise
     */
    public void setEndingLocation(boolean isEndingLocation) {
        this.isEndingLocation = isEndingLocation;
    }

    /**
     * Returns a string representation of the location.
     *
     * @return a string containing the location's name and description
     */
    @Override
    public String toString() {
        return String.format("Location: %s\n%s", name, description);
    }

    /**
     * Checks if this location is equal to another object.
     * Locations are considered equal if they have the same name.
     *
     * @param obj the object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Location location = (Location) obj;
        return name.equals(location.name);
    }

    /**
     * Returns a hash code value for the location.
     *
     * @return the hash code based on the location's name
     */
    @Override
    public int hashCode() {
        return name.hashCode();
    }

    /**
     * Represents a drop zone within a location where objects can be visually placed.
     * Each drop zone has coordinates (represents the bottom where the image will sit) and can hold exactly one object for visual positioning.
     * Objects in drop zones remain in the location's main object list.
     *
     * @author Muhammad Naheen Mahboob (mmahbo) (251364465)
     * @version 1.0
     */
    public static class DropZone {
        private String id;
        private double x;
        private double y;
        private GameObject object;

        /**
         * Constructs a new DropZone with the specified parameters.
         *
         * @param id the unique identifier for the drop zone
         * @param x the x-coordinate of the drop zone
         * @param y the y-coordinate of the drop zone
         */
        public DropZone(String id, double x, double y) {
            this.id = id;
            this.x = x;
            this.y = y;
            this.object = null;
        }

        /**
         * Returns the drop zone identifier.
         *
         * @return the drop zone ID
         */
        public String getId() {
            return id;
        }

        /**
         * Returns the x-coordinate of the drop zone.
         *
         * @return the x-coordinate
         */
        public double getX() {
            return x;
        }

        /**
         * Returns the y-coordinate of the drop zone.
         *
         * @return the y-coordinate
         */
        public double getY() {
            return y;
        }

        /**
         * Places an object in this drop zone for visual positioning.
         *
         * @param object the GameObject to place
         * @return true if the object was placed, false if the drop zone was already occupied
         */
        public boolean placeObject(GameObject object) {
            if (this.object == null && object != null) {
                this.object = object;
                return true;
            }
            return false;
        }

        /**
         * Removes the object from this drop zone (visual positioning only).
         *
         * @return the removed GameObject, or null if the drop zone was empty
         */
        public GameObject removeObject() {
            GameObject removedObject = this.object;
            this.object = null;
            return removedObject;
        }

        /**
         * Returns the object currently positioned in this drop zone.
         *
         * @return the GameObject, or null if the drop zone is empty
         */
        public GameObject getObject() {
            return object;
        }

        /**
         * Checks if this drop zone is occupied.
         *
         * @return true if there is an object positioned in the drop zone, false otherwise
         */
        public boolean isOccupied() {
            return object != null;
        }

        /**
         * Returns a string representation of the drop zone.
         *
         * @return a string containing the drop zone ID and coordinates
         */
        @Override
        public String toString() {
            return String.format("DropZone[%s] at (%.1f, %.1f) - %s",
                    id, x, y, isOccupied() ? "Occupied by " + object.getName() : "Empty");
        }
    }
}
