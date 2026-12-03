package com.serviciotecnico.models;

import java.math.BigDecimal;
import java.time.LocalDate;

public class OrdenServicio {

    private int idOrden;
    private Cliente cliente;          // relación N:1 (cada orden pertenece a un cliente)
    private LocalDate fechaOrden;
    private String tipoServicio;
    private BigDecimal costo;
    private String estado;            // Pendiente | En proceso | Finalizada

    public OrdenServicio() {
    }

    public OrdenServicio(int idOrden, Cliente cliente, LocalDate fechaOrden,
                         String tipoServicio, BigDecimal costo, String estado) {
        this.idOrden = idOrden;
        this.cliente = cliente;
        this.fechaOrden = fechaOrden;
        this.tipoServicio = tipoServicio;
        this.costo = costo;
        this.estado = estado;
    }

    public int getIdOrden() { return idOrden; }
    public void setIdOrden(int idOrden) { this.idOrden = idOrden; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public LocalDate getFechaOrden() { return fechaOrden; }
    public void setFechaOrden(LocalDate fechaOrden) { this.fechaOrden = fechaOrden; }

    public String getTipoServicio() { return tipoServicio; }
    public void setTipoServicio(String tipoServicio) { this.tipoServicio = tipoServicio; }

    public BigDecimal getCosto() { return costo; }
    public void setCosto(BigDecimal costo) { this.costo = costo; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
