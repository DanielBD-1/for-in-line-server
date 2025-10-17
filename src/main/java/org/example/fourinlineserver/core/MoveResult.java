package org.example.fourinlineserver.core;

import org.example.fourinlineserver.model.GameStatus;

public record MoveResult(
        MoveStatus status,
        int rowIndex,
        int columnIndex,
        Character nextPlayerToken,
        GameStatus gameStatus,
        Character winnerToken
) {
    public static MoveResult ok(int rowIndex,int columnIndex,char next,GameStatus gs){
        return new MoveResult(MoveStatus.OK,rowIndex,columnIndex,next,gs,null);
    }
    public static MoveResult win(int rowIndex,int columnIndex,char winner,GameStatus gs){
        return new MoveResult(MoveStatus.WIN,rowIndex,columnIndex,null,gs,winner);
    }
    public static MoveResult draw(int rowIndex,int columnIndex,GameStatus gs){
        return new MoveResult(MoveStatus.DRAW,rowIndex,columnIndex,null,gs,null);
    }
    public static MoveResult error(MoveStatus s,GameStatus gs){
        return new MoveResult(s,-1,-1,null,gs,null);
    }
}
