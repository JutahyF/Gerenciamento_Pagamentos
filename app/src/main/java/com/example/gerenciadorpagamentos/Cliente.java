package com.example.gerenciadorpagamentos;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "Cliente")
public class Cliente {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String nome;
    private String telefone;
    private String chavePix;
    private String dataVencimento; // formato: dd/MM/yyyy
    private String horaEnvio; // formato: HH:mm
    private double valorPagamento;

    // Construtor vazio
    public Cliente() {
    }

    // Construtor completo
    public Cliente(int id, String nome, String telefone, String chavePix,
                   String dataVencimento, String horaEnvio, double valorPagamento) {
        this.id = id;
        this.nome = nome;
        this.telefone = telefone;
        this.chavePix = chavePix;
        this.dataVencimento = dataVencimento;
        this.horaEnvio = horaEnvio;
        this.valorPagamento = valorPagamento;
    }

    // Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getChavePix() {
        return chavePix;
    }

    public void setChavePix(String chavePix) {
        this.chavePix = chavePix;
    }

    public String getDataVencimento() {
        return dataVencimento;
    }

    public void setDataVencimento(String dataVencimento) {
        this.dataVencimento = dataVencimento;
    }

    public String getHoraEnvio() {
        return horaEnvio;
    }

    public void setHoraEnvio(String horaEnvio) {
        this.horaEnvio = horaEnvio;
    }

    public double getValorPagamento() {
        return valorPagamento;
    }

    public void setValorPagamento(double valorPagamento) {
        this.valorPagamento = valorPagamento;
    }
}
