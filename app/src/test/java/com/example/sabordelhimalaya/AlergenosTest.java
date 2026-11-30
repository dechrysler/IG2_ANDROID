package com.example.sabordelhimalaya;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.sabordelhimalaya.model.Plato;
import com.example.sabordelhimalaya.model.dto.AllergenResponse;
import com.example.sabordelhimalaya.model.dto.DishResponse;
import com.example.sabordelhimalaya.util.Alergenos;

import org.junit.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** HU20: presentación de los alérgenos en la app. */
public class AlergenosTest {
    private static final String NINGUNO = "Sin alérgenos declarados";
    private static final String FORMATO = "Alérgenos: %1$s";

    private static AllergenResponse alergeno(String codigo, String nombre) {
        AllergenResponse response = new AllergenResponse();
        response.codigo = codigo;
        response.nombre = nombre;
        return response;
    }

    @Test
    public void texto_sinAlergenos_muestraSinAlergenosDeclarados() {
        assertEquals(NINGUNO, Alergenos.texto(Collections.emptyList(), NINGUNO));
        assertEquals(NINGUNO, Alergenos.texto(null, NINGUNO));
    }

    @Test
    public void texto_conAlergenos_losUneEnOrden() {
        assertEquals("Gluten · Soja · Sésamo",
                Alergenos.texto(Arrays.asList("Gluten", "Soja", "Sésamo"), NINGUNO));
    }

    @Test
    public void linea_conAlergenos_usaElFormato() {
        assertEquals("Alérgenos: Gluten · Leche",
                Alergenos.linea(Arrays.asList("Gluten", "Leche"), FORMATO, NINGUNO));
    }

    @Test
    public void linea_sinAlergenos_devuelveSinAlergenosDeclarados() {
        assertEquals(NINGUNO, Alergenos.linea(new ArrayList<>(), FORMATO, NINGUNO));
    }

    @Test
    public void nombres_usaElNombreVisibleYElCodigoComoRespaldo() {
        List<String> nombres = Alergenos.nombres(Arrays.asList(
                alergeno("GLUTEN", "Gluten"),
                alergeno("SOJA", null),
                null,
                alergeno("GLUTEN", "Gluten")));

        assertEquals(Arrays.asList("Gluten", "SOJA"), nombres);
    }

    @Test
    public void nombres_conNull_devuelveListaVacia() {
        assertTrue(Alergenos.nombres(null).isEmpty());
    }

    @Test
    public void unir_quitaRepetidosYConservaElOrden() {
        List<String> union = Alergenos.unir(
                Arrays.asList("Gluten", "Soja"),
                null,
                Arrays.asList("Soja", "Leche"),
                Collections.singletonList("Gluten"));

        assertEquals(Arrays.asList("Gluten", "Soja", "Leche"), union);
    }

    @Test
    public void platoFrom_mapeaLosAlergenosDeLaApi() {
        DishResponse dish = new DishResponse();
        dish.id = "1";
        dish.nombre = "Momos de pollo";
        dish.precio = new BigDecimal("8.50");
        dish.categoria = 3;
        dish.alergenos = Arrays.asList(alergeno("GLUTEN", "Gluten"), alergeno("SESAMO", "Sésamo"));

        Plato plato = Plato.from(dish);

        assertEquals(Arrays.asList("Gluten", "Sésamo"), plato.getAlergenos());
    }

    @Test
    public void platoFrom_sinCampoAlergenos_quedaSinAlergenos() {
        DishResponse dish = new DishResponse();
        dish.id = "2";
        dish.nombre = "Té masala";

        assertTrue(Plato.from(dish).getAlergenos().isEmpty());
    }
}
