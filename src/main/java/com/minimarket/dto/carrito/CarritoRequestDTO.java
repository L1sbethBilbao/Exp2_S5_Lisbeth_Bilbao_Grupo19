package com.minimarket.dto.carrito;

import com.minimarket.dto.common.IdRefDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class CarritoRequestDTO {

    private Long id;

    @NotNull(message = "El usuario es obligatorio")
    @Valid
    private IdRefDTO usuario;

    @NotNull(message = "El producto es obligatorio")
    @Valid
    private IdRefDTO producto;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    private Integer cantidad;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public IdRefDTO getUsuario() {
        return usuario;
    }

    public void setUsuario(IdRefDTO usuario) {
        this.usuario = usuario;
    }

    public IdRefDTO getProducto() {
        return producto;
    }

    public void setProducto(IdRefDTO producto) {
        this.producto = producto;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }
}
