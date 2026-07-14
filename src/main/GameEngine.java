package main;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Basic game engine for the point-and-click adventure game.
 * Handles navigation and game state management.
 *
 * @author Naheen Mahboob, nbajpai2,
 * @author nbajpai2
 * @author Radman Heidari
 * @version 1.1
 */
public class GameEngine {
    private GameState gameState; // tracks mutable data within the game
    private GameData gameData; // static data loaded to populate game world
    private GameUI gameUI; // the UI
    private final Path jsonPath; // the json path

    /**
     * Constructs a GameEngine with the specified game state.
     *
     * @param gameState the current game state
     * @param gameData  the game data
     */
    public GameEngine(GameState gameState, GameData gameData, Path jsonPath) {
        this.gameState = gameState;
        this.gameData = gameData;
        this.jsonPath = jsonPath;
    }

    public void restartGame(Path jsonPath) throws IOException {
        GameDataHandler.LoadedGame loadedGame = GameDataHandler.loadFromJson(jsonPath);
        this.gameState = loadedGame.getGameState();
        this.gameData = loadedGame.getGameData();
        gameUI.setGameState(gameState);
    }


    /**
     * The path to the json file used to populate the game world
     *
     * @return the json path
     */
    public Path getJsonPath() {
        return jsonPath;
    }

    public void setGameUI(GameUI gameUI) {
        this.gameUI = gameUI;
    }

    /**
     * Returns the GameState associated with the game engine.
     *
     * @return the GameState
     */
    public GameState getGameState() {
        return gameState;
    }

    /**
     * Handles a command from the user.
     *
     * @param command the command to handle
     * @return response message based on the command result
     */
    public String handleCommand(Commands command) {
        switch (command.getType()) {
            // go changes the location if the door is unlocked
            case GO -> {
                return go(command.getPrimaryObject());
            }
            // pick up adds to inventory if there is space
            case PICK_UP -> {
                return pickUp(command.getPrimaryObject());
            }
            // drop puts item from inventory to location if there is space
            case DROP -> {
                return drop(command.getPrimaryObject());
            }
            // examine displays object descriptions, attributes and puzzles
            case EXAMINE -> {
                return examine(command.getPrimaryObject());
            }
            // solve puzzles
            case USE -> {
                return use(command.getPrimaryObject(), command.getSecondaryObject());
            }
            // gives object to NPC
            case GIVE -> {
                return give(command.getPrimaryObject());
            }
            // talks to NPC
            case TALK -> {
                return talk();
            }
            default -> {
                return "Unknown command.";
            }
        }
    }

    /**
     * Processes a "go" command using a door object to navigate to a new location.
     * Uses the current location from the game state, matches the door's connection label
     * against the location's connections, finds the target location, and updates the game state.
     *
     * @param doorObject the door object being used for navigation
     * @return success/failure message
     */
    public String go(GameObject doorObject) {
        // Check if the provided object is actually a door
        if (doorObject == null || !doorObject.isDoor()) {
            return "Error. Not a Door.";
        }

        // Check if the door is also a puzzle. If it is, it should not allow traveling until it is solved.
        if (doorObject.isPuzzleObject()) {
            if (!gameState.hasFlag(doorObject.getPuzzleFlag())) {
                gameState.nextTurn();
                return "You cannot use this door yet.";
            }
        }

        // Get the connection label from the door
        String connectionLabel = doorObject.getConnectionLabel();
        if (connectionLabel == null || connectionLabel.trim().isEmpty()) {
            return "Error. Door has no connection.";
        }

        // Get the current location from game state
        Location currentLocation = gameState.getCurrentLocation();
        if (currentLocation == null) {
            return "Error: No current location.";
        }

        // Get the target location using the connection label
        Location targetLocation = currentLocation.getLocationByConnectionLabel(connectionLabel);
        if (targetLocation == null) {
            return "Error. No such connected location.";
        }

        // Update the game state with the new location
        gameState.setCurrentLocation(targetLocation);
        gameState.nextTurn();
        return "You go to " + targetLocation.getName() + ".";
    }

    /**
     * Processes a "drop" command to place an object in the current location.
     * If the location has available drop zones, the object is placed in the next
     * available drop zone, with its coordinates updated to match.
     *
     * @param object the GameObject to drop in the current location
     * @return success/failure message
     */
    public String drop(GameObject object) {
        // Get the current location from game state
        Location currentLocation = gameState.getCurrentLocation();
        if (currentLocation == null || object == null) {
            return "Error.";
        }

        // Check if the location has available drop zones
        if (!currentLocation.hasAvailableDropZones()) {
            return "Cannot drop " + object.getName() + ".";
        }

        // Check whether the object is in the inventory or not
        if (!gameState.getInventory().contains(object)) {
            return "Error.";
        }

        // Add the object to the next available drop zone
        // Note: addObjectToDropZone internally calls location.addObject(object)
        Location.DropZone dropZone = currentLocation.addObjectToDropZone(object);

        if (dropZone != null) {
            // Update the object's coordinates to match the drop zone
            object.setPosition(dropZone.getX(), dropZone.getY());
            gameState.getInventory().removeItem(object);
            gameState.nextTurn();
            return "Dropped " + object.getName() + ".";
        }

        return "Error.";
    }

    /**
     * Processes a "pick up" command to add an object to the player's inventory.
     * Removes the object from the current location and adds it to the inventory.
     * Also handles severing containment relationships if the object is contained in another object.
     *
     * @param object the GameObject to pick up
     * @return success/failure message
     */
    public String pickUp(GameObject object) {
        // Get the current location from game state
        Location currentLocation = gameState.getCurrentLocation();
        if (currentLocation == null || object == null) {
            return "Error.";
        }

        // Check if the object is liftable
        if (!object.isLiftable()) {
            return "Error.";
        }

        // Check if the object exists in the current location
        if (!currentLocation.containsObject(object)) {
            return "Error.";
        }

        // Try to add the object to inventory
        boolean addedToInventory = gameState.getInventory().addItem(object);

        if (addedToInventory) {
            // Check if the object has any contained objects (which would be its container)
            List<GameObject> containedObjects = object.getContainedObjects();
            if (!containedObjects.isEmpty()) {
                // Get the container object (first one in the list)
                GameObject containerObject = containedObjects.getFirst();

                // Remove the container object from the object's contained objects list
                object.removeContainedObject(containerObject);

                // Remove the object from the container object's contained objects list
                containerObject.removeContainedObject(object);
            }

            // Remove the object from the location if successfully added to inventory
            currentLocation.removeObject(object);
            gameState.nextTurn();
            return object.getName() + " added to inventory.";
        } else {
            // Inventory is full
            return "Inventory is full.";
        }
    }

    /**
     * Processes an "examine" command to inspect an object.
     * For non-liftable objects: reveals contained objects and displays what was found.
     * For liftable objects: displays the object's attributes.
     *
     * @param object the GameObject to examine
     * @return examination results message
     */
    public String examine(GameObject object) {
        if (object == null) {
            return "Error. No object";
        }

        // Get the current location from game state
        Location currentLocation = gameState.getCurrentLocation();
        if (currentLocation == null || !(currentLocation.containsObject(object) || gameState.getInventory().contains(object))) {
            return "Error. There is no such object in this location or in the inventory";
        }

        StringBuilder message = new StringBuilder(object.getDescription());
        // Checks if the object is a puzzle
        if (object.isPuzzleObject()) {

            List<String> attributes = object.getAttributes(); // list of all puzzle attributes
            // Check if the puzzle flag is in the game state
            if (!gameState.hasFlag(object.getPuzzleFlag())) {
                // Puzzle flag not found - return the hint message
                attributes = new ArrayList<>(attributes.subList(0, attributes.size() - 1));
                if (attributes.isEmpty()) {
                    message.append("\nHmmm this ").append(object.getName()).append(" requires something.");
                } else {
                    message.append("\nHmmm this ").append(object.getName()).append(" requires something that's");
                    for (int i = 0; i < attributes.size(); i++) {
                        if (i > 0) {
                            if (i == attributes.size() - 1) {
                                message.append(" or ");
                            } else {
                                message.append(", ");
                            }
                        }
                        message.append(attributes.get(i));
                    }
                    message.append(".");
                }
                gameState.nextTurn();
                return message.toString();
            } else {
                // Puzzle flag found - state the description and the solved state attribute
                if (!attributes.isEmpty()) {
                    message.append("\nThe ").append(object.getName()).append(" is ").append(attributes.getLast()).append("!");
                }
            }
        }
        // By default, all puzzle objects are not liftable, so this if statement is always checked
        if (!object.isLiftable()) {
            // Regular non-liftable object, check for contained objects
            List<GameObject> containedObjects = object.getContainedObjects();
            if (!containedObjects.isEmpty()) {
                message.append("\n");
                // Set contained objects to visible and build message
                for (int i = 0; i < containedObjects.size(); i++) {
                    GameObject containedObject = containedObjects.get(i);
                    containedObject.setVisible(true);

                    if (i > 0) {
                        if (i == containedObjects.size() - 1) {
                            message.append(" and ");
                        } else {
                            message.append(", ");
                        }
                    }
                    message.append(containedObject.getName());
                }
                message.append(" found!");
            }
        } else {
            if (!(object.isPuzzleObject())) {
                // For liftable objects, display attributes
                List<String> attributes = object.getAttributes();
                if (attributes.isEmpty()) {
                    message.append("\nThe ").append(object.getName()).append(" has no attributes.");
                } else {
                    message.append("\nThe ").append(object.getName()).append(" is: ");
                    for (int i = 0; i < attributes.size(); i++) {
                        if (i > 0) {
                            if (i == attributes.size() - 1) {
                                message.append(" and ");
                            } else {
                                message.append(", ");
                            }
                        }
                        message.append(attributes.get(i));
                    }
                    message.append(".");
                }
            }
        }
        gameState.nextTurn();
        return message.toString();
    }


    /**
     * Processes a "use" command to use a solver object on a puzzle object.
     * Compares attributes between the objects and if they match, solves the puzzle.
     * Uses the examine method to increment the turn count and handle the resolution of the puzzle
     *
     * @param solverObject the GameObject being used to solve the puzzle
     * @param puzzleObject the puzzle GameObject being solved
     * @return success/failure message
     */
    public String use(GameObject solverObject, GameObject puzzleObject) {

        if (solverObject == null || puzzleObject == null) {
            return "Error. Cannot use that.";
        }

        // Check if puzzleObject has a puzzle flag
        if (!puzzleObject.isPuzzleObject() || puzzleObject.getPuzzleFlag().isEmpty()) {
            gameState.nextTurn();
            return solverObject.getName() + " can't be used on " + puzzleObject.getName() + ".";
        }

        // Check if the puzzleObject is already solved
        if (gameState.hasFlag(puzzleObject.getPuzzleFlag())) {
            gameState.nextTurn();
            return solverObject.getName() + " can't be used on " + puzzleObject.getName() + ".";
        }

        // Get the current location from game state
        Location currentLocation = gameState.getCurrentLocation();
        if (currentLocation == null) {
            return "Error. No current location.";
        }


        // Check if solver object exists in inventory or current location
        boolean solverInInventory = gameState.getInventory().contains(solverObject);
        boolean solverInLocation = currentLocation.containsObject(solverObject);

        if (!solverInInventory && !solverInLocation) {
            return "Error. " + solverObject.getName() + " is not available.";
        }

        // Check if puzzle object exists in current location or inventory
        if (!(currentLocation.containsObject(puzzleObject) || gameState.getInventory().contains(puzzleObject))) {
            return "Error. " + puzzleObject.getName() + " is not here.";
        }

        // If the solver object is also a puzzle object, and is not solved, the use command should fail
        if (solverObject.isPuzzleObject()) {
            if (!gameState.hasFlag(solverObject.getPuzzleFlag())) {
                return "Nothing happened...";
            }
        }

        // Normal non-liftable object can't be used
        if (!solverObject.isLiftable() && !solverObject.isPuzzleObject()) {
            return "Nothing happened...";
        }

        // Compare attributes - look for at least one common attribute
        List<String> puzzleAttributes = puzzleObject.getAttributes();
        List<String> solverAttributes = solverObject.getAttributes();

        boolean hasCommonAttribute = false;
        for (String puzzleAttr : puzzleAttributes) {
            if (solverAttributes.contains(puzzleAttr)) {
                hasCommonAttribute = true;
                break;
            }
        }

        if (!hasCommonAttribute) {
            gameState.nextTurn();
            return solverObject.getName() + " can't be used on " + puzzleObject.getName() + ".";
        }

        // Puzzle solved - add the puzzle flag to game state
        String puzzleFlag = puzzleObject.getPuzzleFlag();
        gameState.setFlag(puzzleFlag);

        // Remove solver object from game if it's not a liftable puzzle object itself
        if (solverObject.isLiftable()) {
            if (solverInInventory) {
                gameState.getInventory().removeItem(solverObject);
            } else {
                // The solver object is in the location. Remove container relationships if any (like in pickUp method)
                List<GameObject> containedObjects = solverObject.getContainedObjects();
                if (!containedObjects.isEmpty()) {
                    GameObject containerObject = containedObjects.getFirst();
                    solverObject.removeContainedObject(containerObject);
                    containerObject.removeContainedObject(solverObject);
                }
                currentLocation.removeObject(solverObject);
            }
        }

        // Before executing the final call to return to the UI, update the puzzle object and location to their secondary image paths.
        if (puzzleObject.hasSecondaryImage()){
            puzzleObject.setImagePath(puzzleObject.getSecondaryImagePath());
        }
        if (gameState.getCurrentLocation().hasSecondImage()){
            gameState.getCurrentLocation().setImagePath(gameState.getCurrentLocation().getSecondImagePath());
        }

        // Calls the examine method, which sees the newly solved puzzle, and returns the description, solved state,
        // reveals any hidden objects, and increments the turn count in the method itself.
        return examine(puzzleObject);
    }


    /**
     * Handles the TALK command.
     * - primary and secondary objects are null in Commands
     * - we determine which character to talk to based on the current location
     * <p>
     * Assumes there is at most one character in the current location.
     * <p>
     * turn into String
     *
     * @return true if a character was talked to, false otherwise
     */
    private String talk() {
        String lastCharacterMessage = "";
        Location currentLocation = gameState.getCurrentLocation();
        if (currentLocation == null) {
            lastCharacterMessage = "You are nowhere. There is no one to talk to.";
            return lastCharacterMessage;
        }

        List<Character> characters = currentLocation.getCharacters();
        if (characters == null || characters.isEmpty()) {
            lastCharacterMessage = "There is no one to talk to here.";
            return lastCharacterMessage;
        }

        Character character = characters.get(0);
        String dialogue = character.talk();
        lastCharacterMessage = dialogue;

        gameState.nextTurn();
        return lastCharacterMessage;
    }

    /**
     * NHandles the GIVE command.
     * <p>
     * According to the design:
     * - primary object = item being given
     * - secondary object = null
     * - we determine which character to give to based on the current location
     *
     * @param item the GameObject being given to the character (primary object)
     * @return true if the give interaction succeeded and item was accepted, false otherwise
     */
    private String give(GameObject item) {
        String lastCharacterMessage = "";
        if (item == null) {
            lastCharacterMessage = "You must choose something to give.";
            return lastCharacterMessage;
        }

        Location currentLocation = gameState.getCurrentLocation();
        if (currentLocation == null) {
            lastCharacterMessage = "You are nowhere. You cannot give items here.";
            return lastCharacterMessage;
        }

        // Check that the item is actually in the inventory
        if (!gameState.getInventory().contains(item)) {
            lastCharacterMessage = "You don't seem to have that item.";
            return lastCharacterMessage;
        }

        List<Character> characters = currentLocation.getCharacters();
        if (characters == null || characters.isEmpty()) {
            lastCharacterMessage = "There is no one here to give that to.";
            return lastCharacterMessage;
        }

        Character character = characters.get(0);
        CharacterResponse response = character.receiveItem(item);
        lastCharacterMessage = response.getMessage();
        if (!response.isAccepted()) {
            return lastCharacterMessage;
        }

        // Remove the given item from inventory
        gameState.getInventory().removeItem(item);

        // Try to add any items the character gives back
        for (GameObject reward : response.getItemsGiven()) {
            if (reward != null) {
                boolean added = gameState.getInventory().addItem(reward);

                if (!added) {
                    // if inventory full, character should keep the reward
                    character.addItemToHold(reward);
                }
            }
        }
        gameState.nextTurn();
        return lastCharacterMessage;
    }
}