package esprit.canditature.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;

public record CandidatureRequest(

        @NotNull(message = "candidateId est obligatoire")
        Long candidateId,

        @NotNull(message = "jobId est obligatoire")
        Long jobId,

        @NotBlank(message = "La motivation est obligatoire")
        String motivation,

        @PastOrPresent(
                message = "La date de candidature ne peut pas être dans le futur"
        )
        LocalDate applicationDate

) {
}