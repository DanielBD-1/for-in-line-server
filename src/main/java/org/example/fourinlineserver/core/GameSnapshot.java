package org.example.fourinlineserver.core;

public class GameSnapshot {
    public String error;
    public String code;
    public String status;
    public char[][] board;
    public char currentTurn;
    public char yourSymbol;
    public boolean yourTurn;
    public Character winner;
    public boolean draw;
    public int movesCount;


    public static char[][] copyBoard(char[][] source) {
        char[][] dest = new char[source.length][source[0].length];
        for (int r = 0; r < source.length; r++)
            System.arraycopy(source[r], 0, dest[r], 0, source[0].length);
        return dest;
    }

    public String toPlainText() {
        if (error != null) return "ERROR: " + error;
        StringBuilder sb = new StringBuilder();
        sb.append("OK\n");
        sb.append("ROOM=").append(code).append('\n');
        sb.append("STATUS=").append(status).append('\n');
        sb.append("TURN=").append(currentTurn == '\0' ? '-' : currentTurn).append('\n');
        sb.append("WINNER=").append(winner == null ? "-" : winner).append('\n');
        sb.append("BOARD=\n");

        for (char[] row : board) {
            for (char ch : row)
                sb.append(ch);
            sb.append('\n');
        }
        sb.append("ME=").append(yourSymbol == '-' ? "-" : (yourSymbol == 'R' ? 1 : 2)).append('\n');
        return sb.toString();
    }
}
