package edu.sst.peertutoringexchange.dto;
import jakarta.validation.constraints.*;
import java.util.Set;
public record TutorProfileReplaceRequest(@NotBlank @Size(max=120) String name, @NotBlank @Email @Size(max=254) String email, @NotBlank @Size(max=2000) String bio, @NotEmpty Set<@NotBlank @Size(max=60) String> tags) {}
