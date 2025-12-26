package dev.jiakevin.authservice.dto;

/**
 * response DTO
 *
 * @author jiakevin
 * @since 2025-12-23 22:46
 */
public class LoginResponseDTO {
    private final String token;

    public LoginResponseDTO(String token) {
        this.token = token;
    }

    public String getToken() {
        return token;
    }
}
