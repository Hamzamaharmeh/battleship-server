package hamza.maharmeh.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public record LoginRequest(@Email @NotNull String email, String password) {
}
