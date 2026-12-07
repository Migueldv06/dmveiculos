package com.dmveiculos.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class Locacao {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private int id;
    private int veiculoId;
    private int clienteId;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private BigDecimal valorTotal;
    private StatusLocacao status;

    // Dados extras vindos de JOIN, para exibir nas telas
    private String veiculoNome;
    private String clienteNome;
    private String clienteEmail;
    private String clienteTelefone;
    private String locadorNome;
    private int locadorId;

    /** Quantidade de diárias: dia de retirada até dia de devolução (mínimo 1). */
    public static long calcularDiarias(LocalDate inicio, LocalDate fim) {
        return Math.max(1, ChronoUnit.DAYS.between(inicio, fim));
    }

    public long getDiarias() {
        return calcularDiarias(dataInicio, dataFim);
    }

    public String getDataInicioFmt() { return dataInicio == null ? "" : dataInicio.format(FMT); }
    public String getDataFimFmt()    { return dataFim == null ? "" : dataFim.format(FMT); }

    /** Cliente só pode cancelar antes da data de retirada. */
    public boolean isCancelavelPeloCliente() {
        return status == StatusLocacao.CONFIRMADA && dataInicio.isAfter(LocalDate.now());
    }

    public boolean isConfirmada() { return status == StatusLocacao.CONFIRMADA; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getVeiculoId() { return veiculoId; }
    public void setVeiculoId(int veiculoId) { this.veiculoId = veiculoId; }
    public int getClienteId() { return clienteId; }
    public void setClienteId(int clienteId) { this.clienteId = clienteId; }
    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal valorTotal) { this.valorTotal = valorTotal; }
    public StatusLocacao getStatus() { return status; }
    public void setStatus(StatusLocacao status) { this.status = status; }
    public String getVeiculoNome() { return veiculoNome; }
    public void setVeiculoNome(String veiculoNome) { this.veiculoNome = veiculoNome; }
    public String getClienteNome() { return clienteNome; }
    public void setClienteNome(String clienteNome) { this.clienteNome = clienteNome; }
    public String getClienteEmail() { return clienteEmail; }
    public void setClienteEmail(String clienteEmail) { this.clienteEmail = clienteEmail; }
    public String getClienteTelefone() { return clienteTelefone; }
    public void setClienteTelefone(String clienteTelefone) { this.clienteTelefone = clienteTelefone; }
    public String getLocadorNome() { return locadorNome; }
    public void setLocadorNome(String locadorNome) { this.locadorNome = locadorNome; }
    public int getLocadorId() { return locadorId; }
    public void setLocadorId(int locadorId) { this.locadorId = locadorId; }
}
