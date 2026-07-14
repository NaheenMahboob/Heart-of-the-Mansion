package main;

/**
 * Represents a command the user inputs into the game
 * Contains a primary object, secondary object, and command type to denote which command is being used
 *
 * @author ssing863
 * @author mmahbo
 * @version 1.1
 */
public final class Commands {
    private final CommandType type;
    private final GameObject primaryObject;
    private GameObject secondaryObject = null;

    /**
     * Constructor used to create the command object
     *
     * @param type            Command type
     * @param primaryObject   First object being used
     * @param secondaryObject Second object being used
     */
    public Commands(CommandType type, GameObject primaryObject, GameObject secondaryObject) {
        this.type = type;
        this.primaryObject = primaryObject;
        this.secondaryObject = secondaryObject;
    }

    /**
     * Constructor used to create the command object
     *
     * @param type          Command type
     * @param primaryObject First object being used
     */
    public Commands(CommandType type, GameObject primaryObject) {
        this.type = type;
        this.primaryObject = primaryObject;
    }

    /**
     * Will return the type of the command
     *
     * @return Command type
     */
    public CommandType getType() {
        return type;
    }

    /**
     * Will return the primary object in the command
     *
     * @return Primary object
     */
    public GameObject getPrimaryObject() {
        return primaryObject;
    }

    /**
     * Will return the secondary object in the command
     *
     * @return Secondary object
     */
    public GameObject getSecondaryObject() {
        return secondaryObject;
    }

    /**
     * Will return true or false depending on if the command has a primary object associated with it
     *
     * @return True or False
     */
    public boolean hasPrimaryObject() {
        return primaryObject != null;
    }

    /**
     * Will return true or false depending on if the command has a secondary object associated with it
     *
     * @return True or False
     */
    public boolean hasSecondaryObject() {
        return secondaryObject != null;
    }
}