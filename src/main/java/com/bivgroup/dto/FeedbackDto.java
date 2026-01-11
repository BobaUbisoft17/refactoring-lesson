package com.bivgroup.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FeedbackDto {

    @NotBlank(message = "Email is required")
    private String userEmail;
    @NotBlank(message = "Message is required")
    private String message;
    @NotEmpty
    private String category;
    @NotNull
    private Integer rating;

    @Getter(AccessLevel.NONE)
    private boolean urgent = false;

    public Boolean isUrgent() {
        return urgent;
    }
}
