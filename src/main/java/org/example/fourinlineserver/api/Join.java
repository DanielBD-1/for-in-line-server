package org.example.fourinlineserver.api;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.UUID;
import org.example.fourinlineserver.core.GameManager;

@WebServlet("/api/join")
public class Join extends HttpServlet {
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain; charset=UTF-8");
        String roomCode = req.getParameter("room");
        String playerId = req.getParameter("player");
        System.out.println(">>> JOIN REQUEST RECEIVED: room=" + roomCode + ", player=" + playerId);
        if (roomCode == null || roomCode.isBlank()) { resp.getWriter().println("ERROR missing-room"); return; }
        if (playerId == null || playerId.isBlank()) playerId = UUID.randomUUID().toString();

        boolean ok = GameManager.get().joinGame(roomCode, playerId);
        resp.getWriter().println(ok ? ("OK room="+roomCode+" player="+playerId) : "ERROR join-failed");
    }
}