package com.example.af_anaaraujo_giuliarokicki;

import java.util.Date;

public class Viagem {
    private String id;
    private String idUsuario;
    private String nome;
    private String descricao;
    private String categoria;
    private String data;
    private String endereco;
    private double latitude;
    private double longitude;
    private double temperatura;
    private String condicaoTempo;
    private double vento;
    private String tipo;

    public Viagem(){};
    public Viagem(String id, String idUsuario, String nome, String descricao, String categoria, String data, String endereco, double latitude, double longitude, double temperatura, String condicaoTempo, double vento, String tipo) {
        this.id = id;
        this.idUsuario = idUsuario;
        this.nome = nome;
        this.descricao = descricao;
        this.categoria = categoria;
        this.data = data;
        this.endereco = endereco;
        this.latitude = latitude;
        this.longitude = longitude;
        this.temperatura = temperatura;
        this.condicaoTempo = condicaoTempo;
        this.vento = vento;
        this.tipo = tipo;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(String idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public double getTemperatura() {
        return temperatura;
    }

    public void setTemperatura(double temperatura) {
        this.temperatura = temperatura;
    }

    public String getCondicaoTempo() {
        return condicaoTempo;
    }

    public void setCondicaoTempo(String condicaoTempo) {
        this.condicaoTempo = condicaoTempo;
    }

    public double getVento() {
        return vento;
    }

    public void setVento(double vento) {
        this.vento = vento;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }
}