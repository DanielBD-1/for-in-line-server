package org.example.fourinlineserver.api;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.UUID;
import org.example.fourinlineserver.core.GameManager;

@WebServlet("/api/create")
public class Create extends HttpServlet {
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain; charset=UTF-8");
        String roomCode = req.getParameter("room");
        String ownerPlayerId = req.getParameter("player");
        if (ownerPlayerId == null || ownerPlayerId.isBlank()) ownerPlayerId = UUID.randomUUID().toString();

        boolean ok = GameManager.get().createGame(roomCode, ownerPlayerId);
        resp.getWriter().println(ok ? ("OK room="+roomCode+" owner="+ownerPlayerId) : "ERROR room-already-exists");
    }
}
