package com.example.sabordelhimalaya.util;

import com.example.sabordelhimalaya.model.dto.AllergenResponse;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** HU20: utilidades para mostrar los alérgenos de un plato. */
public final class Alergenos {
    public static final String SEPARADOR = " · ";

    private Alergenos() {
    }

    /** Nombres visibles de los alérgenos devueltos por la API, en el orden recibido. */
    public static List<String> nombres(List<AllergenResponse> alergenos) {
        List<String> nombres = new ArrayList<>();
        if (alergenos == null) {
            return nombres;
        }
        for (AllergenResponse alergeno : alergenos) {
            if (alergeno == null) {
                continue;
            }
            String nombre = alergeno.nombre != null && !alergeno.nombre.trim().isEmpty()
                    ? alergeno.nombre.trim()
                    : alergeno.codigo;
            if (nombre != null && !nombre.trim().isEmpty() && !nombres.contains(nombre)) {
                nombres.add(nombre);
            }
        }
        return nombres;
    }

    /** Códigos de los alérgenos devueltos por la API (CA20.5), en mayúsculas y sin repetir. */
    public static List<String> codigos(List<AllergenResponse> alergenos) {
        List<String> codigos = new ArrayList<>();
        if (alergenos == null) {
            return codigos;
        }
        for (AllergenResponse alergeno : alergenos) {
            if (alergeno == null || alergeno.codigo == null || alergeno.codigo.trim().isEmpty()) {
                continue;
            }
            String codigo = alergeno.codigo.trim().toUpperCase(java.util.Locale.ROOT);
            if (!codigos.contains(codigo)) {
                codigos.add(codigo);
            }
        }
        return codigos;
    }

    /** Une las listas sin repetir alérgenos, conservando el orden de aparición. */
    @SafeVarargs
    public static List<String> unir(Collection<String>... listas) {
        Set<String> union = new LinkedHashSet<>();
        if (listas != null) {
            for (Collection<String> lista : listas) {
                if (lista == null) {
                    continue;
                }
                for (String nombre : lista) {
                    if (nombre != null && !nombre.trim().isEmpty()) {
                        union.add(nombre.trim());
                    }
                }
            }
        }
        return new ArrayList<>(union);
    }

    /**
     * Texto que se muestra al cliente: los alérgenos separados por « · » o
     * {@code sinAlergenos} («Sin alérgenos declarados») si la lista está vacía.
     */
    public static String texto(List<String> nombres, String sinAlergenos) {
        if (nombres == null || nombres.isEmpty()) {
            return sinAlergenos;
        }
        return String.join(SEPARADOR, nombres);
    }

    /**
     * Línea para listas y resúmenes: {@code formato} (por ejemplo «Alérgenos: %1$s») con los
     * alérgenos, o {@code sinAlergenos} si el plato no tiene ninguno.
     */
    public static String linea(List<String> nombres, String formato, String sinAlergenos) {
        if (nombres == null || nombres.isEmpty()) {
            return sinAlergenos;
        }
        return String.format(formato, texto(nombres, sinAlergenos));
    }
}
