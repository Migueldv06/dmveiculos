package com.dmveiculos.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

public class Veiculo {

    // Opções usadas nos formulários e nos filtros
    public static final List<String> CATEGORIAS   = Arrays.asList("Hatch", "Sedan", "SUV", "Picape", "Esportivo", "Minivan");
    public static final List<String> CAMBIOS      = Arrays.asList("Manual", "Automático");
    public static final List<String> COMBUSTIVEIS = Arrays.asList("Flex", "Gasolina", "Etanol", "Diesel", "Híbrido", "Elétrico");

    private int id;
    private int locadorId;
    private String locadorNome;
    private String marca;
    private String modelo;
    private int ano;
    private String categoria;
    private String cambio;
    private String combustivel;
    private int lugares = 5;
    private String placa;
    private BigDecimal precoDiaria;
    private String descricao;
    private String imagemUrl;
    private boolean temImagemUpload;
    private boolean ativo = true;
    private LocalDate alugadoAte; // preenchido quando o carro está alugado hoje
    private int totalLocacoes;

    public String getNomeCompleto() {
        return marca + " " + modelo;
    }

    public String getAlugadoAteFmt() {
        return alugadoAte == null ? "" : alugadoAte.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getLocadorId() { return locadorId; }
    public void setLocadorId(int locadorId) { this.locadorId = locadorId; }
    public String getLocadorNome() { return locadorNome; }
    public void setLocadorNome(String locadorNome) { this.locadorNome = locadorNome; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public int getAno() { return ano; }
    public void setAno(int ano) { this.ano = ano; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getCambio() { return cambio; }
    public void setCambio(String cambio) { this.cambio = cambio; }
    public String getCombustivel() { return combustivel; }
    public void setCombustivel(String combustivel) { this.combustivel = combustivel; }
    public int getLugares() { return lugares; }
    public void setLugares(int lugares) { this.lugares = lugares; }
    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }
    public BigDecimal getPrecoDiaria() { return precoDiaria; }
    public void setPrecoDiaria(BigDecimal precoDiaria) { this.precoDiaria = precoDiaria; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public String getImagemUrl() { return imagemUrl; }
    public void setImagemUrl(String imagemUrl) { this.imagemUrl = imagemUrl; }
    public boolean isTemImagemUpload() { return temImagemUpload; }
    public void setTemImagemUpload(boolean temImagemUpload) { this.temImagemUpload = temImagemUpload; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
    public LocalDate getAlugadoAte() { return alugadoAte; }
    public void setAlugadoAte(LocalDate alugadoAte) { this.alugadoAte = alugadoAte; }
    public int getTotalLocacoes() { return totalLocacoes; }
    public void setTotalLocacoes(int totalLocacoes) { this.totalLocacoes = totalLocacoes; }
}
