package org.example.fourinlineserver.core;

import org.example.fourinlineserver.model.Game;
import org.example.fourinlineserver.model.GameStatus;

import java.util.concurrent.ConcurrentHashMap;

public final class GameManager {
    private static final GameManager INSTANCE = new GameManager();

    public static GameManager get() {
        return INSTANCE;
    }

    private GameManager() {
    }

    private final ConcurrentHashMap<String, Game> gamesByRoom = new ConcurrentHashMap<>();

    public boolean createGame(String roomCode, String ownerPlayerId) {
        if (roomCode == null || roomCode.isEmpty() || ownerPlayerId == null || ownerPlayerId.isEmpty()) return false;
        return gamesByRoom.putIfAbsent(roomCode, new Game(roomCode, ownerPlayerId)) == null;
    }

    public Game getGame(String roomCode) {
        return gamesByRoom.get(roomCode);
    }

    public boolean joinGame(String roomCode, String playerId) {
        if (roomCode == null || roomCode.isEmpty() || playerId == null || playerId.isEmpty())
            return false;
        Game game = gamesByRoom.get(roomCode);
        if (game == null)
            return false;
        synchronized (game) {
            try {
                game.addPlayer2(playerId);
                return true;
            } catch (Exception e) {
                System.err.println("!!! CAUGHT EXCEPTION WHILE JOINING GAME:");
                e.printStackTrace();
                return false;
            }
        }
    }


    public MoveResult makeMove(String roomCode, String playerId, int columnIndex) {
        if (roomCode == null || roomCode.isEmpty())
            return MoveResult.error(MoveStatus.GAME_NOT_FOUND, GameStatus.WAITING);
        if (playerId == null || playerId.isEmpty())
            return MoveResult.error(MoveStatus.NOT_IN_GAME, GameStatus.WAITING);
        Game game = gamesByRoom.get(roomCode);
        if (game == null)
            return MoveResult.error(MoveStatus.GAME_NOT_FOUND, GameStatus.WAITING);

        synchronized (game) {
            if (game.gameStatus != GameStatus.IN_PROGRESS)
                return MoveResult.error(MoveStatus.GAME_NOT_IN_PROGRESS, game.gameStatus);
            if (!game.hasPlayer(playerId))
                return MoveResult.error(MoveStatus.NOT_IN_GAME, game.gameStatus);
            if (columnIndex < 0 || columnIndex >= Game.COLS)
                return MoveResult.error(MoveStatus.INVALID_COLUMN, game.gameStatus);

            char playerToken = game.tokenOfPlayer(playerId);
            if (playerToken != game.nextPlayerToken)
                return MoveResult.error(MoveStatus.NOT_YOUR_TURN, game.gameStatus);

            int rowIndex = game.dropDisc(playerToken, columnIndex);
            if (rowIndex < 0)
                return MoveResult.error(MoveStatus.COLUMN_FULL, game.gameStatus);

            if (game.hasConnectFour(rowIndex, columnIndex)) {
                game.gameStatus = GameStatus.FINISHED;
                game.winnerToken = playerToken;
                return MoveResult.win(rowIndex, columnIndex, playerToken, game.gameStatus);
            }
            if (game.isDraw()) {
                game.gameStatus = GameStatus.FINISHED;
                game.winnerToken = null;
                return MoveResult.draw(rowIndex, columnIndex, game.gameStatus);
            }

            game.nextPlayerToken = (playerToken == 'R') ? 'Y' : 'R';
            return MoveResult.ok(rowIndex, columnIndex, game.nextPlayerToken, game.gameStatus);
        }
    }

    public GameSnapshot getSnapshot(String roomCode, String playerId) {
        Game game = gamesByRoom.get(roomCode);
        if (game == null) {
            GameSnapshot s = new GameSnapshot();
            s.error = "Game not found";
            return s;
        }
        return game.snapshotFor(playerId);
    }
}