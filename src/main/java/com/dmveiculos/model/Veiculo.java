package com.locadora.model;

public class Veiculo {
    private int id;
    private String modelo;
    private String marca;
    private String placa;
    private int ano;
    private double valorDiaria;
    private String status;

    public Veiculo() {}

    public Veiculo(int id, String modelo, String marca, String placa, int ano, double valorDiaria, String status) {
        this.id = id;
        this.modelo = modelo;
        this.marca = marca;
        this.placa = placa;
        this.ano = ano;
        this.valorDiaria = valorDiaria;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }
    public int getAno() { return ano; }
    public void setAno(int ano) { this.ano = ano; }
    public double getValorDiaria() { return valorDiaria; }
    public void setValorDiaria(double valorDiaria) { this.valorDiaria = valorDiaria; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
