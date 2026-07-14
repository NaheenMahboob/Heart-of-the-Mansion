package main;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
/**
 * This class is going to represent the GameDataHandler that will take in the JSON file and will create all characters, objects, and locations
 * It will also populate the GameData and GameState datatypes as well that can be used by the Game engine and the UI class.
 * 
 * @author Sachin Singh (ssing863) (251380484)
 * @author Mher Khatlyan (MKhalaty) (251350840)
 * @version 1.1
 */
public final class GameDataHandler {

    //A simple utility class so it won't need any constructor
    private GameDataHandler() {
    }

    /**
     * Loads game data from the given JSON file path and returns both
     * GameData and GameState in a simple storage data type
     *
     * @param jsonPath path to the JSON file
     * @return LoadedGame wrapper containing GameData and GameState
     * @throws IOException if the JSON file cannot be read
     */
    public static LoadedGame loadFromJson(Path jsonPath) throws IOException {
        try (Reader reader = Files.newBufferedReader(jsonPath)) {
            Gson gson = new Gson();
            JsonGameRoot root = gson.fromJson(reader, JsonGameRoot.class);

            if (root == null) {
                throw new IllegalStateException("JSON file is empty or invalid: " + jsonPath);
            }

            //Here we are going to build our items and place them in a map, we are not adding any nested items yet
            Map<String, GameObject> itemsByName = new HashMap<>();

            List<JsonObjectDef> objectDefs =
                    (root.objects != null) ? root.objects : Collections.emptyList();

            for (JsonObjectDef objDef : objectDefs) {
                if (objDef.name == null) {
                    continue;
                }

                String description =
                        (objDef.description != null) ? objDef.description : "";

                boolean isLiftable =
                        (objDef.isLiftable != null) && objDef.isLiftable;

                //Create the core GameObject using all JSON-driven fields
                boolean door = (objDef.door != null) && objDef.door;
                boolean visible = (objDef.visible == null) ? true : objDef.visible;
                String puzzleFlag = objDef.puzzleFlag;
                String imagePath = (objDef.imagePath != null) ? objDef.imagePath : "";
                String secondaryImagePath = objDef.secondaryImagePath;
                String imageSize = objDef.imageSize;
                String connectionLabel = objDef.connectionLabel;
                double x = (objDef.x != null) ? objDef.x : 0;
                double y = (objDef.y != null) ? objDef.y : 0;
                double width = (objDef.width != null) ? objDef.width : 0;
                double height = (objDef.height != null) ? objDef.height : 0;

                //Creating the instance of the object
                GameObject obj = new GameObject(
                        objDef.name,
                        description,
                        isLiftable,
                        door,
                        connectionLabel,
                        visible,
                        puzzleFlag,
                        imagePath,
                        secondaryImagePath,
                        imageSize,
                        x,
                        y,
                        width,
                        height
                );

                //Loading attributes
                if (objDef.attributes != null) {
                    for (String attr : objDef.attributes) {
                        if (attr != null) {
                            obj.addAttribute(attr);
                        }
                    }
                }

                //Adding each item to the map
                itemsByName.put(objDef.name, obj);
            }

            //Now that we have all GameObjects, we can start adding them into each other to represent what contains what
            for (JsonObjectDef objDef : objectDefs) {
                if (objDef.containedObjects == null || objDef.containedObjects.isEmpty()) {
                    continue;
                }

                GameObject container = itemsByName.get(objDef.name);
                if (container == null) {
                    continue; //Should never happen, just to add in a safeguard
                }

                for (String childName : objDef.containedObjects) {
                    if (childName == null) {
                        continue;
                    }
                    GameObject child = itemsByName.get(childName);
                    if (child != null) {
                        container.addContainedObject(child);
                    }
                }
            }

            //Here we are starting to build locations, once we have a reference to all of them we can build connections
            Map<String, Location> locationsByName = new HashMap<>();
            if (root.locations != null) {
                for (JsonLocationDef locDef : root.locations) {
                    if (locDef.name == null) {
                        continue;
                    }

                    String description =
                            locDef.description != null ? locDef.description : "";
                    String imagePath =
                            locDef.imagePath != null ? locDef.imagePath : "";
                    String secondImagePath = 
                            locDef.secondImagePath != null ? locDef.secondImagePath : null;
                    boolean isStarting =
                            locDef.isStartingLocation != null && locDef.isStartingLocation;
                    boolean isEnding =
                            locDef.isEndingLocation != null && locDef.isEndingLocation;

                    Location loc = new Location(
                            locDef.name,
                            description,
                            imagePath,
                            secondImagePath,
                            isStarting,
                            isEnding
                    );


                    locationsByName.put(locDef.name, loc);
                }
            }

            //On our second pass, we are going to attach, objects in the location, dropzones, connections, and door objects
            if (root.locations != null) {
                for (JsonLocationDef locDef : root.locations) {
                    Location loc = locationsByName.get(locDef.name);
                    if (loc == null) {
                        continue;
                    }

                    //Objects in this location (by name)
                    if (locDef.objects != null) {
                        for (String objName : locDef.objects) {
                            GameObject obj = itemsByName.get(objName);
                            if (obj != null) {
                                loc.addObject(obj);
                            }
                        }
                    }

                    //Drop zones for this location
                    if (locDef.dropZones != null) {
                        for (JsonDropZoneDef dzDef : locDef.dropZones) {
                            if (dzDef == null || dzDef.id == null) {
                                continue;
                            }
                            double dzX = (dzDef.x != null) ? dzDef.x : 0;
                            double dzY = (dzDef.y != null) ? dzDef.y : 0;
                            loc.addDropZone(dzDef.id, dzX, dzY);
                        }
                    }

                    //Connections from this location
                    if (locDef.connections != null) {
                        for (Map.Entry<String, String> entry : locDef.connections.entrySet()) {
                            String label = entry.getKey();
                            String targetName = entry.getValue();
                            if (label == null || targetName == null) {
                                continue;
                            }

                            //Look up the actual Location instance by name
                            Location targetLoc = locationsByName.get(targetName);
                            if (targetLoc == null) {
                                continue;
                            }

                            //Store the actual Location object in the connections map
                            loc.addConnection(label, targetLoc);
                        }
                    }

                    //Door objects for this location
                    if (locDef.doorObjects != null) {
                        for (String doorName : locDef.doorObjects) {
                            if (doorName == null) {
                                continue;
                            }
                            GameObject doorObj = itemsByName.get(doorName);
                            if (doorObj != null && doorObj.isDoor()) {
                                String connectionLabel = doorObj.getConnectionLabel();
                                loc.addDoorObject(doorObj, connectionLabel);
                            }
                        }
                    }
                }
            }

            //Here we are going to build our NPCs
            Map<String, Character> npcsByName = new HashMap<>();
            if (root.npc != null) {
                for (JsonNpcDef npcDef : root.npc) {
                    if (npcDef.name == null) {
                        continue;
                    }

                    String name = npcDef.name;
                    String description = npcDef.description;
                    String imagePath = npcDef.imagePath;
                    double x = npcDef.x;
                    double y = npcDef.y;
                    double height = npcDef.height;
                    double width = npcDef.width;
                    List<String> dialogueLines =
                            npcDef.dialogueLines != null ? npcDef.dialogueLines : Collections.emptyList();
                    List<String> wantedObjects =
                            npcDef.wantedObjects != null ? npcDef.wantedObjects : Collections.emptyList();
                    List<String> wantedAttributes = 
                            npcDef.wantedAttributes != null ? npcDef.wantedAttributes : Collections.emptyList();
                    
                    List<GameObject> itemsToGive = new ArrayList<>();
                    if (npcDef.itemsToGive != null) {
                        for (String objName : npcDef.itemsToGive) {
                            if (objName == null) continue;
                            GameObject obj = itemsByName.get(objName);
                            if (obj != null) {
                                itemsToGive.add(obj);
                            }
                        }
                    }
                    boolean endsGameOnGive = npcDef.endsGameOnGive;

                    Character npc = new Character(
                            name,
                            description,
                            dialogueLines,
                            wantedObjects,
                            wantedAttributes,
                            itemsToGive,
                            endsGameOnGive,
                            imagePath,
                            x,
                            y,
                            width,
                            height
                    );

                    npcsByName.put(name, npc);
                }
            }

            //Determine starting location
            Location startingLocation = null;

            //Try to obtain through name contained in JSON file if it is available
            if (root.startingLocation != null) {
                startingLocation = locationsByName.get(root.startingLocation);
            }

            //Fallback for if there is no starting location in the JSON or it doesn't match, however, this should never happen as well
            if (startingLocation == null) {
                for (Location loc : locationsByName.values()) {
                    if (loc.isStartingLocation()) {
                        startingLocation = loc;
                        break;
                    }
                }
            }

            if (startingLocation == null) {
                throw new IllegalStateException(
                        "No starting location defined in JSON or locations are empty.");
            }

            //Attach characters to locations
            for (JsonLocationDef locDef : root.locations) {
                if (locDef.characters == null || locDef.characters.isEmpty()) {
                    continue;
                }

                Location loc = locationsByName.get(locDef.name);
                if (loc == null) continue;

                for (String npcName : locDef.characters) {
                    if (npcName == null) continue;

                    Character npc = npcsByName.get(npcName);
                    if (npc != null) {
                        loc.addCharacter(npc);
                    }
                }
            }

            //Here we are going to build GameData
            GameData gameData = new GameData(
                    Collections.unmodifiableMap(locationsByName),
                    Collections.unmodifiableMap(itemsByName),
                    Collections.unmodifiableMap(npcsByName)
            );

            //Here we are going to build GameState
            int maxInvSize =
                    (root.inventoryMaxSize != null && root.inventoryMaxSize > 0)
                            ? root.inventoryMaxSize
                            : 8; //Default

            GameState gameState = new GameState(startingLocation, maxInvSize);

            //Creating the starting inventory
            if (root.startingInventory != null) {
                for (String objName : root.startingInventory) {
                    GameObject obj = itemsByName.get(objName);
                    if (obj != null) {
                        gameState.getInventory().addItem(obj);
                    }
                }
            }

            //Marking down initial puzzle flags
            if (root.initialFlags != null) {
                for (String flag : root.initialFlags) {
                    if (flag != null && !flag.isBlank()) {
                        gameState.setFlag(flag);
                    }
                }
            }

            return new LoadedGame(gameData, gameState);
        }
    }

    /** 
     * This simple class will be used as storage to be passed as the return type for this class. It will hold and have getters
     * for both the GameState and GameData objects
    */
    public static final class LoadedGame {
        private final GameData gameData;
        private final GameState gameState;

        public LoadedGame(GameData gameData, GameState gameState) {
            this.gameData = gameData;
            this.gameState = gameState;
        }

        public GameData getGameData() {
            return gameData;
        }

        public GameState getGameState() {
            return gameState;
        }
    }

    /**
     * Here we have all of our DTO classes that mirror the JSON file. It is used as a template to show what is included in these objects
     */
    private static final class JsonGameRoot {
        @SerializedName("inventoryMaxSize")
        Integer inventoryMaxSize;

        @SerializedName("startingLocation")
        String startingLocation;

        @SerializedName("locations")
        List<JsonLocationDef> locations;

        @SerializedName("objects")
        List<JsonObjectDef> objects;

        @SerializedName("characters")
        List<JsonNpcDef> npc;

        @SerializedName("startingInventory")
        List<String> startingInventory;

        @SerializedName("initialFlags")
        List<String> initialFlags;
    }

    private static final class JsonLocationDef {
        @SerializedName("name")
        String name;

        @SerializedName("description")
        String description;

        @SerializedName("imagePath")
        String imagePath;

        @SerializedName("secondImagePath")
        String secondImagePath;

        @SerializedName("isStartingLocation")
        Boolean isStartingLocation;

        @SerializedName("isEndingLocation")
        Boolean isEndingLocation;

        @SerializedName("objects")
        List<String> objects;

        @SerializedName("connections")
        Map<String, String> connections;

        @SerializedName("dropZones")
        List<JsonDropZoneDef> dropZones;

        @SerializedName("doorObjects")
        List<String> doorObjects;

        @SerializedName("characters")
        List<String> characters;
    }

    private static final class JsonDropZoneDef {
        @SerializedName("id")
        String id;

        @SerializedName("x")
        Double x;

        @SerializedName("y")
        Double y;

        @SerializedName("width")
        Double width;

        @SerializedName("height")
        Double height;

        @SerializedName("occupied")
        Boolean occupied;

        @SerializedName("acceptedItems")
        List<String> acceptedItems;
    }

    private static final class JsonObjectDef {
        @SerializedName("name")
        String name;

        @SerializedName("description")
        String description;

        @SerializedName("isLiftable")
        Boolean isLiftable;

        @SerializedName("door")
        Boolean door;

        @SerializedName("visible")
        Boolean visible;

        @SerializedName("puzzleFlag")
        String puzzleFlag;

        @SerializedName("connectionLabel")
        String connectionLabel;

        @SerializedName("imagePath")
        String imagePath;

        @SerializedName("secondaryImagePath")
        String secondaryImagePath;

        @SerializedName("imageSize")
        String imageSize;

        @SerializedName("x")
        Double x;

        @SerializedName("y")
        Double y;

        @SerializedName("width")
        Double width;

        @SerializedName("height")
        Double height;

        @SerializedName("attributes")
        List<String> attributes;

        @SerializedName("containedObjects")
        List<String> containedObjects;
    }

    private static final class JsonNpcDef {
        @SerializedName("name")
        String name;

        @SerializedName("description")
        String description;

        @SerializedName("dialogueLines")
        List<String> dialogueLines;

        @SerializedName("wantedObjects")
        List<String> wantedObjects;

        @SerializedName("wantedAttributes")
        List<String> wantedAttributes;

        @SerializedName("itemsToGive")
        List<String> itemsToGive;

        @SerializedName("endsGameOnGive")
        boolean endsGameOnGive;

        @SerializedName("imagePath")
        String imagePath;

        @SerializedName("x")
        double x;

        @SerializedName("y")
        double y;

        @SerializedName("height")
        double height;

        @SerializedName("width")
        double width;
    }
}