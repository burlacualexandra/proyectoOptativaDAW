package proyectoOptativa.tiendaCafe.dto;

import java.math.BigDecimal;
import java.util.List;

public class VerCarritoDTO {
    private List<LineaCarritoDTO> lineas;
    private Integer totalUnidades;
    private BigDecimal costeEnvio;
    private BigDecimal faltaParaEnvioGratis;
    private BigDecimal subtotal;
    private BigDecimal total;
    private List<String> avisos;

    public VerCarritoDTO() {}

    public VerCarritoDTO(List<LineaCarritoDTO> lineas, Integer totalUnidades, BigDecimal costeEnvio, BigDecimal faltaParaEnvioGratis, BigDecimal subtotal, BigDecimal total, List<String> avisos) {
        this.lineas = lineas;
        this.totalUnidades = totalUnidades;
        this.costeEnvio = costeEnvio;
        this.faltaParaEnvioGratis = faltaParaEnvioGratis;
        this.subtotal = subtotal;
        this.total = total;
        this.avisos = avisos;
    }

    public List<LineaCarritoDTO> getLineas() {
        return lineas;
    }

    public void setLineas(List<LineaCarritoDTO> lineas) {
        this.lineas = lineas;
    }

    public Integer getTotalUnidades() {
        return totalUnidades;
    }

    public void setTotalUnidades(Integer totalUnidades) {
        this.totalUnidades = totalUnidades;
    }

    public BigDecimal getCosteEnvio() {
        return costeEnvio;
    }

    public void setCosteEnvio(BigDecimal costeEnvio) {
        this.costeEnvio = costeEnvio;
    }

    public BigDecimal getFaltaParaEnvioGratis() {
        return faltaParaEnvioGratis;
    }

    public void setFaltaParaEnvioGratis(BigDecimal faltaParaEnvioGratis) {
        this.faltaParaEnvioGratis = faltaParaEnvioGratis;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public List<String> getAvisos() {
        return avisos;
    }

    public void setAvisos(List<String> avisos) {
        this.avisos = avisos;
    }
}

