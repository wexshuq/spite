package io.wexshuq.spite;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@AllArgsConstructor @Getter
public class User {

    private final String name;
    private final UUID uuid;
    private UserStatus status;

    public enum UserStatus {
        FREE, PRO, ULTRA
    }

}
