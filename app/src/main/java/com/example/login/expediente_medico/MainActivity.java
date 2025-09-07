package com.example.login.expediente_medico;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.login.expediente_medico.data.AppDatabase;
import com.example.login.expediente_medico.ui.HomeActivity;

public class MainActivity extends AppCompatActivity {

    private EditText etCorreo, etContrasena, etRepetirContrasena;
    private Button btnIniciarRegistrar;
    private TextView tvCambiarModo, tvTituloLogin;
    private Switch themeSwitch;

    // SharedPreferences
    private SharedPreferences prefs;
    private static final String PREFS_NAME = "citas_prefs";
    private static final String KEY_USER_EMAIL = "KEY_USER_EMAIL";
    private static final String KEY_IS_LOGGED_IN = "KEY_IS_LOGGED_IN";

    private static final String THEME_PREFS = "theme_prefs";
    private static final String NIGHT_MODE_KEY = "night_mode";

    private boolean modoRegistro = false;
    private AppDatabase db;
    private UsuarioDao usuarioDao;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        // Aplicar modo claro/oscuro antes de mostrar la vista
        SharedPreferences themePrefs = getSharedPreferences(THEME_PREFS, MODE_PRIVATE);
        boolean nightMode = themePrefs.getBoolean(NIGHT_MODE_KEY, false);
        AppCompatDelegate.setDefaultNightMode(
                nightMode ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializar Room y preferencias
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        db = AppDatabase.obtenerInstancia(this);
        usuarioDao = db.usuarioDao();

        // Vincular vistas
        tvTituloLogin = findViewById(R.id.tvTituloLogin);
        etCorreo = findViewById(R.id.etCorreo);
        etContrasena = findViewById(R.id.etContrasena);
        etRepetirContrasena = findViewById(R.id.etRepetirContrasena);
        btnIniciarRegistrar = findViewById(R.id.btnIniciarRegistrar);
        tvCambiarModo = findViewById(R.id.tvCambiarModo);
        themeSwitch = findViewById(R.id.themeSwitch);

        // Configurar switch de tema
        themeSwitch.setChecked(nightMode);
        themeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Guardar preferencia
            SharedPreferences.Editor editor = themePrefs.edit();
            editor.putBoolean(NIGHT_MODE_KEY, isChecked);
            editor.apply();

            // Aplicar tema
            AppCompatDelegate.setDefaultNightMode(
                    isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );

            // Mostrar mensaje visual
            Toast.makeText(this, isChecked ? "Modo oscuro activado" : "Modo claro activado", Toast.LENGTH_SHORT).show();

            // Recargar para aplicar completamente el cambio
            recreate();
        });

        // Cambiar entre login y registro
        tvCambiarModo.setOnClickListener(v -> {
            modoRegistro = !modoRegistro;
            actualizarModo();
        });

        btnIniciarRegistrar.setOnClickListener(v -> {
            if (validarCampos()) {
                if (modoRegistro) {
                    registrarUsuario();
                } else {
                    iniciarSesion();
                }
            }
        });

        actualizarModo();
    }

    private void actualizarModo() {
        if (modoRegistro) {
            tvTituloLogin.setText("Registro");
            btnIniciarRegistrar.setText("Registrarse");
            tvCambiarModo.setText("¿Ya tienes cuenta? Inicia sesión");
            etRepetirContrasena.setVisibility(View.VISIBLE);
        } else {
            tvTituloLogin.setText("Iniciar Sesión");
            btnIniciarRegistrar.setText("Iniciar Sesión");
            tvCambiarModo.setText("¿No tienes cuenta? Regístrate");
            etRepetirContrasena.setVisibility(View.GONE);
        }
    }

    private boolean validarCampos() {
        String email = etCorreo.getText().toString().trim();
        String password = etContrasena.getText().toString().trim();

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etCorreo.setError("Formato de correo inválido");
            etCorreo.requestFocus();
            return false;
        }

        if (password.length() < 6) {
            etContrasena.setError("La contraseña debe tener al menos 6 caracteres");
            etContrasena.requestFocus();
            return false;
        }

        if (modoRegistro) {
            String repeat = etRepetirContrasena.getText().toString().trim();
            if (!password.equals(repeat)) {
                etRepetirContrasena.setError("Las contraseñas no coinciden");
                etRepetirContrasena.requestFocus();
                return false;
            }
        }

        return true;
    }

    private void registrarUsuario() {
        String email = etCorreo.getText().toString().trim();
        String password = etContrasena.getText().toString().trim();

        Usuario nuevo = new Usuario();
        nuevo.setCorreo(email);
        nuevo.setContrasena(password);

        new Thread(() -> {
            long id = usuarioDao.insertar(nuevo);
            runOnUiThread(() -> {
                if (id > 0) {
                    guardarSesion(email);
                    startActivity(new Intent(MainActivity.this, HomeActivity.class));
                    finish();
                } else {
                    Toast.makeText(MainActivity.this, "Error al registrar usuario", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }

    private void iniciarSesion() {
        String email = etCorreo.getText().toString().trim();
        String password = etContrasena.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Completa correo y contraseña", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            Usuario usuario = db.usuarioDao().buscarPorCorreo(email);
            runOnUiThread(() -> {
                if (usuario != null && usuario.getContrasena().equals(password)) {
                    getSharedPreferences("sesion", MODE_PRIVATE)
                            .edit()
                            .putString("usuario_email", email)
                            .apply();
                    startActivity(new Intent(MainActivity.this, HomeActivity.class));
                    finish();
                } else {
                    Toast.makeText(MainActivity.this, "Correo o contraseña incorrectos", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }

    private void guardarSesion(String email) {
        prefs.edit()
                .putString(KEY_USER_EMAIL, email)
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .apply();
    }

    private void irActividadPrincipal() {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
