package org.example.Repository;

import lombok.Data;

@Data
public class UserResponse {

    private Long id;
    private String email;
    private String nickname;
    private String role;

    // Без пароля! Никогда не отдаём пароль даже в хэшированном виде
}