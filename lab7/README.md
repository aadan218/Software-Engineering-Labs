# Tic Tac Toe - OCSF & EventBus (Lab 7)

Two players connect to a server and play tic-tac-toe against each other.
The server runs the game, the clients are JavaFX GUIs.

## Structure
1. **entities** - classes shared by the client and the server (`Move`, `GameUpdate`).
2. **server** - OCSF server. `SimpleServer` keeps the two players, draws X/O and who starts,
   checks every move (`TicTacToeGame`) and sends the new state to both players.
3. **client** - JavaFX + OCSF client. `SimpleClient` gets messages from the server and posts them
   on the **EventBus** (`GameUpdateEvent`), `GameController` is subscribed and redraws the board.

### Messages
| From client | Meaning |
|---|---|
| `"#join"` | enter the game |
| `Move(row, col)` | play a move |
| `"#rematch"` | play again after the game ended |
| `"#leave"` | leaving (sent when the window is closed) |

The server always answers with a `GameUpdate` whose type is one of:
`WAITING, GAME_START, MOVE, GAME_OVER, INVALID_MOVE, OPPONENT_LEFT, REMATCH_WAITING, REMATCH_REQUEST, GAME_FULL`.

## Running from IntelliJ
1. Run `clean install` on the **parent** project.
2. Run the server: `clean install exec:java` in the server module (optional port argument, default 3000).
3. Run the client: `javafx:run` in the client module. Allow multiple instances and run it twice.
4. In each client enter the server IP and port and press **Connect**.

## Running the jars
The ready jars are in the `jars` folder (Java 17 or newer is needed).
```
java -jar jars/TicTacToe-Server.jar 3000
java -jar jars/TicTacToe-Client.jar
```
The server prints the IP addresses of the computer it runs on - enter one of them in the client.
On the same computer use `localhost`.

### Two computers
- Both computers must be on the same network (same Wi-Fi / hotspot).
- Use the IPv4 address of the server computer (also shown by `ipconfig` on Windows).
- If the client cannot connect, allow Java through the firewall on the server computer
  (Windows: "Allow an app through Windows Firewall" -> Java(TM) Platform SE binary, Private + Public).

### Building the jars
On Windows without Maven installed, run `build-jars.cmd` (downloads Maven the first time, builds,
and copies the jars to the `jars` folder). With Maven:
```
mvn clean install -Pall-platforms
```
- server: `server/target/server-0.0.1-SNAPSHOT-jar-with-dependencies.jar`
- client: `client/target/client-0.0.1-SNAPSHOT.jar`

`-Pall-platforms` adds the JavaFX files for Linux and Mac (Apple silicon). Without it the client jar has only the Windows files and the files of the computer that built it.
