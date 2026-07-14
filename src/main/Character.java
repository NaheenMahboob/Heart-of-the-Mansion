package main;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a character
 * Characters exist within locations, can be talked to, and may react
 * when the player gives them certain objects. A character can provide
 * dialogue, give items to the player, and optionally trigger the end
 * of the game when given something they want.
 * characters are treated as fixed entities that
 * cannot be picked up like ordinary objects.
 *
 * @author nbajpai2, Naheen Mahboob
 * @version 1.1
 */
public class Character {

    // Character's name and description
    private String name;
    private String description;

    // Handles Character dialogues
    private List<String> dialogueLines;
    private int dialogueIndex;

    // Names of specific objects this character will accept
    private List<String> wantedObjects;

    // Attributes of objects this character will accept (e.g., "sharp", "heavy")
    private List<String> wantedAttributes;

    // Items the character will give to the player when satisfied
    private List<GameObject> itemsToGive;

    // If true, giving a wanted item to this character will end the game
    private boolean endsGameOnGive;

    private List<GameObject> heldItems = new ArrayList<>(); // so character can hold objects

    private String imagePath;     // character sprite
    private double x;             // screen x-position
    private double y;             // screen y-position
    private double width;         // sprite width
    private double height;        // sprite height

    /**
     * Constructs a new Character with all parameters specified.
     *
     * @param name the character's name
     * @param description a short description of the character
     * @param dialogueLines the list of dialogue lines shown sequentially when talking
     * @param wantedObjects the list of object names the character will accept
     * @param wantedAttributes the list of attributes the character will accept
     * @param itemsToGive the list of items the character may give to the player
     * @param endsGameOnGive true if giving a wanted item to this character ends the game
     */
    public Character(String name,
                     String description,
                     List<String> dialogueLines,
                     List<String> wantedObjects,
                     List<String> wantedAttributes,
                     List<GameObject> itemsToGive,
                     boolean endsGameOnGive,
                     String imagePath,
                     double x,
                     double y,
                     double width,
                     double height) {

        this.name = name;
        this.description = description;
        this.dialogueLines = (dialogueLines != null)
                ? new ArrayList<>(dialogueLines)
                : new ArrayList<>();
        this.dialogueIndex = 0;

        this.wantedObjects = (wantedObjects != null)
                ? new ArrayList<>(wantedObjects)
                : new ArrayList<>();

        this.wantedAttributes = (wantedAttributes != null)
                ? new ArrayList<>(wantedAttributes)
                : new ArrayList<>();

        this.itemsToGive = (itemsToGive != null)
                ? new ArrayList<>(itemsToGive)
                : new ArrayList<>();

        this.endsGameOnGive = endsGameOnGive;

        this.imagePath = imagePath;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    /**
     * Constructs a Character with basic information.
     * Lists are initialized empty and endsGameOnGive is false.
     *
     * @param name        the character's name
     * @param description a short description of the character
     */
    public Character(String name, String description) {
        this(name, description, null, null, null, null, false, null, 0, 0, 0, 0);
    }

    /**
     * Returns the character's name.
     *
     * @return the character's name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the character's name.
     *
     * @param name the new name for the character
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the character's description.
     *
     * @return the character's description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the character's description.
     *
     * @param description the new description for the character
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Returns the list of dialogue lines for this character.
     *
     * @return a list of dialogue lines
     */
    public List<String> getDialogueLines() {
        return new ArrayList<>(dialogueLines);
    }

    /**
     * Adds a dialogue line to this character.
     *
     * @param line the dialogue line to add
     */
    public void addDialogueLine(String line) {
        if (line != null) {
            dialogueLines.add(line);
        }
    }

    /**
     * Resets the dialogue so that talking starts from the first line again.
     */
    public void resetDialogue() {
        this.dialogueIndex = 0;
    }

    /**
     * Called when the player uses the Talk command on this character.
     * Returns the next dialogue line in sequence.
     *
     * @return the dialogue line to display to the player
     */
    public String talk() {
        if (dialogueLines.isEmpty()) {
            return name + " has nothing to say.";
        }

        if (dialogueIndex >= dialogueLines.size()) {
            dialogueIndex = 0;      // resetting index
            return name + " has nothing more to say.";
        }

        String line = dialogueLines.get(dialogueIndex);
        dialogueIndex++;
        return line;
    }

    /**
     * Returns a list of object names this character will accept.
     *
     * @return a list of wanted object names
     */
    public List<String> getWantedObjects() {
        return new ArrayList<>(wantedObjects);
    }

    /**
     * Returns a list of attributes this character will accept.
     *
     * @return a list of wanted attributes
     */
    public List<String> getWantedAttributes() {
        return new ArrayList<>(wantedAttributes);
    }

    /**
     * Adds a specific object name that this character will accept.
     *
     * @param objectName the name of the object to add
     */
    public void addWantedObject(String objectName) {
        if (objectName != null && !wantedObjects.contains(objectName)) {
            wantedObjects.add(objectName);
        }
    }

    /**
     * Adds a specific attribute that this character will accept.
     *
     * @param attribute the attribute to add
     */
    public void addWantedAttribute(String attribute) {
        if (attribute != null && !wantedAttributes.contains(attribute)) {
            wantedAttributes.add(attribute);
        }
    }

    /**
     * Returns the items this character will give to the player
     * when a wanted item is received.
     *
     * @return a list of GameObject items to give
     */
    public List<GameObject> getItemsToGive() {
        return new ArrayList<>(itemsToGive);
    }

    /**
     * Sets the items this character will give to the player.
     *
     * @param itemsToGive the list of items to give
     */
    public void setItemsToGive(List<GameObject> itemsToGive) {
        this.itemsToGive = (itemsToGive != null)
                ? new ArrayList<>(itemsToGive)
                : new ArrayList<>();
    }

    /**
     * Indicates whether giving a wanted item to this character
     * should end the game.
     *
     * @return true if the game ends when this character is satisfied, false otherwise
     */
    public boolean isEndsGameOnGive() {
        return endsGameOnGive;
    }

    /**
     * Sets whether giving a wanted item to this character ends the game.
     *
     * @param endsGameOnGive true if the game should end, false otherwise
     */
    public void setEndsGameOnGive(boolean endsGameOnGive) {
        this.endsGameOnGive = endsGameOnGive;
    }

    /**
     * Called when the player uses the Give command on this character.
     * This method determines whether the given item is wanted based on
     * its name and attributes, and returns a CharacterResponse describing
     * the outcome.
     *
     * @param item the item being given to the character
     * @return a CharacterResponse describing the result of the interaction
     */
    public CharacterResponse receiveItem(GameObject item) {
        if (item == null) {
            return new CharacterResponse(
                    name + " has no need for that.",
                    false,
                    null,
                    false
            );
        }

        boolean accepted = false;

        // Check by object name
        if (wantedObjects.contains(item.getName())) {
            accepted = true;
        }

        // Check by attributes
        if (!accepted && item.getAttributes() != null) {
            for (String attr : item.getAttributes()) {
                if (wantedAttributes.contains(attr)) {
                    accepted = true;
                    break;
                }
            }
        }

        if (!accepted) {
            // Not wanted
            return new CharacterResponse(
                    name + " has no need for that.",
                    false,
                    null,
                    false
            );
        }

        // Accepted item
        return new CharacterResponse(
                name + " accepts the item.",
                true,
                new ArrayList<>(itemsToGive),
                endsGameOnGive
        );
    }

    public void addItemToHold(GameObject item) {
        if (item != null) {
            heldItems.add(item);
        }
    }

    public List<GameObject> getHeldItems() {
        return new ArrayList<>(heldItems);
    }

    // coordinate methods

    public String getImagePath() { return imagePath; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }

    /**
     * Returns a string representation of the character.
     *
     * @return a string containing the character's name and description
     */
    @Override
    public String toString() {
        return String.format("Character: %s\n%s", name, description);
    }

    /**
     * Checks if this character is equal to another object.
     * Characters are considered equal if they have the same name.
     *
     * @param obj the object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Character other = (Character) obj;
        return name != null && name.equals(other.name);
    }

    /**
     * Returns a hash code value for the character based on its name.
     *
     * @return the hash code of the character
     */
    @Override
    public int hashCode() {
        return (name != null) ? name.hashCode() : 0;
    }
}
