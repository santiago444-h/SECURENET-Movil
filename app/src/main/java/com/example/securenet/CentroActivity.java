package com.example.securenet;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class CentroActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_centro);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.centro), (v, insets) -> {

                    Insets barras = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(barras.left, barras.top,
                            barras.right, barras.bottom);

                    return insets;
                });

        findViewById(R.id.btnDispositivos)
                .setOnClickListener(v ->
                        mostrarMensaje("Mis dispositivos",
                                "Dispositivo de demostración: Android"));

        findViewById(R.id.btnAlertas)
                .setOnClickListener(v ->
                        mostrarMensaje("Mis alertas",
                                "Inicio de sesión exitoso"));

        findViewById(R.id.btnLocalizacion)
                .setOnClickListener(v ->
                        mostrarMensaje("Localización",
                                "Funcionalidad en modo simulación"));

        findViewById(R.id.btnBloqueo)
                .setOnClickListener(v ->
                        confirmarAccion("Bloqueo remoto"));

        findViewById(R.id.btnBorrado)
                .setOnClickListener(v ->
                        confirmarAccion("Borrado remoto"));

        findViewById(R.id.btnCerrarSesion)
                .setOnClickListener(v -> cerrarSesion());
    }

    private void mostrarMensaje(String titulo, String mensaje) {

        new AlertDialog.Builder(this)
                .setTitle(titulo)
                .setMessage(mensaje)
                .setPositiveButton("Aceptar", null)
                .show();
    }

    private void confirmarAccion(String accion) {

        new AlertDialog.Builder(this)
                .setTitle(accion)
                .setMessage("¿Deseas simular esta acción?")
                .setPositiveButton("Confirmar", (dialog, which) ->

                        Toast.makeText(this,
                                accion + ": simulación exitosa",
                                Toast.LENGTH_SHORT).show())

                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void cerrarSesion() {

        Intent intent = new Intent(this, MainActivity.class);

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }
}