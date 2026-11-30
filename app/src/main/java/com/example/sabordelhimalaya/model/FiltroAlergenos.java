package com.example.sabordelhimalaya.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * CA20.5: alérgenos que el cliente quiere evitar. El filtro es común a toda la app
 * (carta y menú del día), se mantiene al cambiar de categoría y no requiere sesión.
 */
public final class FiltroAlergenos {
    private static final FiltroAlergenos INSTANCE = new FiltroAlergenos();

    private final Set<String> excluidos = new LinkedHashSet<>();

    public FiltroAlergenos() {
    }

    public static FiltroAlergenos get() {
        return INSTANCE;
    }

    public synchronized Set<String> getExcluidos() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(excluidos));
    }

    public synchronized void setExcluidos(Collection<String> codigos) {
        excluidos.clear();
        if (codigos == null) {
            return;
        }
        for (String codigo : codigos) {
            if (codigo != null && !codigo.trim().isEmpty()) {
                excluidos.add(codigo.trim().toUpperCase(Locale.ROOT));
            }
        }
    }

    public synchronized void limpiar() {
        excluidos.clear();
    }

    public synchronized boolean activo() {
        return !excluidos.isEmpty();
    }

    /** true si el plato contiene alguno de los alérgenos excluidos. */
    public synchronized boolean oculta(Plato plato) {
        if (plato == null || excluidos.isEmpty()) {
            return false;
        }
        for (String codigo : plato.getCodigosAlergenos()) {
            if (excluidos.contains(codigo)) {
                return true;
            }
        }
        return false;
    }

    /** Platos sin ninguno de los alérgenos excluidos, en el mismo orden. */
    public List<Plato> filtrar(List<Plato> platos) {
        List<Plato> visibles = new ArrayList<>();
        if (platos == null) {
            return visibles;
        }
        for (Plato plato : platos) {
            if (!oculta(plato)) {
                visibles.add(plato);
            }
        }
        return visibles;
    }
}
