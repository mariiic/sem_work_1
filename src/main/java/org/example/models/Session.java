package org.example.models;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class Session {
    private String sessionId;
    private Long userId;
    private LocalDateTime expireAt;
}
