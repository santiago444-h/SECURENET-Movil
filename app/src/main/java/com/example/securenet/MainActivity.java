package com.example.securenet;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.graphics.Insets;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText correo;
    private EditText contrasena;
    private Button btnIngresar;
    private TextView btnRegistro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets barras = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    int margen = (int) (30 *
                            getResources().getDisplayMetrics().density);

                    v.setPadding(
                            barras.left + margen,
                            barras.top + margen,
                            barras.right + margen,
                            barras.bottom + margen);

                    return insets;
                });

        correo = findViewById(R.id.correo);
        contrasena = findViewById(R.id.contrasena);
        btnIngresar = findViewById(R.id.btnIngresar);
        btnRegistro = findViewById(R.id.btnRegistro);

        btnIngresar.setOnClickListener(v -> iniciarSesion());

        btnRegistro.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    RegistroActivity.class);

            startActivity(intent);
        });
    }

    private void iniciarSesion() {

        String email = correo.getText().toString()
                .trim().toLowerCase(Locale.ROOT);

        String clave = contrasena.getText().toString();

        if (!Validaciones.camposCompletos(email, clave)) {

            mensaje("Completa todos los campos");
            return;
        }

        // Cuenta de demostracion
        if (Validaciones.accesoDemo(email, clave)) {

            abrirCentro();
            return;
        }

        btnIngresar.setEnabled(false);
        btnRegistro.setEnabled(false);

        // Verificar usuarios registrados localmente
        new Thread(() -> {

            boolean acceso =
                    RegistroActivity.verificarCredenciales(
                            MainActivity.this,
                            email,
                            clave);

            runOnUiThread(() -> {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                btnIngresar.setEnabled(true);
                btnRegistro.setEnabled(true);

                if (acceso) {

                    abrirCentro();

                } else {

                    mensaje("Correo o contraseña incorrectos");
                }
            });

        }).start();
    }

    private void abrirCentro() {

        mensaje("Bienvenido a SECURENET");

        Intent intent = new Intent(
                MainActivity.this,
                CentroActivity.class);

        startActivity(intent);
        finish();
    }

    private void mensaje(String texto) {

        Toast.makeText(this,
                texto,
                Toast.LENGTH_SHORT).show();
    }
}