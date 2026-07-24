package com.example.streamdeckmb.data.model;

public class Boton {

    private Integer id;
    private String cnombre;
    private String ccolor;
    private String cicono;
    private Integer idtipoaccion;
    private String caccion;

    public Boton() {
    }

    public Boton(Integer id, String cnombre, String ccolor, String cicono,
                 Integer idtipoaccion, String caccion) {
        this.id = id;
        this.cnombre = cnombre;
        this.ccolor = ccolor;
        this.cicono = cicono;
        this.idtipoaccion = idtipoaccion;
        this.caccion = caccion;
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

    public String getCcolor() {
        return ccolor;
    }

    public void setCcolor(String ccolor) {
        this.ccolor = ccolor;
    }

    public String getCicono() {
        return cicono;
    }

    public void setCicono(String cicono) {
        this.cicono = cicono;
    }

    public Integer getIdtipoaccion() {
        return idtipoaccion;
    }

    public void setIdtipoaccion(Integer idtipoaccion) {
        this.idtipoaccion = idtipoaccion;
    }

    public String getCaccion() {
        return caccion;
    }

    public void setCaccion(String caccion) {
        this.caccion = caccion;
    }
}
