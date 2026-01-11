package com.bivgroup.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FeedbackDto {
    private String userEmail;
    private String message;
    private String category;
    private Integer rating;

    @Getter(AccessLevel.NONE)
    private Boolean urgent;

    public Boolean isUrgent() {
        return urgent;
    }
}
