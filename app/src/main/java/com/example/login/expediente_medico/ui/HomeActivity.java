package com.example.login.expediente_medico.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import com.example.login.expediente_medico.R;
import com.google.android.material.button.MaterialButton;

public class HomeActivity extends AppCompatActivity {

    private static final String THEME_PREFS = "theme_prefs";
    private static final String NIGHT_MODE_KEY = "night_mode";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Aplicar tema antes de mostrar la interfaz
        SharedPreferences themePrefs = getSharedPreferences(THEME_PREFS, MODE_PRIVATE);
        boolean nightMode = themePrefs.getBoolean(NIGHT_MODE_KEY, false);
        AppCompatDelegate.setDefaultNightMode(
                nightMode ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Botón para cambiar el tema
        MaterialButton btnThemeToggle = findViewById(R.id.btnThemeToggle);

        // Establecer texto e ícono según el modo actual
        btnThemeToggle.setText(nightMode ? "Oscuro" : "Claro");
        btnThemeToggle.setIconResource(nightMode ? R.drawable.ic_moon : R.drawable.ic_sun);

        // Acción al hacer clic
        btnThemeToggle.setOnClickListener(v -> {
            boolean nuevoModo = !nightMode;

            SharedPreferences.Editor editor = themePrefs.edit();
            editor.putBoolean(NIGHT_MODE_KEY, nuevoModo);
            editor.apply();

            AppCompatDelegate.setDefaultNightMode(
                    nuevoModo ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );

            recreate(); // Recargar actividad para aplicar tema
        });

        // Botones de navegación
        findViewById(R.id.btnDoctores).setOnClickListener(v ->
                startActivity(new Intent(this, DoctoresActivity.class))
        );
        findViewById(R.id.btnPacientes).setOnClickListener(v ->
                startActivity(new Intent(this, PacientesActivity.class))
        );
        findViewById(R.id.btnEspecialidades).setOnClickListener(v ->
                startActivity(new Intent(this, EspecialidadesActivity.class))
        );
        findViewById(R.id.btnConsultorios).setOnClickListener(v ->
                startActivity(new Intent(this, ConsultoriosActivity.class))
        );
        findViewById(R.id.btnCitas).setOnClickListener(v ->
                startActivity(new Intent(this, CitasActivity.class))
        );
        findViewById(R.id.btnExpediente).setOnClickListener(v ->
                startActivity(new Intent(this, ExpedienteActivity.class))
        );
        findViewById(R.id.btnOrganizaciones).setOnClickListener(v ->
                startActivity(new Intent(this, RegistrarOrganizacionActivity.class))
        );

    }
}
