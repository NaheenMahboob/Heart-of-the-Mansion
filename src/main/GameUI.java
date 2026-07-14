package main;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.event.MouseAdapter;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import javax.imageio.ImageIO;
import javax.swing.Timer;
import javax.swing.JPopupMenu;
import javax.swing.JMenuItem;
import java.awt.Rectangle;

/**
 * This class will represent and handle all user inputs to the screen as well as drawing all
 * objects, locations, and characters to the screen.
 * It also manages the start, instructions, and ending screens.
 * 
 * @author Sachin Singh (ssing863) (251380484)
 * @author Mher Khatylan (MKhalaty) (251350840)
 * @version 1.1
 */
public class GameUI extends JPanel {

    private final GameEngine game;
    private GameState gameState;

    //Simple internal cache so retrieving images is a faster process and appears smoother
    private final Map<String, BufferedImage> imageCache = new HashMap<>();

    private final Font hudFont;
    private final Font inventoryFont;
    private final Font hoverFont;
    private final Font endingButtonFont;

    private static final int INVENTORY_HEIGHT = 90;
    private static final int HUD_MARGIN = 15;
    private static final int MAX_TURN_COUNT = 150;

    //Used to keep track of what state the game is currently in either starting screen, instructions screen, gameplay, or ending screen
    private enum UIScreen {
        START,
        INSTRUCTIONS,
        GAMEPLAY,
        ENDING
    }

    private UIScreen currentScreen = UIScreen.START;

    //Image paths for the three non-gameplay screens
    private static final String START_IMAGE_PATH        = "image/start_screen.png";
    private static final String INSTRUCTIONS_IMAGE_PATH = "image/instructions_screen.png";
    private static final String ENDING_IMAGE_PATH_WIN       = "image/ending_screen_win.png";
    private static final String ENDING_IMAGE_PATH_LOSE = "image/ending_screen_lose.png";

    //Ending screen button bounds
    private Rectangle restartButtonBounds;
    private Rectangle exitButtonBounds;

    private GameObject hoveredObject;
    private GameObject selectedObject;
    private Character hoveredCharacter;
    private String hoverMessage;

    //Command handling state so the UI knows what it is waiting for from the user
    private enum CommandPhase {
        WAITING_FOR_FIRST_TARGET,
        WAITING_FOR_SECOND_TARGET
    }

    //Initially the phase is waiting for the first target to be clicked
    private CommandPhase commandPhase = CommandPhase.WAITING_FOR_FIRST_TARGET;

    //First click, could be a character or object
    private GameObject firstClickedObject;
    private Character firstClickedCharacter;

    //Which command was chosen from the menu
    private CommandType pendingCommandType;

    //Message returned from Game.handleCommand, drawn briefly
    private String commandMessage;
    private Timer commandMessageTimer;

    //Popup menu for commands
    private JPopupMenu commandMenu;

    /**
     * This constructor will initialize all variables needed when the UI boots for the first time
     * 
     * @param game Game class instance used to obtain GameState class.
     */
    public GameUI(GameEngine game) {
        this.game = game;
        this.gameState = game.getGameState();

        this.hudFont = new Font("SansSerif", Font.BOLD, 18);
        this.inventoryFont = new Font("SansSerif", Font.PLAIN, 14);
        this.hoverFont = new Font("SansSerif", Font.PLAIN, 14);
        this.endingButtonFont = new Font("SansSerif", Font.BOLD, 20);

        setDoubleBuffered(true);
        setFocusable(true);

        //Mouse listener to check for hovering over an object / character
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                handleMouseMoved(e.getX(), e.getY());
            }
        });

        //Mouse listener for clicks
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleMousePressed(e.getX(), e.getY());
            }
        });
    }

    /**
     * Updates the UI to use a new GameState instance (used on restart).
     * This is called by the Game class after it reloads from JSON.
     *
     * @param newState Fresh GameState instance for a new playthrough
     */
    public void setGameState(GameState newState) {
        if (newState == null) {
            throw new IllegalArgumentException("newState cannot be null");
        }

        this.gameState = newState;

        //Clear any in-progress command / selection UI
        commandPhase = CommandPhase.WAITING_FOR_FIRST_TARGET;
        pendingCommandType = null;
        firstClickedObject = null;
        firstClickedCharacter = null;
        selectedObject = null;
        hoveredObject = null;
        hoveredCharacter = null;
        hoverMessage = null;

        //Clear any command message + timer
        commandMessage = null;
        if (commandMessageTimer != null && commandMessageTimer.isRunning()) {
            commandMessageTimer.stop();
        }

        //Close any open command menu
        if (commandMenu != null) {
            commandMenu.setVisible(false);
        }

        //Go back to the start screen; user can click through again
        currentScreen = UIScreen.START;

        repaint();
    }

    /**
     * This method will be used to either obtain an image from the internal cache or the file system.
     *
     * @param path path to where the image lives in the file system
     * @return a buffered image, or null if loading failed
     */
    private BufferedImage getImage(String path) {
        if (path == null || path.isEmpty()) return null;

        //Attempt to obtain image from cach
        BufferedImage cached = imageCache.get(path);
        if (cached != null || imageCache.containsKey(path)) {
            return cached;
        }

        //If image is not in the cache, fetch it from the file system and add it to the image cache
        try {
            File f = new File(path);
            BufferedImage img = ImageIO.read(f);
            imageCache.put(path, img);
            return img;
        } catch (Exception e) {
            System.err.println("FAILED to load image from path: " + path);
            imageCache.put(path, null);
            return null;
        }
    }

    /**
     * Main paint entry for the UI class, will call all private helper methods to draw the location,
     * objects, inventory, HUD, messages, and characters OR the start/instructions/ending screens.
     * 
     * @param g Represents the graphics object provided by Java Swing
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);

        //We will have different painting done for different states of the current game
        switch (currentScreen) {
            case START:
                drawFullScreenImage(g2, START_IMAGE_PATH);
                break;

            case INSTRUCTIONS:
                drawFullScreenImage(g2, INSTRUCTIONS_IMAGE_PATH);
                break;

            case GAMEPLAY:
                drawBackgroundScene(g2);
                drawLocationObjects(g2);
                drawCharacters(g2);
                drawInventoryBar(g2);
                drawHUD(g2);
                drawHoverMessage(g2);
                drawCommandMessage(g2);
                break;

            case ENDING:
                if (gameState.getTurnCount() <= MAX_TURN_COUNT && gameState.getCurrentLocation().isEndingLocation()){
                    drawFullScreenImage(g2, ENDING_IMAGE_PATH_WIN);
                    drawEndingButtons(g2);
                } else {
                    drawFullScreenImage(g2, ENDING_IMAGE_PATH_LOSE);
                    drawEndingButtons(g2);
                }
                
                
                break;
        }
    }

    /**
     * This method will draw the full screen image, either the location, or one of the menu screens
     * 
     * @param g2 2D graphics object provided by Java Swing
     * @param path Path of the full screen image in the file system
     */
    private void drawFullScreenImage(Graphics2D g2, String path) {
        BufferedImage img = getImage(path);
        if (img == null) return;

        int w = getWidth();
        int h = getHeight();
        
        //This switch case will allow the UI to determine whether or not to print text to the screen denoting the end of the game
        switch(currentScreen){
            case GAMEPLAY:
                g2.drawImage(img, 0, 0, w, h, null);
           case INSTRUCTIONS:
                g2.drawImage(img, 0, 0, w, h, null);
            case ENDING:
                g2.drawImage(img, 0, 0, w, h, null);
                if (gameState.getTurnCount() < MAX_TURN_COUNT && gameState.isEndGame()){
                    //If successful escape
                } else{
                    //unsuccessful escape
                }
            case START:
                g2.drawImage(img, 0, 0, w, h, null);
        }
    }

    /**
     * This method will draw the buttons to the ending screen for the user to choose to play again or exit the gmae
     * 
     * @param g2 2D Graphics object provide by Java Swing
     */
    private void drawEndingButtons(Graphics2D g2) {
        int panelW = getWidth();
        int panelH = getHeight();

        int buttonWidth = 220;
        int buttonHeight = 60;

        int startX = (panelW - buttonWidth - 300) / 2;

        int y = (panelH - buttonHeight) - 10;

        //Restart button
        int restartX = startX;

        //Exit button
        int exitX = startX + buttonWidth + 100;

        restartButtonBounds = new Rectangle(restartX, y, buttonWidth, buttonHeight);
        exitButtonBounds = new Rectangle(exitX, y, buttonWidth, buttonHeight);

        g2.setFont(endingButtonFont);

        //Restart Button
        drawButton(g2, restartButtonBounds, "Restart Game");

        //Exit Button
        drawButton(g2, exitButtonBounds, "Exit");
    }

    /**
     * This method will be used to draw both buttons on the ending screen of the game
     * 
     * @param g2 2D Graphics object provided by Java Swing
     * @param bounds Bounds of the button
     * @param label Label to go inside of the button
     */
    private void drawButton(Graphics2D g2, Rectangle bounds, String label) {
        //Background
        g2.setColor(new Color(0, 0, 0, 180));
        g2.fillRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 15, 15);

        //Border
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 15, 15);

        //Text centered
        int textWidth = g2.getFontMetrics().stringWidth(label);
        int textHeight = g2.getFontMetrics().getHeight();
        int ascent = g2.getFontMetrics().getAscent();

        int textX = bounds.x + (bounds.width - textWidth) / 2;
        int textY = bounds.y + (bounds.height - textHeight) / 2 + ascent - 2;

        g2.drawString(label, textX, textY);
    }

    /**
     * This method will be used to draw the background scene (Also known as the location)
     * 
     * @param g2 2D graphics object provided by Java Swing
     */
    private void drawBackgroundScene(Graphics2D g2) {
        Location current = gameState.getCurrentLocation();
        if (current == null) return;

        BufferedImage bg = getImage(current.getImagePath());
        if (bg == null) return;

        int panelW = getWidth();
        int panelH = getHeight();

        g2.drawImage(bg, 0, 0, panelW, panelH, null);

        //Everytime 
        if (current.isEndingLocation() && gameState.getTurnCount() <= MAX_TURN_COUNT){
            showEndingScreen();
        }

        if (gameState.getTurnCount() > MAX_TURN_COUNT){
            showEndingScreen();
        }
    }

    /**
     * Will draw all the current objects in the location from the coordinates in the object
     * representing the bottom middle of the image.
     * 
     * @param g2 2D graphics object provided by Java Swing
     */
    private void drawLocationObjects(Graphics2D g2) {
        Location current = gameState.getCurrentLocation();
        if (current == null) return;

        int panelW = getWidth();
        int panelH = getHeight();
        List<GameObject> objects = current.getObjects();
        if (objects == null) return;

        //First pass in order to draw all non-liftable objects
        for (GameObject obj : objects) {
            if (obj == null || !obj.isVisible()) continue;
            if (!obj.isLiftable()){
                BufferedImage sprite = getImage(obj.getImagePath());
                if (sprite == null) continue;

                double xRatio = obj.getX();
                double yRatio = obj.getY();
                double wRatio = obj.getWidth();
                double hRatio = obj.getHeight();

                //Convert ratios to pixel values (bottom-middle coordinates)
                int centerX = (int) (xRatio * panelW);
                int bottomY = (int) (yRatio * panelH);

                int baseW = (int) (wRatio * panelW);
                int baseH = (int) (hRatio * panelH);

                //Apply scaling only if object is in a dropzone
                double scale = getDropZoneScale(current, obj);
                int w = (int) (baseW * scale);
                int h = (int) (baseH * scale);

                //Convert bottom-middle to top-left coordinates
                int x = centerX - baseW / 2;
                int y = bottomY - baseH;

                g2.drawImage(sprite, x, y, w, h, null);

                if (obj == hoveredObject || obj == selectedObject) {
                    g2.setColor(Color.YELLOW);
                    g2.setStroke(new BasicStroke(2));
                    g2.drawRect(x, y, w, h);
                }
            }
            
        }
        //Second pass in order to draw location objects that are liftable ontop of non-liftable ones
        for (GameObject obj : objects) {
            if (obj == null || !obj.isVisible()) continue;
            if (!obj.isLiftable()) continue;

            BufferedImage sprite = getImage(obj.getImagePath());
            if (sprite == null) continue;

            double xRatio = obj.getX();
            double yRatio = obj.getY();
            double wRatio = obj.getWidth();
            double hRatio = obj.getHeight();

            //Convert ratios to pixel values (bottom-middle coordinates)
            int centerX = (int) (xRatio * panelW);
            int bottomY = (int) (yRatio * panelH);

            int baseW = (int) (wRatio * panelW);
            int baseH = (int) (hRatio * panelH);

            //Apply scaling only if object is in a dropzone
            double scale = getDropZoneScale(current, obj);
            int w = (int) (baseW * scale);
            int h = (int) (baseH * scale);

            //Convert bottom-middle to top-left coordinates
            int x = centerX - baseW / 2;
            int y = bottomY - baseH;

            g2.drawImage(sprite, x, y, w, h, null);

            if (obj == hoveredObject || obj == selectedObject) {
                g2.setColor(Color.YELLOW);
                g2.setStroke(new BasicStroke(2));
                g2.drawRect(x, y, w, h);
            }
        }
    }

    /**
     * Draws all characters in the current location using the same
     * ratio-based bottom-middle coordinate system as GameObjects.
     *
     * @param g2 The 2D graphics context
     */
    private void drawCharacters(Graphics2D g2) {
        Location current = gameState.getCurrentLocation();
        if (current == null) return;

        List<Character> characters = current.getCharacters();
        if (characters == null || characters.isEmpty()) return;

        int panelW = getWidth();
        int panelH = getHeight();

        for (Character npc : characters) {
            if (npc == null) continue;

            BufferedImage sprite = getImage(npc.getImagePath());
            if (sprite == null) continue;

            //Ratios stored in Character
            double xRatio = npc.getX();
            double yRatio = npc.getY();
            double wRatio = npc.getWidth();
            double hRatio = npc.getHeight();

            //Convert ratios to pixel values
            int centerX = (int)(xRatio * panelW);
            int bottomY = (int)(yRatio * panelH);

            int w = (int)(wRatio * panelW);
            int h = (int)(hRatio * panelH);

            //Convert bottom-middle to top-left
            int x = centerX - w / 2;
            int y = bottomY - h;

            //Draw character
            g2.drawImage(sprite, x, y, w, h, null);

            //Highlight character when hovered
            if (npc == hoveredCharacter) {
                g2.setColor(Color.CYAN);
                g2.setStroke(new BasicStroke(2));
                g2.drawRect(x, y, w, h);
            }
        }
    }

    /**
     * Will draw the inventory bar and all items in the inventory bar as well.
     * 
     * @param g2 2D graphics objects provided by Java Swing
     */
    private void drawInventoryBar(Graphics2D g2) {
        int panelW = getWidth();
        int barWidth = (int)(panelW * 0.6);
        int panelH = getHeight();

        int invY = panelH - INVENTORY_HEIGHT;
        int invX = (panelW - barWidth) / 2;

        //Background of inventory bar
        g2.setColor(new Color(0, 0, 0, 180));
        g2.fillRect(invX, invY, barWidth, INVENTORY_HEIGHT);

        GameObject[] items = gameState.getInventory().getSlots();
        if (items == null || items.length == 0) return;

        int padding = 30;
        int slot = (int)(INVENTORY_HEIGHT * 0.55);

        int x = invX + padding;
        int y = invY + 10;

        g2.setFont(inventoryFont);

        for (GameObject item : items) {
            if (item == null) {
                x += slot + padding;
                continue;
            }

            //Drawing slot backgrounds
            g2.setColor(new Color(50, 50, 50, 200));
            g2.fillRect(x, y, slot, slot);
            g2.setColor(Color.WHITE);
            g2.drawRect(x, y, slot, slot);

            //Drawing item in the slot
            BufferedImage icon = getImage(item.getImagePath());
            if (icon != null) {
                g2.drawImage(icon, x + 4, y + 4, slot - 8, slot - 8, null);
            }

            //Adding the item name below the slot
            String name = item.getName();
            if (name != null) {
                Font smallFont = inventoryFont.deriveFont(10f);
                int textY = invY + INVENTORY_HEIGHT - 10;
                g2.setFont(smallFont);
                g2.setColor(Color.WHITE);
                g2.drawString(name, x, textY);
                g2.setFont(inventoryFont);
            }

            x += slot + padding;

            if (x + slot > invX + barWidth) {
                break;
            }
        }
    }

    /**
     * This method will draw the HUD to the screen including turn count and current location
     * 
     * @param g2 A 2D graphics object provided by Java Swing
     */
    private void drawHUD(Graphics2D g2) {
        g2.setFont(hudFont);

        //Drawing the current location to the screen
        Location loc = gameState.getCurrentLocation();
        String name = (loc != null) ? loc.getName() : "Unknown";

        //Drawing the turncount to the screen
        String text = "Turn: " + gameState.getTurnCount() + "   |   " + name;

        int x = HUD_MARGIN;
        int y = HUD_MARGIN + g2.getFontMetrics().getAscent();

        g2.setColor(new Color(0, 0, 0, 150));
        g2.drawString(text, x + 2, y + 2);

        g2.setColor(Color.WHITE);
        g2.drawString(text, x, y);
    }

    /**
     * This will draw the name of the object or NPC to the screen when it is being hovered over
     * 
     * @param g2 A 2D Graphics Object provided by Java Swing
     */
    private void drawHoverMessage(Graphics2D g2) {
        if (hoverMessage == null || hoverMessage.isEmpty()) return;

        int panelH = getHeight();
        int invY = panelH - INVENTORY_HEIGHT;

        g2.setFont(hoverFont);

        int x = (int)(getWidth() / 2);
        int y = invY - 8;

        g2.setColor(new Color(0, 0, 0, 160));
        g2.drawString(hoverMessage, x + 2, y + 2);

        g2.setColor(Color.WHITE);
        g2.drawString(hoverMessage, x, y);
    }

    /**
     * This method will draw the returned command message to the screen for the user to see what happened
     * 
     * @param g2 2D Graphics Object provided by Java Swiing
     */
    private void drawCommandMessage(Graphics2D g2) {
        if (commandMessage == null || commandMessage.isEmpty()) return;

        g2.setFont(hoverFont);

        int panelW = getWidth();
        int panelH = getHeight();
        int invY = panelH - INVENTORY_HEIGHT;

        int textWidth = g2.getFontMetrics().stringWidth(commandMessage);
        int textHeight = g2.getFontMetrics().getHeight();
        int ascent = g2.getFontMetrics().getAscent();

        int x = (panelW - textWidth) / 2;
        int y = invY - 30;

        g2.setColor(new Color(0, 0, 0, 180));
        g2.fillRoundRect(x - 8, y - ascent - 4,
                         textWidth + 16, textHeight + 8,
                         10, 10);

        g2.setColor(Color.WHITE);
        g2.drawString(commandMessage, x, y);
    }

    /**
     * This method will handle hovering over an object when in the Gameplay state of the game
     * 
     * @param mouseX Current mouse x
     * @param mouseY Current mouse y
     */
    private void handleMouseMoved(int mouseX, int mouseY) {
        if (currentScreen != UIScreen.GAMEPLAY) {
            if (hoverMessage != null || hoveredObject != null || hoveredCharacter != null) {
                hoveredObject = null;
                hoveredCharacter = null;
                hoverMessage = null;
                repaint();
            }
            return;
        }

        GameObject obj = findObjectAt(mouseX, mouseY);
        Character npc = findCharacterAt(mouseX, mouseY);

        //Priority: object over NPC if both overlap at the same spot which they should not
        String newHoverMessage = null;
        if (obj != null) {
            newHoverMessage = obj.getName();
        } else if (npc != null) {
            newHoverMessage = npc.getName();
        }

        if (obj != hoveredObject || npc != hoveredCharacter) {
            hoveredObject = obj;
            hoveredCharacter = npc;
            hoverMessage = newHoverMessage;
            repaint(); //Automatic redraw when the target changes
        }
    }

    /**
     * This method will handle all mouse clicks at any point during the game.
     * 
     * @param mouseX Mouse click x
     * @param mouseY Mouse click y
     */
    private void handleMousePressed(int mouseX, int mouseY) {
        switch (currentScreen) {
            case START:
                //Any click moves to instructions
                currentScreen = UIScreen.INSTRUCTIONS;
                repaint();
                return;

            case INSTRUCTIONS:
                //Any click moves to gameplay
                currentScreen = UIScreen.GAMEPLAY;
                repaint();
                return;

            case ENDING:
                handleEndingClick(mouseX, mouseY);
                return;

            case GAMEPLAY:
                //Fall through to command handling
                break;
        }

        //When in the gameplay state we will simply use the commandHandling logic
        switch (commandPhase) {
            case WAITING_FOR_FIRST_TARGET:
                handleFirstClick(mouseX, mouseY);
                break;
            case WAITING_FOR_SECOND_TARGET:
                handleSecondClickForCommand(mouseX, mouseY);
                break;
        }
    }

    /**
     * This method will handle a click on the ending screen so that the user can either restart or exit
     * 
     * @param mouseX Mouse click x
     * @param mouseY Mouse click y
     */
    private void handleEndingClick(int mouseX, int mouseY) {
        if (restartButtonBounds != null && restartButtonBounds.contains(mouseX, mouseY)) {
            try{
                game.restartGame(game.getJsonPath());
            } catch (Exception e){
                e.printStackTrace();
            }
            resetCommandState();
            currentScreen = UIScreen.START;
            repaint();
            return;
        }

        if (exitButtonBounds != null && exitButtonBounds.contains(mouseX, mouseY)) {
            //Exit the entire program
            System.exit(0);
        }
    }

    /**
     * This method will handle the first click when a user selects an object and store it to be passed along to Game later
     * 
     * @param mouseX Mouse click x
     * @param mouseY Mouse click y
     */
    private void handleFirstClick(int mouseX, int mouseY) {
        //Try inventory first
        GameObject inventoryObj = findInventoryObjectAt(mouseX, mouseY);
        if (inventoryObj != null) {
            firstClickedObject = inventoryObj;
            firstClickedCharacter = null;

            selectedObject = firstClickedObject;
            repaint();

            showCommandMenuForSelection(mouseX, mouseY);
            return;
        }

        //Otherwise, try scene objects / characters
        GameObject obj = findObjectAt(mouseX, mouseY);
        Character npc = findCharacterAt(mouseX, mouseY);

        firstClickedObject = null;
        firstClickedCharacter = null;

        if (obj != null) {
            firstClickedObject = obj;
        } else if (npc != null) {
            firstClickedCharacter = npc;
        } else {
            return;
        }

        selectedObject = firstClickedObject;
        repaint();

        //Display the command menu for selection
        showCommandMenuForSelection(mouseX, mouseY);
    }

    /**
     * This method will determine the available commands for the object selected and then will display the menu for selection
     * 
     * @param mouseX Mouse click x
     * @param mouseY Mouse click y
     */
    private void showCommandMenuForSelection(int mouseX, int mouseY) {
        if (commandMenu != null) {
            commandMenu.setVisible(false);
        }

        List<CommandType> options = new ArrayList<>();

        boolean inventoryHasItems = inventoryHasAnyItem();

        if (firstClickedCharacter != null) {
            //Clicked on a character
            options.add(CommandType.TALK);

            //GIVE only available when first click is NPC and inventory has items
            if (inventoryHasItems) {
                options.add(CommandType.GIVE);
            }
        } else if (firstClickedObject != null) {
            GameObject obj = firstClickedObject;

            //EXAMINE always available
            options.add(CommandType.EXAMINE);

            boolean inInventory = isInInventory(obj);
            
            //USE if this is a liftable object
            if (obj.isLiftable() || obj.isPuzzleObject()) {
                options.add(CommandType.USE);
            }
            if (inInventory) {
                //Always allow DROP; Game decides if it is valid based on drop zones.
                options.add(CommandType.DROP);
            } else {
                //World object
                if (obj.isDoor()) {
                    options.add(CommandType.GO);
                }

                if (obj.isLiftable()) {
                    options.add(CommandType.PICK_UP);
                }
            }
        }

        if (options.isEmpty()) {
            return;
        }

        commandMenu = new JPopupMenu();

        for (CommandType type : options) {
            String label = commandTypeToLabel(type);
            JMenuItem item = new JMenuItem(label);
            item.addActionListener(e -> {
                //When clicked, we choose the command and close menu
                if (commandMenu != null) {
                    commandMenu.setVisible(false);
                }
                onCommandChosen(type);
            });
            commandMenu.add(item);
        }

        //Small offset so cursor isn't directly on menu
        commandMenu.show(this, mouseX + 5, mouseY + 5);
    }

    /**
     * This is used to have a more user friendly commandType pop up in the menu
     * 
     * @param type Type to convert to user friendly version
     * @return Returns a string containing the user friendly version
     */
    private String commandTypeToLabel(CommandType type) {
        switch (type) {
            case GO:       return "Go";
            case EXAMINE:  return "Examine";
            case PICK_UP:  return "Pick up";
            case DROP:     return "Drop";
            case USE:      return "Use";
            case TALK:     return "Talk";
            case GIVE:     return "Give";
            default:       return type.name();
        }
    }

    /**
     * This method is called when the user selects a command they want to execute, it will determine if another object is needed or not
     * And if another object is needed, it will wait for another click from the user
     * @param commandType
     */
    private void onCommandChosen(CommandType commandType) {
        pendingCommandType = commandType;

        //USE always needs a second object
        if (commandType == CommandType.USE) {
            commandPhase = CommandPhase.WAITING_FOR_SECOND_TARGET;
            return;
        }

        //GIVE always needs a second object (object to give) when first click is NPC
        if (commandType == CommandType.GIVE && firstClickedCharacter != null) {
            commandPhase = CommandPhase.WAITING_FOR_SECOND_TARGET;
            return;
        }

        //All other commands are immediate (no second object selection needed)
        Commands cmd = buildImmediateCommand(commandType);
        if (cmd == null) {
            resetCommandState();
            return;
        }

        String result = game.handleCommand(cmd);
        if (result != null && !result.isEmpty()) {
            showCommandMessage(result);
        }

        resetCommandState();
    }

    /**
     * This method will be used to build an immediate, one click command
     * 
     * @param type CommandType to build
     * @return The build command data type
     */
    private Commands buildImmediateCommand(CommandType type) {
        switch (type) {
            case TALK:
                //TALK: just enum, no objects
                return new Commands(CommandType.TALK, null, null);

            case EXAMINE:
                //If we clicked an object, examine that object
                if (firstClickedObject != null) {
                    return new Commands(CommandType.EXAMINE, firstClickedObject, null);
                }
                //If we clicked a character, examine the character
                if (firstClickedCharacter != null) {
                    return new Commands(CommandType.EXAMINE, null, null);
                }
                return null;

            case PICK_UP:
            case DROP:
            case GO:
                if (firstClickedObject != null) {
                    return new Commands(type, firstClickedObject, null);
                }
                return null;

            default:
                //USE and GIVE are handled via second-click logic
                return null;
        }
    }

    /**
     * This method will take handle the second clicke object. Once it has the second clicke object, it will create the command
     * object and will call game.handleCommand with it
     * 
     * @param mouseX Mouse click x
     * @param mouseY Mouse click y
     */
    private void handleSecondClickForCommand(int mouseX, int mouseY) {
        //Second object can come from inventory OR scene
        GameObject secondObject = findInventoryObjectAt(mouseX, mouseY);
        if (secondObject == null) {
            secondObject = findObjectAt(mouseX, mouseY);
        }

        //If player didn't click on an object, cancel the command
        if (secondObject == null) {
            resetCommandState();
            return;
        }

        Commands cmd = null;

        if (pendingCommandType == CommandType.USE) {
            //USE: use firstClickedObject with secondObject
            cmd = new Commands(CommandType.USE, firstClickedObject, secondObject);
        } else if (pendingCommandType == CommandType.GIVE && firstClickedCharacter != null) {
            //GIVE: object being given is the second click; NPC is implicit
            cmd = new Commands(CommandType.GIVE, secondObject, null);
        }

        if (cmd != null) {
            String result = game.handleCommand(cmd);
            if (result != null && !result.isEmpty()) {
                showCommandMessage(result);
            }
        }

        resetCommandState();
    }

    /**
     * Show a short lived command message that will disappear after 3 seconds
     * 
     * @param message Message to be shown
     */
    private void showCommandMessage(String message) {
        commandMessage = message;

        if (commandMessageTimer != null && commandMessageTimer.isRunning()) {
            commandMessageTimer.stop();
        }

        commandMessageTimer = new Timer(3000, e -> {
            commandMessage = null;
            repaint();
        });
        commandMessageTimer.setRepeats(false);
        commandMessageTimer.start();

        repaint();
    }

    /**
     * Resets the command state so that the UI is waiting to complete another command
     */
    private void resetCommandState() {
        commandPhase = CommandPhase.WAITING_FOR_FIRST_TARGET;
        pendingCommandType = null;
        firstClickedObject = null;
        firstClickedCharacter = null;
        selectedObject = null;
        if (commandMenu != null) {
            commandMenu.setVisible(false);
        }
        repaint();
    }

    /**
     * Returns the inventory object at the mouse click, or none if there is no inventory object therer
     * 
     * @param mouseX Mouse click x
     * @param mouseY Mouse click y
     * @return Return the game object at that place or null if none was foud
     */
    private GameObject findInventoryObjectAt(int mouseX, int mouseY) {
        GameObject[] items = gameState.getInventory().getSlots();
        if (items == null || items.length == 0) return null;

        int panelW = getWidth();
        int panelH = getHeight();

        int barWidth = (int)(panelW * 0.6);
        int invY = panelH - INVENTORY_HEIGHT;
        int invX = (panelW - barWidth) / 2;

        int padding = 25;
        int slot = (int)(INVENTORY_HEIGHT * 0.55);

        int x = invX + padding;
        int y = invY + 10;

        int slotTop = y;
        int slotBottom = y + slot;

        //If click is not even vertically inside slots, don't even check items in the inventory
        if (mouseY < slotTop || mouseY > slotBottom) {
            return null;
        }

        for (GameObject item : items) {
            if (item != null) {
                int slotLeft = x;
                int slotRight = x + slot;

                if (mouseX >= slotLeft && mouseX <= slotRight) {
                    return item;
                }
            }
            x += slot + padding;
        }

        return null;
    }

    /**
     * Small helper class that will return true or false whether an item is in the inventory
     * 
     * @param obj Object to check for inventory
     * @return Return true or false if item is in the inventory
     */
    private boolean isInInventory(GameObject obj) {
        if (obj == null) return false;
        GameObject[] slots = gameState.getInventory().getSlots();
        if (slots == null) return false;
        for (GameObject g : slots) {
            if (g == obj) return true;
        }
        return false;
    }

    /**
     * Another small helper method that will determine if the inventory has any items at all
     * 
     * @return true or false if the inventory has any items
     */
    private boolean inventoryHasAnyItem() {
        GameObject[] slots = gameState.getInventory().getSlots();
        if (slots == null) return false;
        for (GameObject g : slots) {
            if (g != null) return true;
        }
        return false;
    }

    /**
     * This method will be used in order to return an object that was found at a specific point
     * It will make two passes, one to find objects in the liftable layer and one to find objects in the layer behind of non-liftable
     * 
     * @param x x coordinate to search for
     * @param y y coordinate to search for
     * @return return the game object at those x and y coordinates
     */
    private GameObject findObjectAt(int x, int y) {
        Location current = gameState.getCurrentLocation();
        if (current == null) return null;

        int panelW = getWidth();
        int panelH = getHeight();
        List<GameObject> objects = current.getObjects();
        if (objects == null || objects.isEmpty()) return null;

        //First pass, checking for liftable objects at that location
        GameObject hit = findObjectInLayer(objects, x, y, panelW, panelH, true, current);
        if (hit != null) {
            return hit;
        }

        //Second pass, checking for non-liftable objects at that location
        return findObjectInLayer(objects, x, y, panelW, panelH, false, current);
    }

    /**
     * This method will find either liftable or non-liftable objects within the current location
     * 
     * @param objects Objects in current location
     * @param x x coordinate of click
     * @param y y coordinate of click
     * @param panelW Width of the current screen
     * @param panelH Height of the current screen
     * @param liftables True if we are searching for liftable objects and false if searching for non-liftable
     * @param current Current Location
     * @return Return game object found at this location
     */
    private GameObject findObjectInLayer(List<GameObject> objects,
                                        int x, int y,
                                        int panelW, int panelH,
                                        boolean liftables,
                                        Location current) {

        for (int i = objects.size() - 1; i >= 0; i--) {
            GameObject obj = objects.get(i);
            if (obj == null) continue;

            // Only consider objects in this layer
            if (obj.isLiftable() != liftables) continue;

            boolean visible = obj.isVisible();
            boolean door = obj.isDoor();

            // Invisible & not a door -> ignore
            if (!visible && !door) continue;

            double xRatio = obj.getX();
            double yRatio = obj.getY();
            double wRatio = obj.getWidth();
            double hRatio = obj.getHeight();

            int baseW = (int) (wRatio * panelW);
            int baseH = (int) (hRatio * panelH);

            // Same scaling logic as drawing
            double scale = getDropZoneScale(current, obj);
            int ow = (int) (baseW * scale);
            int oh = (int) (baseH * scale);

            int centerX = (int) (xRatio * panelW);
            int bottomY = (int) (yRatio * panelH);

            int ox = centerX - ow / 2;
            int oy = bottomY - oh;

            boolean hit = (x >= ox && x <= ox + ow &&
                        y >= oy && y <= oy + oh);
            if (hit) {
                return obj;
            }
        }

        return null;
    }

    /**
     * This method will find the NPC at a specified x and y coordinate.
     * 
     * @param x X coordinate we are looking for
     * @param y Y coordinate we are looking for
     * @return Returns the Character found at that location, or null if none.
     */
    private Character findCharacterAt(int x, int y) {
        Location current = gameState.getCurrentLocation();
        if (current == null) return null;

        List<Character> characters = current.getCharacters();
        if (characters == null || characters.isEmpty()) return null;

        int panelW = getWidth();
        int panelH = getHeight();

        Character best = null;

        for (Character npc : characters) {
            if (npc == null) continue;

            double xRatio = npc.getX();
            double yRatio = npc.getY();
            double wRatio = npc.getWidth();
            double hRatio = npc.getHeight();

            int centerX = (int)(xRatio * panelW);
            int bottomY = (int)(yRatio * panelH);

            int w = (int)(wRatio * panelW);
            int h = (int)(hRatio * panelH);

            int ox = centerX - w / 2;
            int oy = bottomY - h;

            boolean hit = (x >= ox && x <= ox + w &&
                           y >= oy && y <= oy + h);
            if (!hit) continue;

            best = npc;
        }

        return best;
    }

    /**
     * This method will be used to set an object as being hovered over and will repaint the name of the object to the screen
     * 
     * @param obj Object that is being hovered over
     */
    public void setHoveredObject(GameObject obj) {
        hoveredObject = obj;
        hoverMessage = (obj != null ? obj.getName() : null);
        repaint();
    }

    /**
     * This method will set an object as selected and will repaint after to show highlighting
     * 
     * @param obj Object to set as highlighted
     */
    public void setSelectedObject(GameObject obj) {
        selectedObject = obj;
        repaint();
    }

    /**
     * This method should be called by the Game class once the ending condition of the game is completed.
     */
    public void showEndingScreen() {
        resetCommandState();
        currentScreen = UIScreen.ENDING;
        repaint();
    }

    /**
     * This method will return the scale factor based on the imageSize variable in the object, and if the object
     * is not a dropzone, it will return 1.0 and no scaling will be done.
     * 
     * @param current Current location we are in
     * @param obj Object we are checking for scale
     * @return Double containing the scale factor to be used when drawing the object
     */
    private double getDropZoneScale(Location current, GameObject obj) {
        if (current == null || obj == null) {
            return 1.0;
        }

        //If there is no drop zone for this object, don't scale it
        if (current.getDropZoneForObject(obj) == null) {
            return 1.0;
        }

        //Scale based on the image size classification
        if (obj.isSmallImage()) {
            return 0.6;
        } else if (obj.isLargeImage()) {
            return 1.0;
        } else {
            return 0.75;
        }
    }
}