package org.example.fourinlineserver.model;

import org.example.fourinlineserver.core.GameSnapshot;

public class Game {

    public static final int ROWS = 6, COLS = 7;
    public static final char EMPTY = '.';
    public final String roomCode;
    public final char[][] board = new char[ROWS][COLS];
    public GameStatus gameStatus = GameStatus.WAITING;
    public Player player1, player2;
    public char nextPlayerToken = 'R';
    public Character winnerToken = null;

    public Game(String roomCode, String ownerPlayerId) {
        this.roomCode = roomCode;
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                board[r][c] = EMPTY;
            }
        }

        this.player1 = new Player(ownerPlayerId, 'R');
    }

    public void addPlayer2(String secondPlayerId) {
        if (player2 != null) throw new IllegalStateException("room is full");
        if (secondPlayerId == null || secondPlayerId.isEmpty())
            throw new IllegalArgumentException("player ID required");
        if (player1.id.equals(secondPlayerId)) throw new IllegalStateException("Same player");
        player2 = new Player(secondPlayerId, 'Y');
        gameStatus = GameStatus.IN_PROGRESS;
        nextPlayerToken = 'R';
    }

    public boolean hasPlayer(String playerId) {
        return (player1 != null && player1.id.equals(playerId) ||
                (player2 != null && player2.id.equals(playerId)));
    }

    public char tokenOfPlayer(String playerId) {
        if (player1 != null && player1.id.equals(playerId)) return player1.token;
        if (player2 != null && player2.id.equals(playerId)) return player2.token;
        return '-';
    }

    public boolean isColumnFull(int columnIndex) {
        if (columnIndex < 0 || columnIndex >= COLS) return true;
        return board[0][columnIndex] != EMPTY;
    }

    public int dropDisc(char playerToken, int columnIndex) {
        if (columnIndex < 0 || columnIndex >= COLS) return -1;
        for (int r = ROWS - 1; r >= 0; r--) {
            if (board[r][columnIndex] == EMPTY) {
                board[r][columnIndex] = playerToken;
                return r;
            }
        }
        return -1;
    }

    private int countDirection(int rowIndex, int columnIndex, int deltaRow, int deltaColumn, char token) {
        int k = 0, r = rowIndex, c = columnIndex;
        while (r >= 0 && r < ROWS && c >= 0 && c < COLS && board[r][c] == token) {
            k++;
            r += deltaRow;
            c += deltaColumn;
        }
        return k;
    }

    public boolean hasConnectFour(int rowIndex, int columnIndex) {
        char t = board[rowIndex][columnIndex];
        if (t == EMPTY) return false;
        if (countDirection(rowIndex, columnIndex, 0, 1, t) +
                countDirection(rowIndex, columnIndex, 0, -1, t) - 1 >= 4)
            return true;
        if (countDirection(rowIndex, columnIndex, 1, 0, t) +
                countDirection(rowIndex, columnIndex, -1, 0, t) - 1 >= 4)
            return true;
        if (countDirection(rowIndex, columnIndex, 1, 1, t) +
                countDirection(rowIndex, columnIndex, -1, -1, t) - 1 >= 4)
            return true;
        if (countDirection(rowIndex, columnIndex, 1, -1, t) +
                countDirection(rowIndex, columnIndex, -1, 1, t) - 1 >= 4)
            return true;
        return false;
    }

    public boolean isDraw() {
        for (int c = 0; c < COLS; c++) {
            if (!isColumnFull(c)) return false;
        }
        return true;
    }

    private int countDiscs() {
        int count = 0;
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                char ch = board[r][c];
                if (ch == 'R' || ch == 'Y') count++;
            }
        }
        return count;
    }

    public GameSnapshot snapshotFor(String playerId) {
        var s = new GameSnapshot();
        s.code = roomCode;
        s.status = gameStatus.name();
        s.board = GameSnapshot.copyBoard(board);
        s.currentTurn = (gameStatus == GameStatus.IN_PROGRESS ? nextPlayerToken : '-');
        s.yourSymbol = hasPlayer(playerId) ? tokenOfPlayer(playerId) : '-';
        s.yourTurn = (s.currentTurn != '-' && s.yourSymbol == s.currentTurn);
        s.winner = (gameStatus == GameStatus.FINISHED) ? winnerToken : null;
        s.draw = (gameStatus == GameStatus.FINISHED && winnerToken == null);
        s.movesCount = countDiscs();
        s.error = null;
        return s;
    }
}