Thanks for playing our game! This readme file will explain how you can compile and run the files so that you can enjoy playing through Heart of the Mansion!

Instructions for compiling the game:

1. You will first need to enter the root folder of the game.
2. From the root folder, you can execute one of the following two commands depending on what operating system you are using:
    - For MacOS and Linux users, executing the following command from the root of the game will compile it fully: javac -cp lib/gson-2.10.1.jar src/main/*.java -d out
    - For WindowsOS users, executing the following command from the root of the game will compile it fully: javac -cp lib\gson-2.10.1.jar src\main\*.java -d out

3. Once the game has fully compiled, you can execute one of the following commands depending on what operating system you have to run the game!
    - For MacOS and Linux users, executing the following command from the root of the game will run it: java -cp "out:lib/gson-2.10.1.jar" main.Launcher
    - For WindowsOS users, executing the following command from the root of the game will run it: java -cp "out;lib\gson-2.10.1.jar" main.Launcher

Once the files have been compiled and run, the game interface should pop up and the user is given information about how to continue from there.

When in the game, you can use one of the following two shortcuts to exit the game depening on your operating system
    - MacOS and Linux: Command + Q
    - Windows Users: Alt + f4

We hope that you have a great time playing our game! And don't get stuck in the Heart of the Mansion!

- From the dev team

## Authors

- Muhammad Naheen Mahboob (mmahbo)
- Nikita Bajpai (nbajpai2)
- Sachin Singh (ssing863)
- Mher Khatlyan (MKhalaty)
- Radman Heidari

## Contributions

**Muhammad Naheen Mahboob (mmahbo)**

- Designed and implemented `GameObject`, the core model for in-game objects, including
  position/size, image handling (primary/secondary images, size categories), visibility
  state, and puzzle-flag logic.
- Co-authored `Location`, including object/character/connection management and the
  door system; independently designed and implemented the `DropZone` inner class for
  visually positioning objects within a location.
- Co-authored `GameEngine`, contributing to core gameplay actions including navigation
  (`go`), item interactions (`pickUp`, `drop`, `examine`), and puzzle-solving (`use`).
- Co-authored `Character`, supporting NPC dialogue and item-exchange mechanics.
- Co-authored `Commands`, the object representing parsed player input.
