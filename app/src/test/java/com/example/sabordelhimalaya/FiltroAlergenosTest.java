package com.example.sabordelhimalaya;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.sabordelhimalaya.model.FiltroAlergenos;
import com.example.sabordelhimalaya.model.Plato;
import com.example.sabordelhimalaya.model.dto.AllergenResponse;
import com.example.sabordelhimalaya.model.dto.DishResponse;
import com.example.sabordelhimalaya.util.Alergenos;

import org.junit.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** CA20.5: filtro de la carta y del menú del día por alérgenos. */
public class FiltroAlergenosTest {

    private static Plato plato(String nombre, String... codigos) {
        return new Plato(nombre, nombre, "", null, 1, "Entrantes", BigDecimal.ONE,
                true, true, Arrays.asList(codigos), Arrays.asList(codigos));
    }

    @Test
    public void sinFiltro_muestraTodosLosPlatos() {
        FiltroAlergenos filtro = new FiltroAlergenos();
        List<Plato> platos = Arrays.asList(plato("A", "GLUTEN"), plato("B"));

        assertFalse(filtro.activo());
        assertEquals(platos, filtro.filtrar(platos));
    }

    @Test
    public void conFiltro_ocultaLosPlatosConAlgunAlergenoSeleccionado() {
        FiltroAlergenos filtro = new FiltroAlergenos();
        filtro.setExcluidos(Arrays.asList("GLUTEN", "SESAMO"));
        Plato momos = plato("Momos", "GLUTEN", "SOJA");
        Plato lassi = plato("Lassi", "LECHE");
        Plato dal = plato("Dal");
        Plato pan = plato("Pan de sésamo", "SESAMO");

        List<Plato> visibles = filtro.filtrar(Arrays.asList(momos, lassi, dal, pan));

        assertEquals(Arrays.asList(lassi, dal), visibles);
    }

    @Test
    public void siNingunPlatoPasaElFiltro_devuelveListaVacia() {
        FiltroAlergenos filtro = new FiltroAlergenos();
        filtro.setExcluidos(Collections.singletonList("LECHE"));

        assertTrue(filtro.filtrar(Arrays.asList(plato("Raita", "LECHE"),
                plato("Kheer", "LECHE", "FRUTOS_CASCARA"))).isEmpty());
    }

    @Test
    public void quitarElFiltro_vuelveAMostrarTodosLosPlatos() {
        FiltroAlergenos filtro = new FiltroAlergenos();
        filtro.setExcluidos(Collections.singletonList("GLUTEN"));
        List<Plato> platos = Arrays.asList(plato("Naan", "GLUTEN"), plato("Arroz"));
        assertEquals(1, filtro.filtrar(platos).size());

        filtro.limpiar();

        assertFalse(filtro.activo());
        assertEquals(platos, filtro.filtrar(platos));
    }

    @Test
    public void setExcluidos_normalizaMayusculasEspaciosYVacios() {
        FiltroAlergenos filtro = new FiltroAlergenos();
        filtro.setExcluidos(Arrays.asList(" gluten ", "", null, "Soja"));

        assertEquals(2, filtro.getExcluidos().size());
        assertTrue(filtro.getExcluidos().contains("GLUTEN"));
        assertTrue(filtro.oculta(plato("Tofu", "SOJA")));
    }

    @Test
    public void elFiltroSeAplicaIgualEnCualquierCategoria() {
        FiltroAlergenos filtro = new FiltroAlergenos();
        filtro.setExcluidos(Collections.singletonList("HUEVOS"));
        List<Plato> entrantes = Arrays.asList(plato("Pakora", "HUEVOS"), plato("Samosa"));
        List<Plato> postres = Arrays.asList(plato("Flan", "HUEVOS", "LECHE"), plato("Fruta"));

        assertEquals(1, filtro.filtrar(entrantes).size());
        assertEquals(1, filtro.filtrar(postres).size());
        assertEquals("Fruta", filtro.filtrar(postres).get(0).getNombre());
    }

    @Test
    public void platoFrom_guardaLosCodigosParaElFiltro() {
        AllergenResponse gluten = new AllergenResponse();
        gluten.codigo = "gluten";
        gluten.nombre = "Gluten";
        DishResponse dish = new DishResponse();
        dish.id = "1";
        dish.nombre = "Momos";
        dish.alergenos = Collections.singletonList(gluten);

        Plato plato = Plato.from(dish);
        FiltroAlergenos filtro = new FiltroAlergenos();
        filtro.setExcluidos(Collections.singletonList("GLUTEN"));

        assertEquals(Collections.singletonList("GLUTEN"), plato.getCodigosAlergenos());
        assertTrue(filtro.oculta(plato));
    }

    @Test
    public void codigos_ignoraNulosYRepetidos() {
        AllergenResponse a = new AllergenResponse();
        a.codigo = "SOJA";
        AllergenResponse b = new AllergenResponse();
        b.codigo = "soja";

        assertEquals(Collections.singletonList("SOJA"),
                Alergenos.codigos(Arrays.asList(a, null, b)));
        assertTrue(Alergenos.codigos(null).isEmpty());
    }
}
