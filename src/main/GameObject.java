package main;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.Character;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents an object in the point-and-click adventure game.
 * Objects can be picked up, examined, used, and may contain other objects.
 *
 * @author Muhammad Naheen Mahboob (mmahbo) (251364465)
 * @version 1.1
 */
public class GameObject {
    private String name; // object name
    private String description; // object description
    private List<String> attributes; // object attributes/required attributes/solved state
    private List<GameObject> containedObjects; // list of objects contained/holding the object
    private boolean isLiftable; // is it liftable?
    private final boolean door; // is it a door?
    private String connectionLabel; // the label (left, right, east, west, etc.)
    private boolean visible; // is the object visible?
    private String puzzleFlag; // is the object a puzzle?
    private String imagePath; // Primary image path

    private String secondaryImagePath; // Modified object image
    private String imageSize; // the size of the image to be painted when in a locationy
    private double x; // X-coordinate of the bottom middle of it's image
    private double y; // Y-coordinate of the bottom middle of it's image
    private double width; // Width of the object
    private double height; // Height of the object

    /**
     * Constructs a new GameObject with the specified parameters.
     *
     * @param name               the unique name of the object
     * @param description        the description of the object
     * @param isLiftable         true if the object can be picked up, false if it is fixed
     * @param door               true if this object is a door, false otherwise
     * @param connectionLabel    the connection label for door objects (can be null for non-doors)
     * @param visible            true if the object is initially visible, false otherwise
     * @param puzzleFlag         the puzzle flag string (empty if not a puzzle)
     * @param imagePath          the primary image path for this object
     * @param secondaryImagePath the secondary image path for modified object (can be null)
     * @param imageSize          the image size ("small", "medium", or "large")
     * @param x                  the x-coordinate of the bottom middle of it's image
     * @param y                  the y-coordinate of the bottom middle of it's image
     * @param width              the width of the object
     * @param height             the height of the object
     */
    public GameObject(String name, String description, boolean isLiftable, boolean door, String connectionLabel,
                      boolean visible, String puzzleFlag, String imagePath, String secondaryImagePath,
                      String imageSize, double x, double y, double width, double height) {
        this.name = name;
        this.description = description;
        this.isLiftable = isLiftable;
        this.attributes = new ArrayList<>();
        this.containedObjects = new ArrayList<>();
        this.door = door;
        this.connectionLabel = connectionLabel;
        this.visible = visible;
        this.puzzleFlag = puzzleFlag != null ? puzzleFlag : "";
        this.imagePath = imagePath;
        this.secondaryImagePath = secondaryImagePath;
        this.imageSize = (imageSize != null && (imageSize.equals("small") || imageSize.equals("medium") || imageSize.equals("large")))
                ? imageSize : "medium";
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    /**
     * Constructs a new GameObject with basic parameters.
     *
     * @param name        the unique name of the object
     * @param description the description of the object
     * @param isLiftable  true if the object can be picked up, false if it is fixed
     * @param imagePath   the primary image path for this object
     * @param x           the x-coordinate of the bottom middle of it's image
     * @param y           the y-coordinate of the bottom middle of it's image
     * @param width       the width of the object
     * @param height      the height of the object
     */
    public GameObject(String name, String description, boolean isLiftable, String imagePath,
                      double x, double y, double width, double height) {
        this(name, description, isLiftable, false, null, true, "", imagePath, null, "medium", x, y, width, height);
    }

    /**
     * Constructs a new GameObject that is liftable by default and not a door.
     *
     * @param name        the unique name of the object
     * @param description the description of the object
     * @param imagePath   the primary image path for this object
     * @param x           the x-coordinate of the bottom middle of it's image
     * @param y           the y-coordinate of the bottom middle of it's image
     * @param width       the width of the object
     * @param height      the height of the object
     */
    public GameObject(String name, String description, String imagePath,
                      double x, double y, double width, double height) {
        this(name, description, true, imagePath, x, y, width, height);
    }

    /**
     * Constructs a new GameObject with custom visibility and puzzle flag.
     *
     * @param name               the unique name of the object
     * @param description        the description of the object
     * @param isLiftable         true if the object can be picked up, false if it is fixed
     * @param visible            true if the object is initially visible, false otherwise
     * @param puzzleFlag         the puzzle flag string (empty if not a puzzle)
     * @param imagePath          the primary image path for this object
     * @param secondaryImagePath the secondary image path for modified object (can be null)
     * @param imageSize          the image size ("small", "medium", or "large")
     * @param x                  the x-coordinate of the bottom middle of it's image
     * @param y                  the y-coordinate of the bottom middle of it's image
     * @param width              the width of the object
     * @param height             the height of the object
     */
    public GameObject(String name, String description, boolean isLiftable, boolean visible,
                      String puzzleFlag, String imagePath, String secondaryImagePath, String imageSize,
                      double x, double y, double width, double height) {
        this(name, description, isLiftable, false, null, visible, puzzleFlag, imagePath, secondaryImagePath, imageSize, x, y, width, height);
    }

    /**
     * Constructs a door object with specified parameters.
     *
     * @param name            the unique name of the door
     * @param description     the description of the door
     * @param connectionLabel the connection label this door represents
     * @param imagePath       the primary image path for this door
     * @param x               the x-coordinate of the bottom middle of it's image
     * @param y               the y-coordinate of the bottom middle of it's image
     * @param width           the width of the door
     * @param height          the height of the door
     */
    public GameObject(String name, String description, String connectionLabel, String imagePath,
                      double x, double y, double width, double height) {
        this(name, description, false, true, connectionLabel, true, "", imagePath, null, "large", x, y, width, height);
    }

    // Getters and Setters for all fields

    /**
     * Returns the primary image path for this object.
     *
     * @return the primary image path
     */
    public String getImagePath() {
        return imagePath;
    }

    /**
     * Sets the primary image path for this object.
     *
     * @param imagePath the primary image path to set
     */
    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    /**
     * Returns the x-coordinate of the bottom middle of it's image
     *
     * @return the x-coordinate
     */
    public double getX() {
        return x;
    }

    /**
     * Sets the x-coordinate of the bottom middle of it's image
     *
     * @param x the x-coordinate to set
     */
    public void setX(double x) {
        this.x = x;
    }

    /**
     * Returns the y-coordinate of the bottom middle of it's image
     *
     * @return the y-coordinate
     */
    public double getY() {
        return y;
    }

    /**
     * Sets the y-coordinate of the bottom middle of it's image
     *
     * @param y the y-coordinate to set
     */
    public void setY(double y) {
        this.y = y;
    }

    /**
     * Sets the position of this object.
     *
     * @param x the x-coordinate of the bottom middle of it's image
     * @param y the y-coordinate of the bottom middle of it's image
     */
    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Returns the width of this object.
     *
     * @return the width
     */
    public double getWidth() {
        return width;
    }

    /**
     * Sets the width of this object.
     *
     * @param width the width to set
     */
    public void setWidth(double width) {
        this.width = width;
    }

    /**
     * Returns the height of this object.
     *
     * @return the height
     */
    public double getHeight() {
        return height;
    }

    /**
     * Sets the height of this object.
     *
     * @param height the height to set
     */
    public void setHeight(double height) {
        this.height = height;
    }

    /**
     * Sets the size of this object.
     *
     * @param width  the width to set
     * @param height the height to set
     */
    public void setSize(double width, double height) {
        this.width = width;
        this.height = height;
    }

    /**
     * Returns the secondary image path for this object.
     * This can be used for modified versions of the object.
     *
     * @return the secondary image path, or null if not set
     */
    public String getSecondaryImagePath() {
        return secondaryImagePath;
    }

    /**
     * Sets the secondary image path for this object.
     *
     * @param secondaryImagePath the secondary image path to set
     */
    public void setSecondaryImagePath(String secondaryImagePath) {
        this.secondaryImagePath = secondaryImagePath;
    }

    /**
     * Checks if this object has a secondary image.
     *
     * @return true if a secondary image path is set, false otherwise
     */
    public boolean hasSecondaryImage() {
        return secondaryImagePath != null && !secondaryImagePath.trim().isEmpty();
    }

    /**
     * Returns the image size for this object.
     * Possible values: "small", "medium", "large"
     *
     * @return the image size
     */
    public String getImageSize() {
        return imageSize;
    }

    /**
     * Sets the image size for this object.
     * Valid values: "small", "medium", "large"
     *
     * @param imageSize the image size to set
     */
    public void setImageSize(String imageSize) {
        if (imageSize != null && (imageSize.equals("small") || imageSize.equals("medium") || imageSize.equals("large"))) {
            this.imageSize = imageSize;
        } else {
            this.imageSize = "medium"; // Default to medium if invalid
        }
    }

    /**
     * Checks if the image size is small.
     *
     * @return true if image size is small, false otherwise
     */
    public boolean isSmallImage() {
        return "small".equals(imageSize);
    }

    /**
     * Checks if the image size is medium.
     *
     * @return true if image size is medium, false otherwise
     */
    public boolean isMediumImage() {
        return "medium".equals(imageSize);
    }

    /**
     * Checks if the image size is large.
     *
     * @return true if image size is large, false otherwise
     */
    public boolean isLargeImage() {
        return "large".equals(imageSize);
    }

    /**
     * Returns whether this object is currently visible.
     *
     * @return true if the object is visible, false otherwise
     */
    public boolean isVisible() {
        return visible;
    }

    /**
     * Sets whether this object is visible.
     *
     * @param visible true to make the object visible, false to hide it
     */
    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    /**
     * Returns the puzzle flag for this object.
     * An empty string indicates this is not a puzzle object.
     *
     * @return the puzzle flag string
     */
    public String getPuzzleFlag() {
        return puzzleFlag;
    }

    /**
     * Sets the puzzle flag for this object.
     * An empty string indicates this is not a puzzle object.
     *
     * @param puzzleFlag the puzzle flag to set
     */
    public void setPuzzleFlag(String puzzleFlag) {
        this.puzzleFlag = puzzleFlag != null ? puzzleFlag : "";
    }

    /**
     * Checks if this object is part of a puzzle.
     *
     * @return true if the puzzle flag is not empty, false otherwise
     */
    public boolean isPuzzleObject() {
        return puzzleFlag != null && !puzzleFlag.isEmpty();
    }

    /**
     * Checks if a point is within the bounds of this object.
     *
     * @param pointX the x-coordinate of the point to check
     * @param pointY the y-coordinate of the point to check
     * @return true if the point is within the object's bounds, false otherwise
     */
    public boolean containsPoint(double pointX, double pointY) {
        return pointX >= x - width / 2 && pointX <= x + width / 2 &&
                pointY >= y - height && pointY <= y;
    }

    /**
     * Gets the bounding rectangle of this object.
     *
     * @return an array [x (top left), y (left), width, height] representing the bounding rectangle
     */
    public double[] getBounds() {
        return new double[]{x - width / 2, y - height, width, height};
    }

    /**
     * Moves the object by the specified offset.
     *
     * @param deltaX the change in x-coordinate (shifting the image)
     * @param deltaY the change in y-coordinate (shifting the image)
     */
    public void move(double deltaX, double deltaY) {
        this.x += deltaX;
        this.y += deltaY;
    }

    public String getConnectionLabel() {
        return connectionLabel;
    }

    public void setConnectionLabel(String connectionLabel) {
        this.connectionLabel = connectionLabel;
    }

    public boolean isDoor() {
        return door;
    }

    /**
     * Returns the name of the object.
     *
     * @return the object's name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the object.
     *
     * @param name the new name for the object
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the description of the object.
     *
     * @return the object's description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the description of the object.
     *
     * @param description the new description for the object
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Returns the list of attributes for this object.
     *
     * @return a list of attribute strings
     */
    public List<String> getAttributes() {
        return new ArrayList<>(attributes);
    }

    /**
     * Adds an attribute to this object.
     *
     * @param attribute the attribute to add
     */
    public void addAttribute(String attribute) {
        if (attribute != null && !attributes.contains(attribute)) {
            attributes.add(attribute);
        }
    }

    /**
     * Removes an attribute from this object.
     *
     * @param attribute the attribute to remove
     * @return true if the attribute was removed, false otherwise
     */
    public boolean removeAttribute(String attribute) {
        return attributes.remove(attribute);
    }

    /**
     * Checks if this object has a specific attribute.
     *
     * @param attribute the attribute to check for
     * @return true if the object has the attribute, false otherwise
     */
    public boolean hasAttribute(String attribute) {
        return attributes.contains(attribute);
    }

    /**
     * Returns the list of objects contained within this object.
     *
     * @return a list of contained GameObjects
     */
    public List<GameObject> getContainedObjects() {
        return new ArrayList<>(containedObjects);
    }

    /**
     * Adds an object to be contained within this object.
     *
     * @param object the GameObject to contain
     */
    public void addContainedObject(GameObject object) {
        if (object != null && !containedObjects.contains(object)) {
            containedObjects.add(object);
        }
    }

    /**
     * Removes a contained object from this object.
     *
     * @param object the GameObject to remove
     * @return true if the object was removed, false otherwise
     */
    public boolean removeContainedObject(GameObject object) {
        return containedObjects.remove(object);
    }

    /**
     * Removes a contained object by name.
     *
     * @param objectName the name of the object to remove
     * @return the removed GameObject, or null if not found
     */
    public GameObject removeContainedObjectByName(String objectName) {
        for (GameObject obj : containedObjects) {
            if (obj.getName().equals(objectName)) {
                containedObjects.remove(obj);
                return obj;
            }
        }
        return null;
    }

    /**
     * Checks if this object contains a specific object.
     *
     * @param object the GameObject to check for
     * @return true if the object is contained, false otherwise
     */
    public boolean containsObject(GameObject object) {
        return containedObjects.contains(object);
    }

    /**
     * Checks if this object contains an object with the specified name.
     *
     * @param objectName the name of the object to check for
     * @return true if an object with the name is contained, false otherwise
     */
    public boolean containsObjectByName(String objectName) {
        return containedObjects.stream().anyMatch(obj -> obj.getName().equals(objectName));
    }

    /**
     * Returns whether this object can be picked up.
     *
     * @return true if the object is liftable, false otherwise
     */
    public boolean isLiftable() {
        return isLiftable;
    }

    /**
     * Sets whether this object can be picked up.
     *
     * @param isLiftable true to make the object liftable, false to make it fixed
     */
    public void setLiftable(boolean isLiftable) {
        this.isLiftable = isLiftable;
    }

    /**
     * Returns a string representation of the object.
     *
     * @return a string containing the object's name and description
     */
    @Override
    public String toString() {
        return String.format("Object: %s - %s", name, description);
    }

    /**
     * Checks if this object is equal to another object.
     * Objects are considered equal if they have the same name.
     *
     * @param obj the object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        GameObject that = (GameObject) obj;
        return name.equals(that.name);
    }

    /**
     * Returns a hash code value for the object.
     *
     * @return the hash code based on the object's name
     */
    @Override
    public int hashCode() {
        return name.hashCode();
    }

}