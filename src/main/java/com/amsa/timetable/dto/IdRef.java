package com.amsa.timetable.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class IdRef {
    @NotNull(message = "Referenced ID is required")
    @Positive(message = "Referenced ID must be positive")
    private Long id;

    public IdRef() {}
    public IdRef(Long id) { this.id = id; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
}
