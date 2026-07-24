package com.example.streamdeckmb.data.model;

public class Perfil {

    private Integer id;
    private String cnombre;

    public Perfil() {
    }

    public Perfil(Integer id, String cnombre) {
        this.id = id;
        this.cnombre = cnombre;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCnombre() {
        return cnombre;
    }

    public void setCnombre(String cnombre) {
        this.cnombre = cnombre;
    }

    @Override
    public String toString() {
        return cnombre != null ? cnombre : "";
    }
}
