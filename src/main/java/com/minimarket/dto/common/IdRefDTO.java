package com.minimarket.dto.common;

import jakarta.validation.constraints.NotNull;

public class IdRefDTO {

    @NotNull(message = "El id de referencia es obligatorio")
    private Long id;

    public IdRefDTO() {
    }

    public IdRefDTO(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
