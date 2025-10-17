package org.example.fourinlineserver.api;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.example.fourinlineserver.core.*;

@WebServlet("/api/move")
public class Move extends HttpServlet {
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain; charset=UTF-8");
        String roomCode = req.getParameter("room");
        String playerId = req.getParameter("player");
        String columnStr = req.getParameter("column");

        if (roomCode == null || roomCode.isBlank()) { resp.getWriter().println("ERROR missing-room"); return; }
        if (playerId == null || playerId.isBlank()) { resp.getWriter().println("ERROR missing-player"); return; }

        int columnIndex;
        try { columnIndex = Integer.parseInt(columnStr); } catch (Exception e) { resp.getWriter().println("ERROR invalid-column"); return; }

        MoveResult mr = GameManager.get().makeMove(roomCode, playerId, columnIndex);
        switch (mr.status()) {
            case OK   -> resp.getWriter().printf("OK row=%d col=%d next=%s status=%s%n", mr.rowIndex(), mr.columnIndex(), mr.nextPlayerToken(), mr.gameStatus());
            case WIN  -> resp.getWriter().printf("WIN row=%d col=%d winner=%s status=%s%n", mr.rowIndex(), mr.columnIndex(), mr.winnerToken(), mr.gameStatus());
            case DRAW -> resp.getWriter().printf("DRAW row=%d col=%d status=%s%n", mr.rowIndex(), mr.columnIndex(), mr.gameStatus());
            default   -> resp.getWriter().printf("ERROR %s status=%s%n", mr.status(), mr.gameStatus());
        }
    }
}
