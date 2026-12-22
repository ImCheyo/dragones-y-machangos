package io.github.imcheyo.dym.identity.adapter.in.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record RegisterRequest(
    @NotBlank @Email @Size(max = 254) String email,
    @NotBlank @Size(max = 50) String displayName,
    @NotBlank @Size(min = 8, max = 128) String password) {
}
