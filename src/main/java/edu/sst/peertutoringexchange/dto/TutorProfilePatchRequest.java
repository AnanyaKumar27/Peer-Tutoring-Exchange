package edu.sst.peertutoringexchange.dto;
import jakarta.validation.constraints.*;
import java.util.Set;
public record TutorProfilePatchRequest(@Pattern(regexp=".*\\S.*") @Size(max=120) String name, @Email @Size(max=254) String email, @Pattern(regexp=".*\\S.*") @Size(max=2000) String bio, Set<@NotBlank @Size(max=60) String> tags) {}
