package org.example.fourinlineserver.api;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.example.fourinlineserver.core.*;

@WebServlet("/api/state")
public class State extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain; charset=UTF-8");
        String roomCode = req.getParameter("room");
        String playerId = req.getParameter("player");
        if (roomCode == null || roomCode.isBlank()) { resp.getWriter().println("ERROR missing-room"); return; }
        if (playerId == null || playerId.isBlank()) { resp.getWriter().println("ERROR missing-player"); return; }

        GameSnapshot snap = GameManager.get().getSnapshot(roomCode, playerId);
        resp.getWriter().println(snap.toPlainText());
    }
}
