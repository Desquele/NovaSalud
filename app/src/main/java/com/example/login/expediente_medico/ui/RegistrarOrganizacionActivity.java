package com.example.login.expediente_medico.ui;

import android.os.Bundle;
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.Observer;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.CheckBox;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.login.expediente_medico.data.Organizacion;
import com.example.login.expediente_medico.repository.ResultadoRegistro;
import com.example.login.expediente_medico.viewmodel.OrganizacionViewModel;
import com.example.login.expediente_medico.R;

public class RegistrarOrganizacionActivity extends AppCompatActivity {

    // Declaración de variables
    private EditText etCorreo, etNIT, etPassword, etConfirmPassword;
    private CheckBox cbTerms;
    private Button btnRegistrar;

    // ViewModel
    private OrganizacionViewModel organizacionViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_registrar_informacion);

        // Vincular vistas
        etCorreo = findViewById(R.id.etCorreo);
        etNIT = findViewById(R.id.etNIT);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        cbTerms = findViewById(R.id.cbTerms);
        btnRegistrar = findViewById(R.id.btnRegister);

        configurarFormatoNit();

        // Inicializar ViewModel
        organizacionViewModel = new ViewModelProvider(this)
                .get(OrganizacionViewModel.class);

        // Observa el resultado del registro (éxito/error)
        organizacionViewModel.getResultadoRegistro().observe(this, resultado -> {
            if (resultado == ResultadoRegistro.EXITO) {
                Toast.makeText(this, "Organización registrada exitosamente", Toast.LENGTH_SHORT).show();
                finish();
            } else if (resultado == ResultadoRegistro.CORREO_YA_EXISTE) {
                Toast.makeText(this, "Correo no disponible", Toast.LENGTH_SHORT).show();
            } else if (resultado == ResultadoRegistro.ERROR) {
                Toast.makeText(this, "Error al registrar organización", Toast.LENGTH_SHORT).show();
            }
        });


        // Acción del botón
        btnRegistrar.setOnClickListener(v -> {
            registrarOrganizacion();
        });
    }

    // Método para los guiones en el nit
    private void configurarFormatoNit() {
        etNIT.addTextChangedListener(new TextWatcher() {
            // Variable para evitar que el formateo cause un bucle infinito de cambios
            private boolean isFormatting;
            private int prevLength; // Guarda el tamaño anterior del texto

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Guardamos la longitud del texto antes de que el usuario cambie algo
                prevLength = s.length();
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Aquí no hacemos nada, solo es obligatorio implementar el método
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Si ya estamos formateando, no hacemos nada para evitar recursividad
                if (isFormatting) return;
                isFormatting = true; // Indicamos que estamos comenzando el formateo

                // Remueve cualquier carácter que no sea número (por ejemplo, si pegan texto)
                String digits = s.toString().replaceAll("\\D", "");

                // Usamos un StringBuilder para armar el NIT con guiones
                StringBuilder formatted = new StringBuilder();

                // Definimos los bloques del NIT: 4-6-3-1 dígitos
                int[] sections = {4, 6, 3, 1};
                int idx = 0; // Índice para recorrer los dígitos

                // Ciclo para agregar cada sección y su guion correspondiente
                for (int section : sections) {
                    if (digits.length() > idx) { // Si todavía hay números para esta sección
                        int end = Math.min(idx + section, digits.length()); // No nos pasamos del total de dígitos
                        formatted.append(digits.substring(idx, end)); // Agregamos ese bloque de números

                        // Si todavía hay más números y aún no llegamos al final del formato, agregamos un guion
                        if (end < digits.length() && formatted.length() < 17) {
                            formatted.append("-");
                        }
                        idx += section; // Avanzamos al siguiente bloque
                    }
                }

                // Si el texto final es diferente al que el usuario ve, lo actualizamos en el campo
                if (!s.toString().equals(formatted.toString())) {
                    etNIT.setText(formatted.toString());
                    // Movemos el cursor al final, para que sea fluido al escribir
                    etNIT.setSelection(formatted.length());
                }

                isFormatting = false; // Terminamos el formateo
            }
        });
    }

    private void registrarOrganizacion() {
        String correo = etCorreo.getText().toString().trim();
        String nit = etNIT.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();

        // Validar que no vaya vacio los campos de correo, nit, contraseña y confirmar contraseña
        if (correo.isEmpty() || nit.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!nit.matches("\\d{4}-\\d{6}-\\d{3}-\\d")) {
            Toast.makeText(this, "El NIT debe tener el formato 0000-000000-000-0", Toast.LENGTH_SHORT).show();
            return;
        }

        // En caso que el correo introducido no corresponda a la estructura de un correo
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            Toast.makeText(this, "Correo inválido", Toast.LENGTH_SHORT).show();
            return;
        }

        // Si las contraseñas no coinciden
        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show();
            return;
        }

        // Sino acepta los términos y condiciones
        if (!cbTerms.isChecked()) {
            Toast.makeText(this, "Debes aceptar los términos y condiciones", Toast.LENGTH_SHORT).show();
            return;
        }

        // Si pasa todo, crear objeto y registrar
        Organizacion org = new Organizacion(correo, nit, password);
        organizacionViewModel.registrarOrganizacion(org);
    }
}