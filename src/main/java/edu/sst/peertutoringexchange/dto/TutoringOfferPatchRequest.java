package edu.sst.peertutoringexchange.dto;
import jakarta.validation.constraints.*;
import java.util.Set;
public record TutoringOfferPatchRequest(@Pattern(regexp=".*\\S.*") @Size(max=160) String title, @Pattern(regexp=".*\\S.*") @Size(max=2000) String description, Set<@NotBlank @Size(max=60) String> tags, @Positive Long ownerId) {}
