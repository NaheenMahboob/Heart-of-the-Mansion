package main;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the outcome of giving an item to a character.
 * Includes a message to display, whether the item was accepted,
 * any items the character gives to the player, and whether the
 * game should end as a result of this interaction.
 *
 * returned from Character.receiveItem().
 *
 * @author nbajpai2
 * @version 1.1
 */
public class CharacterResponse {

    private String message;
    private boolean accepted;
    private List<GameObject> itemsGiven;
    private boolean endsGame;

    /**
     * Constructs a new CharacterResponse.
     *
     * @param message the message to display to the player
     * @param accepted true if the character accepted the item
     * @param itemsGiven the list of items given to the player (may be null)
     * @param endsGame true if the game should end after this interaction
     */
    public CharacterResponse(String message,
                             boolean accepted,
                             List<GameObject> itemsGiven,
                             boolean endsGame) {
        this.message = message;
        this.accepted = accepted;
        this.itemsGiven = (itemsGiven != null)
                ? new ArrayList<>(itemsGiven)
                : new ArrayList<>();
        this.endsGame = endsGame;
    }

    /**
     * Returns the message describing the result of the interaction.
     *
     * @return the message to display to the player
     */
    public String getMessage() {
        return message;
    }

    /**
     * Returns whether the character accepted the item.
     *
     * @return true if the item was accepted, false otherwise
     */
    public boolean isAccepted() {
        return accepted;
    }

    /**
     * Returns the list of items given to the player.
     * A defensive copy is returned to preserve encapsulation.
     *
     * @return a list of items given to the player
     */
    public List<GameObject> getItemsGiven() {
        return new ArrayList<>(itemsGiven);
    }

    /**
     * Returns whether the game should end after this interaction.
     *
     * @return true if the game should end, false otherwise
     */
    public boolean isEndsGame() {
        return endsGame;
    }

    /**
     * Returns a string representation of the response.
     *
     * @return a string containing the message and accepted flag
     */
    @Override
    public String toString() {
        return String.format("CharacterResponse[accepted=%s, message=%s]",
                accepted, message);
    }
}

