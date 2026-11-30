package com.example.sabordelhimalaya.view;

import android.graphics.Rect;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;

import com.bumptech.glide.Glide;
import com.example.sabordelhimalaya.R;
import com.example.sabordelhimalaya.model.Categoria;
import com.example.sabordelhimalaya.model.FiltroAlergenos;
import com.example.sabordelhimalaya.model.Menu;
import com.example.sabordelhimalaya.model.Plato;
import com.example.sabordelhimalaya.util.Alergenos;
import com.example.sabordelhimalaya.util.Formatters;
import com.example.sabordelhimalaya.util.ImageUrls;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Principal2View {

    public interface Listener {
        void onAddPlato(Plato plato);

        void onPlatoClick(Plato plato);

        void onMenuClick(Menu menu);
    }

    private final View content;
    private final LayoutInflater inflater;
    private final Listener listener;
    private final Map<Integer, LinearLayout> categoryContainers = new HashMap<>();
    private final Map<Integer, TextView> categoryTitles = new HashMap<>();
    private final Map<Integer, List<Plato>> platosPorCategoria = new LinkedHashMap<>();
    private Menu menuDelDia;
    private MaterialButton filterButton;
    private View clearFilterButton;

    private LinearLayout categoryButtons;
    private LinearLayout categorySections;
    private FrameLayout dailyContent;
    private View state;
    private View progress;
    private TextView stateText;
    private View retry;
    private MaterialButton dailyButton;
    private Runnable retryAction;

    public Principal2View(View content, Listener listener) {
        this.content = content;
        this.listener = listener;
        this.inflater = LayoutInflater.from(content.getContext());
    }

    public void initialize(Runnable onCestaClick, Runnable onPedidosClick,
                           Runnable onProfileClick) {
        ViewCompat.setOnApplyWindowInsetsListener(content, (view, windowInsets) -> {
            Insets safe = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        categoryButtons = content.findViewById(R.id.category_buttons);
        categorySections = content.findViewById(R.id.category_sections);
        dailyContent = content.findViewById(R.id.daily_content);
        state = content.findViewById(R.id.carta_state);
        progress = content.findViewById(R.id.carta_progress);
        stateText = content.findViewById(R.id.carta_state_text);
        retry = content.findViewById(R.id.button_carta_retry);
        dailyButton = content.findViewById(R.id.category_daily);

        dailyButton.setOnClickListener(view -> {
            selectCategory(dailyButton);
            scrollToTitle(content.findViewById(R.id.daily_title));
        });
        retry.setOnClickListener(view -> {
            if (retryAction != null) {
                retryAction.run();
            }
        });
        content.findViewById(R.id.button_profile).setOnClickListener(view -> onProfileClick.run());
        filterButton = content.findViewById(R.id.button_allergen_filter);
        clearFilterButton = content.findViewById(R.id.button_allergen_clear);

        BottomNavigationView navigation = content.findViewById(R.id.principal_navigation);
        navigation.setItemActiveIndicatorEnabled(false);
        navigation.setSelectedItemId(R.id.nav_menu);
        navigation.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_basket) {
                onCestaClick.run();
            } else if (item.getItemId() == R.id.nav_orders) {
                onPedidosClick.run();
            }
            return item.getItemId() == R.id.nav_menu;
        });
        selectCategory(dailyButton);
        ViewCompat.requestApplyInsets(content);
    }

    /** CA20.5: botones del filtro de alérgenos (abrir el diálogo y quitar el filtro). */
    public void setFiltroListeners(Runnable onFiltrar, Runnable onQuitarFiltro) {
        filterButton.setOnClickListener(view -> onFiltrar.run());
        clearFilterButton.setOnClickListener(view -> onQuitarFiltro.run());
        actualizarBotonFiltro(null);
    }

    /** Vuelve a pintar la carta y el menú del día con el filtro actual. */
    public void aplicarFiltro(String resumenFiltro) {
        actualizarBotonFiltro(resumenFiltro);
        for (Map.Entry<Integer, List<Plato>> entry : platosPorCategoria.entrySet()) {
            renderPlatos(entry.getKey(), entry.getValue());
        }
        if (menuDelDia != null) {
            showMenu(menuDelDia);
        }
    }

    private void actualizarBotonFiltro(String resumenFiltro) {
        boolean activo = FiltroAlergenos.get().activo() && resumenFiltro != null;
        filterButton.setText(activo
                ? content.getContext().getString(R.string.allergen_filter_active, resumenFiltro)
                : content.getContext().getString(R.string.allergen_filter_button));
        clearFilterButton.setVisibility(activo ? View.VISIBLE : View.GONE);
    }

    public void showLoading() {
        if (!categoryContainers.isEmpty()) {

            state.setVisibility(View.GONE);
            return;
        }
        state.setVisibility(View.VISIBLE);
        progress.setVisibility(View.VISIBLE);
        retry.setVisibility(View.GONE);
        stateText.setText(R.string.carta_loading);
        retryAction = null;
        dailyContent.removeAllViews();
        categorySections.removeAllViews();
    }

    public void showError(String mensaje, Runnable reintentar) {
        state.setVisibility(View.VISIBLE);
        progress.setVisibility(View.GONE);
        retry.setVisibility(View.VISIBLE);
        stateText.setText(mensaje);
        retryAction = reintentar;
        if (categoryContainers.isEmpty()) {
            dailyContent.removeAllViews();
            categorySections.removeAllViews();
        }
    }

    public void showCategorias(List<Categoria> categorias) {
        state.setVisibility(View.GONE);
        categorySections.removeAllViews();
        categoryContainers.clear();
        categoryTitles.clear();
        platosPorCategoria.clear();

        for (int i = categoryButtons.getChildCount() - 1; i >= 0; i--) {
            View child = categoryButtons.getChildAt(i);
            if (child != dailyButton) {
                categoryButtons.removeViewAt(i);
            }
        }

        for (Categoria categoria : categorias) {
            MaterialButton button = (MaterialButton) inflater.inflate(
                    R.layout.item_categoria, categoryButtons, false);
            button.setId(View.generateViewId());
            button.setText(categoria.getNombreVisible());
            button.setCheckable(true);
            button.setTag(categoria.getNumero());
            button.setOnClickListener(view -> {
                selectCategory((MaterialButton) view);
                scrollToTitle(categoryTitles.get((Integer) view.getTag()));
            });
            categoryButtons.addView(button);

            View section = inflater.inflate(R.layout.item_seccion_categoria, categorySections, false);
            TextView title = section.findViewById(R.id.category_section_title);
            title.setText(categoria.getNombreVisible());
            categoryTitles.put(categoria.getNumero(), title);

            LinearLayout container = section.findViewById(R.id.category_section_content);
            TextView cargando = new TextView(content.getContext());
            cargando.setText(R.string.loading);
            cargando.setPadding(dp(12), dp(12), dp(12), dp(12));
            container.addView(cargando);
            categoryContainers.put(categoria.getNumero(), container);
            categorySections.addView(section);
        }
        selectCategory(dailyButton);
    }

    public void showPlatos(int numeroCategoria, List<Plato> platos) {
        platosPorCategoria.put(numeroCategoria, platos);
        renderPlatos(numeroCategoria, platos);
    }

    private void renderPlatos(int numeroCategoria, List<Plato> todos) {
        LinearLayout container = categoryContainers.get(numeroCategoria);
        if (container == null) {
            return;
        }
        container.removeAllViews();
        List<Plato> platos = FiltroAlergenos.get().filtrar(todos);
        if (platos.isEmpty()) {
            TextView vacio = new TextView(content.getContext());
            vacio.setText(todos.isEmpty()
                    ? R.string.carta_empty_category
                    : R.string.allergen_filter_empty);
            vacio.setPadding(dp(12), dp(16), dp(12), dp(16));
            vacio.setTextColor(content.getResources().getColor(R.color.registration_text, null));
            container.addView(vacio);
            return;
        }
        for (Plato plato : platos) {
            View item = inflater.inflate(R.layout.item_plato, container, false);
            ((TextView) item.findViewById(R.id.dish_name)).setText(plato.getNombre());
            TextView descripcion = item.findViewById(R.id.dish_description);
            if (plato.getDescripcion() == null || plato.getDescripcion().isEmpty()) {
                descripcion.setVisibility(View.GONE);
            } else {
                descripcion.setText(plato.getDescripcion());
            }
            ((TextView) item.findViewById(R.id.dish_price)).setText(Formatters.money(plato.getPrecio()));
            ((TextView) item.findViewById(R.id.dish_allergens)).setText(Alergenos.linea(
                    plato.getAlergenos(),
                    content.getContext().getString(R.string.allergens_line),
                    content.getContext().getString(R.string.allergens_none)));
            cargarImagen(item.findViewById(R.id.dish_image), plato.getImagenUrl());
            item.findViewById(R.id.button_add_dish)
                    .setOnClickListener(view -> listener.onAddPlato(plato));
            item.setOnClickListener(view -> listener.onPlatoClick(plato));
            container.addView(item);
        }
    }

    public void showPlatosError(int numeroCategoria, String mensaje) {
        LinearLayout container = categoryContainers.get(numeroCategoria);
        if (container == null) {
            return;
        }
        container.removeAllViews();
        TextView error = new TextView(content.getContext());
        error.setText(mensaje);
        error.setPadding(dp(12), dp(16), dp(12), dp(16));
        error.setTextColor(content.getResources().getColor(R.color.registration_text, null));
        container.addView(error);
    }

    public void showMenu(Menu menu) {
        dailyContent.removeAllViews();
        if (menu == null || !esMenuDelDia(menu)) {
            showMenuMessage(content.getContext().getString(R.string.carta_no_menu));
            return;
        }
        menuDelDia = menu;
        View item = inflater.inflate(R.layout.item_menu_hoy, dailyContent, false);
        ((TextView) item.findViewById(R.id.menu_name)).setText(menu.getNombre());
        TextView descripcion = item.findViewById(R.id.menu_description);
        if (menu.getDescripcion() == null || menu.getDescripcion().isEmpty()) {
            descripcion.setVisibility(View.GONE);
        } else {
            descripcion.setText(menu.getDescripcion());
        }
        TextView componentes = item.findViewById(R.id.menu_components);
        componentes.setVisibility(View.VISIBLE);
        FiltroAlergenos filtro = FiltroAlergenos.get();
        int entrantes = filtro.filtrar(menu.getEntrantes()).size();
        int principales = filtro.filtrar(menu.getPrincipales()).size();
        int postres = filtro.filtrar(menu.getPostres()).size();
        int bebidas = filtro.filtrar(menu.getBebidas()).size();
        String resumen = content.getContext().getString(R.string.menu_sections_summary,
                entrantes, principales, postres, bebidas);
        if (filtro.activo() && (entrantes == 0 || principales == 0 || postres == 0 || bebidas == 0)) {
            resumen = resumen + "\n"
                    + content.getContext().getString(R.string.allergen_filter_empty);
        }
        componentes.setText(resumen);
        ((TextView) item.findViewById(R.id.menu_price)).setText(Formatters.money(menu.getPrecio()));
        List<Plato> todos = menu.getTodosLosPlatos();
        String imagen = todos.isEmpty() ? null : todos.get(0).getImagenUrl();
        cargarImagen(item.findViewById(R.id.menu_image), imagen);
        item.setOnClickListener(view -> listener.onMenuClick(menu));
        dailyContent.addView(item);
    }

    /** Solo se pinta el menú cuya fecha coincide con la fecha actual del dispositivo. */
    private boolean esMenuDelDia(Menu menu) {
        return menu.getFechaMenuDelDia() != null
                && menu.getFechaMenuDelDia().equals(LocalDate.now());
    }

    public void showMenuMessage(String mensaje) {
        menuDelDia = null;
        dailyContent.removeAllViews();
        TextView texto = new TextView(content.getContext());
        texto.setText(mensaje);
        texto.setPadding(dp(4), dp(8), dp(4), dp(8));
        texto.setTextColor(content.getResources().getColor(R.color.registration_text, null));
        texto.setTextSize(16);
        dailyContent.addView(texto);
    }

    private void cargarImagen(ImageView imageView, String imagenUrl) {
        String url = ImageUrls.resolve(imagenUrl);
        if (url == null) {
            imageView.setImageResource(R.drawable.ic_plato_placeholder);
            return;
        }
        Glide.with(imageView)
                .load(url)
                .placeholder(R.drawable.ic_plato_placeholder)
                .error(R.drawable.ic_plato_placeholder)
                .centerCrop()
                .into(imageView);
    }

    private void selectCategory(MaterialButton selected) {
        for (int i = 0; i < categoryButtons.getChildCount(); i++) {
            View child = categoryButtons.getChildAt(i);
            if (child instanceof MaterialButton) {
                ((MaterialButton) child).setChecked(child == selected);
            }
        }
    }

    private void scrollToTitle(View title) {
        if (title == null) {
            return;
        }
        NestedScrollView scroll = content.findViewById(R.id.carta_scroll);
        scroll.post(() -> {
            ViewGroup sections = (ViewGroup) scroll.getChildAt(0);
            Rect position = new Rect();
            title.getDrawingRect(position);
            sections.offsetDescendantRectToMyCoords(title, position);
            int margin = dp(16);
            scroll.smoothScrollTo(0, Math.max(0, position.top - margin));
        });
    }

    private int dp(int value) {
        return Math.round(value * content.getResources().getDisplayMetrics().density);
    }
}
