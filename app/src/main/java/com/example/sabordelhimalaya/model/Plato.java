package com.example.sabordelhimalaya.model;

import com.example.sabordelhimalaya.model.dto.DishResponse;
import com.example.sabordelhimalaya.util.Alergenos;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Plato {
    private final String id;
    private final String nombre;
    private final String descripcion;
    private final String imagenUrl;
    private final int categoria;
    private final String categoriaNombre;
    private final BigDecimal precio;
    private final boolean disponible;
    private final boolean enCarta;
    private final List<String> alergenos;
    private final List<String> codigosAlergenos;

    public Plato(String id, String nombre, String descripcion, String imagenUrl,
                 int categoria, String categoriaNombre, BigDecimal precio, boolean disponible) {
        this(id, nombre, descripcion, imagenUrl, categoria, categoriaNombre,
                precio, disponible, true);
    }

    public Plato(String id, String nombre, String descripcion, String imagenUrl,
                 int categoria, String categoriaNombre, BigDecimal precio,
                 boolean disponible, boolean enCarta) {
        this(id, nombre, descripcion, imagenUrl, categoria, categoriaNombre,
                precio, disponible, enCarta, null);
    }

    public Plato(String id, String nombre, String descripcion, String imagenUrl,
                 int categoria, String categoriaNombre, BigDecimal precio,
                 boolean disponible, boolean enCarta, List<String> alergenos) {
        this(id, nombre, descripcion, imagenUrl, categoria, categoriaNombre,
                precio, disponible, enCarta, alergenos, null);
    }

    public Plato(String id, String nombre, String descripcion, String imagenUrl,
                 int categoria, String categoriaNombre, BigDecimal precio,
                 boolean disponible, boolean enCarta, List<String> alergenos,
                 List<String> codigosAlergenos) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.imagenUrl = imagenUrl;
        this.categoria = categoria;
        this.categoriaNombre = categoriaNombre;
        this.precio = precio;
        this.disponible = disponible;
        this.enCarta = enCarta;
        this.alergenos = alergenos == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(alergenos));
        this.codigosAlergenos = codigosAlergenos == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(codigosAlergenos));
    }

    public static Plato from(DishResponse response) {
        return new Plato(
                response.id,
                response.nombre,
                response.descripcion,
                response.imagenUrl,
                response.categoria != null ? response.categoria : 0,
                response.categoriaNombre,
                response.precio,
                response.disponible,
                response.enCarta == null || response.enCarta,
                Alergenos.nombres(response.alergenos),
                Alergenos.codigos(response.alergenos)
        );
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public int getCategoria() {
        return categoria;
    }

    public String getCategoriaNombre() {
        return categoriaNombre;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public boolean isEnCarta() {
        return enCarta;
    }

    /** Nombres visibles de los alérgenos del plato; vacía si no tiene ninguno (HU20). */
    public List<String> getAlergenos() {
        return alergenos;
    }

    /** Códigos de los alérgenos (GLUTEN, SOJA...) para el filtro de la carta (CA20.5). */
    public List<String> getCodigosAlergenos() {
        return codigosAlergenos;
    }
}
