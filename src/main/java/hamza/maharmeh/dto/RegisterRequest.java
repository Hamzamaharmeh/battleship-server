package hamza.maharmeh.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequest(@Email @NotNull String email,
                              @NotNull @Size(min = 3) String username,
                              @NotNull @Size(min = 8) String password) {
}
