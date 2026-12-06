package com.dannyperez23.triVial.dto;

import java.util.List;

public record ErrorResponse(
        int status,
        List<FieldErrorDetail> errors
) {
}
