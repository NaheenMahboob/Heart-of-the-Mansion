package main;

import java.nio.file.Path;
import java.nio.file.Paths;

import javax.swing.JFrame;

import java.io.IOException;

/**
 * Launcher class to start the game
 *
 * @author ssng863
 * @version 1.1
 */
public class Launcher {
    public static void main(String[] args) {
        try{

            // loading data from json
            Path jsonPath = Paths.get("data/config.json");
            GameDataHandler.LoadedGame loaded = GameDataHandler.loadFromJson(jsonPath);

            // creating the game world
            GameEngine game = new GameEngine(loaded.getGameState(), loaded.getGameData(), jsonPath);
            GameUI ui = new GameUI(game);
            game.setGameUI(ui);

            // opening the UI
            JFrame frame = new JFrame("Game UI");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(ui);
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
            frame.setUndecorated(true);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

        } catch (IOException e){
            e.printStackTrace();
        }
    }
}
