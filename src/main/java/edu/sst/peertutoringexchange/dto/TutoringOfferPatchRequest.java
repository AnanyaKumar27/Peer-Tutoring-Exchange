package edu.sst.peertutoringexchange.dto;
import jakarta.validation.constraints.*;
import java.util.Set;
public record TutoringOfferPatchRequest(@Size(max=160) String title, @Size(max=2000) String description, Set<@NotBlank @Size(max=60) String> tags, @Positive Long ownerId) {}
