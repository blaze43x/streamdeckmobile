package com.example.streamdeckmb.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.example.streamdeckmb.R;
import com.example.streamdeckmb.data.model.Boton;
import com.example.streamdeckmb.data.model.Perfil;
import com.example.streamdeckmb.data.repository.BotonRepository;
import com.example.streamdeckmb.data.repository.PerfilRepository;
import com.example.streamdeckmb.util.ApiConfig;
import com.example.streamdeckmb.util.UrlExecutor;

import java.util.ArrayList;
import java.util.List;

public class StreamDeckActivity extends AppCompatActivity {

    private static final int COLUMNS = 4;
    private static final int ROWS = 5;
    private static final int BUTTONS_PER_PAGE = COLUMNS * ROWS;

    private GridLayout deckGrid;
    private TextView pageIndicator;
    private ImageButton btnPrev;
    private ImageButton btnNext;
    private Spinner profileSpinner;
    private int currentPage = 1;
    private int totalPages = 1;

    private final PerfilRepository perfilRepository = new PerfilRepository();
    private final BotonRepository botonRepository = new BotonRepository();
    private final List<Perfil> perfiles = new ArrayList<>();
    private final List<Boton> botones = new ArrayList<>();
    private Integer selectedPerfilId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        deckGrid = findViewById(R.id.deck_grid);
        pageIndicator = findViewById(R.id.text_page_indicator);
        btnPrev = findViewById(R.id.btn_prev_page);
        btnNext = findViewById(R.id.btn_next_page);
        profileSpinner = findViewById(R.id.spinner_profile);

        setupProfileSpinner();
        cargarPerfiles();

        btnPrev.setOnClickListener(v -> goToPage(currentPage - 1));
        btnNext.setOnClickListener(v -> goToPage(currentPage + 1));

        View gridHost = (View) deckGrid.getParent();
        gridHost.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            if (right - left != oldRight - oldLeft || bottom - top != oldBottom - oldTop) {
                renderCurrentPage();
            }
        });
        gridHost.post(this::renderCurrentPage);
    }

    private void setupProfileSpinner() {
        ArrayAdapter<Perfil> adapter = new ArrayAdapter<Perfil>(
                this,
                R.layout.item_spinner_profile,
                perfiles
        ) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView view = (TextView) super.getView(position, convertView, parent);
                view.setTextColor(ContextCompat.getColor(StreamDeckActivity.this, R.color.neon_red));
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                TextView view = (TextView) super.getDropDownView(position, convertView, parent);
                view.setTextColor(ContextCompat.getColor(StreamDeckActivity.this, R.color.neon_red));
                view.setBackgroundColor(ContextCompat.getColor(StreamDeckActivity.this, R.color.panel_bg));
                return view;
            }
        };
        adapter.setDropDownViewResource(R.layout.item_spinner_profile);
        profileSpinner.setAdapter(adapter);

        profileSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position < 0 || position >= perfiles.size()) {
                    return;
                }
                Perfil perfil = perfiles.get(position);
                Integer nuevoId = perfil.getId();
                if (nuevoId == null) {
                    return;
                }
                if (nuevoId.equals(selectedPerfilId) && !botones.isEmpty()) {
                    return;
                }
                selectedPerfilId = nuevoId;
                cargarBotones(nuevoId);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedPerfilId = null;
                botones.clear();
                currentPage = 1;
                totalPages = 1;
                renderCurrentPage();
            }
        });
    }

    private void cargarPerfiles() {
        perfilRepository.listarPorUsuario(ApiConfig.DEFAULT_USER_ID, new PerfilRepository.PerfilCallback() {
            @Override
            public void onSuccess(List<Perfil> resultado) {
                if (isFinishing()) {
                    return;
                }
                perfiles.clear();
                perfiles.addAll(resultado);

                ArrayAdapter<Perfil> adapter = (ArrayAdapter<Perfil>) profileSpinner.getAdapter();
                adapter.notifyDataSetChanged();

                if (!perfiles.isEmpty()) {
                    selectedPerfilId = null;
                    profileSpinner.setSelection(0);
                    profileSpinner.post(() -> {
                        if (selectedPerfilId == null && !perfiles.isEmpty()
                                && perfiles.get(0).getId() != null) {
                            selectedPerfilId = perfiles.get(0).getId();
                            cargarBotones(selectedPerfilId);
                        }
                    });
                } else {
                    Toast.makeText(StreamDeckActivity.this, "No hay perfiles para este usuario", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String mensaje) {
                if (isFinishing()) {
                    return;
                }
                Toast.makeText(StreamDeckActivity.this, mensaje, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void cargarBotones(int idPerfil) {
        botonRepository.listarPorPerfil(idPerfil, new BotonRepository.BotonCallback() {
            @Override
            public void onSuccess(List<Boton> resultado) {
                if (isFinishing()) {
                    return;
                }
                if (selectedPerfilId == null || selectedPerfilId != idPerfil) {
                    return;
                }

                botones.clear();
                botones.addAll(resultado);
                currentPage = 1;
                totalPages = Math.max(1, (int) Math.ceil(botones.size() / (double) BUTTONS_PER_PAGE));
                renderCurrentPage();

                if (botones.isEmpty()) {
                    Toast.makeText(StreamDeckActivity.this, "Este perfil no tiene botones", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String mensaje) {
                if (isFinishing()) {
                    return;
                }
                if (selectedPerfilId == null || selectedPerfilId != idPerfil) {
                    return;
                }
                botones.clear();
                currentPage = 1;
                totalPages = 1;
                renderCurrentPage();
                Toast.makeText(StreamDeckActivity.this, mensaje, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void goToPage(int page) {
        if (page < 1 || page > totalPages || page == currentPage) {
            return;
        }
        currentPage = page;
        renderCurrentPage();
    }

    private void renderCurrentPage() {
        View gridHost = (View) deckGrid.getParent();
        int availableWidth = gridHost.getWidth();
        int availableHeight = gridHost.getHeight();
        if (availableWidth <= 0 || availableHeight <= 0) {
            return;
        }

        deckGrid.removeAllViews();
        updatePageControls();

        int gap = getResources().getDimensionPixelSize(R.dimen.grid_gap);
        int cellWidth = (availableWidth - gap * (COLUMNS - 1)) / COLUMNS;
        int cellHeight = (availableHeight - gap * (ROWS - 1)) / ROWS;
        int cellSize = Math.max(Math.min(cellWidth, cellHeight), 1);

        LayoutInflater inflater = LayoutInflater.from(this);
        int startIndex = (currentPage - 1) * BUTTONS_PER_PAGE;
        int endIndex = Math.min(startIndex + BUTTONS_PER_PAGE, botones.size());

        for (int index = startIndex; index < endIndex; index++) {
            Boton boton = botones.get(index);
            int gridIndex = index - startIndex;
            int row = gridIndex / COLUMNS;
            int column = gridIndex % COLUMNS;

            View buttonView = inflater.inflate(R.layout.item_deck_button, deckGrid, false);
            ImageView iconView = buttonView.findViewById(R.id.deck_button_icon);

            String label = boton.getCnombre() != null ? boton.getCnombre() : "";
            String iconUrl = ApiConfig.buildIconUrl(boton.getCicono());

            Glide.with(this)
                    .load(iconUrl)
                    .placeholder(R.drawable.ic_stream)
                    .error(R.drawable.ic_stream)
                    .into(iconView);

            buttonView.setContentDescription(getString(R.string.deck_button, label));
            buttonView.setOnClickListener(v -> {
                if (boton.getId() != null) {
                    UrlExecutor.get("api/boton/accion/" + boton.getId());
                }
            });

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = cellSize;
            params.height = cellSize;
            params.rowSpec = GridLayout.spec(row);
            params.columnSpec = GridLayout.spec(column);
            params.setMargins(
                    column == 0 ? 0 : gap / 2,
                    row == 0 ? 0 : gap / 2,
                    column == COLUMNS - 1 ? 0 : gap / 2,
                    row == ROWS - 1 ? 0 : gap / 2
            );
            buttonView.setLayoutParams(params);
            deckGrid.addView(buttonView);
        }
    }

    private void updatePageControls() {
        pageIndicator.setText(getString(R.string.page_indicator, currentPage, totalPages));
        btnPrev.setEnabled(currentPage > 1);
        btnNext.setEnabled(currentPage < totalPages);
        btnPrev.setAlpha(currentPage > 1 ? 1f : 0.35f);
        btnNext.setAlpha(currentPage < totalPages ? 1f : 0.35f);
    }
}
