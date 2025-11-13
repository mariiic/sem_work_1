package org.example.repositories.session;

import org.example.models.Session;

import java.time.LocalDateTime;

public interface SessionRepository {
    void addSession(String sessionId, Long userId, LocalDateTime expireAt);
    Session getSessionById(String sessionId);
}
