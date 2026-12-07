package com.example.securenet;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Base64;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Locale;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class RegistroActivity extends AppCompatActivity {

    private EditText nombre;
    private EditText correo;
    private EditText telefono;
    private EditText contrasena;
    private EditText confirmar;
    private Button btnRegistrar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_registro);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.registro), (v, insets) -> {

                    Insets barras = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            barras.left,
                            barras.top,
                            barras.right,
                            barras.bottom);

                    return insets;
                });

        nombre = findViewById(R.id.nombreRegistro);
        correo = findViewById(R.id.correoRegistro);
        telefono = findViewById(R.id.telefonoRegistro);
        contrasena = findViewById(R.id.contrasenaRegistro);
        confirmar = findViewById(R.id.confirmarContrasena);
        btnRegistrar = findViewById(R.id.btnRegistrar);

        btnRegistrar.setOnClickListener(v -> registrar());

        findViewById(R.id.btnVolver)
                .setOnClickListener(v -> finish());
    }

    private void registrar() {

        String nom = nombre.getText().toString().trim();

        String email = correo.getText().toString()
                .trim().toLowerCase(Locale.ROOT);

        String tel = telefono.getText().toString().trim();
        String clave = contrasena.getText().toString();
        String conf = confirmar.getText().toString();

        // Validar campos vacios
        if (!Validaciones.camposCompletos(
                nom, email, tel, clave, conf)) {

            mensaje("Completa todos los campos");
            return;
        }

        // Validar correo
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

            mensaje("Ingresa un correo válido");
            return;
        }

        // Validar telefono
        if (!Validaciones.telefonoValido(tel)) {

            mensaje("El teléfono debe tener 10 dígitos");
            return;
        }

        // Validar longitud de contraseña
        if (!Validaciones.contrasenaValida(clave)) {

            mensaje("La contraseña debe tener mínimo 6 caracteres");
            return;
        }

        // Validar confirmacion
        if (!Validaciones.contrasenasCoinciden(clave, conf)) {

            mensaje("Las contraseñas no coinciden");
            return;
        }

        SharedPreferences datos = getSharedPreferences(
                "UsuariosSECURENET", MODE_PRIVATE);

        // Validar usuarios duplicados
        if (datos.contains("hash_" + email)
                || email.equals("admin@securenet.com")) {

            mensaje("Este correo ya está registrado");
            return;
        }

        btnRegistrar.setEnabled(false);

        new Thread(() -> {

            boolean guardado;

            try {

                byte[] salt = new byte[16];
                new SecureRandom().nextBytes(salt);

                byte[] hash = generarHash(clave, salt);

                guardado = datos.edit()

                        .putString("nombre_" + email, nom)

                        .putString("telefono_" + email, tel)

                        .putString("salt_" + email,
                                Base64.encodeToString(
                                        salt, Base64.NO_WRAP))

                        .putString("hash_" + email,
                                Base64.encodeToString(
                                        hash, Base64.NO_WRAP))

                        .commit();

            } catch (Exception e) {

                guardado = false;
            }

            final boolean resultado = guardado;

            runOnUiThread(() -> {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                btnRegistrar.setEnabled(true);

                if (resultado) {

                    mensaje("Usuario registrado correctamente");
                    finish();

                } else {

                    mensaje("No se pudo registrar el usuario");
                }
            });

        }).start();
    }

    private static byte[] generarHash(
            String clave, byte[] salt) throws Exception {

        PBEKeySpec spec = new PBEKeySpec(
                clave.toCharArray(),
                salt,
                600000,
                256);

        try {

            return SecretKeyFactory
                    .getInstance("PBKDF2WithHmacSHA1")
                    .generateSecret(spec)
                    .getEncoded();

        } finally {

            spec.clearPassword();
        }
    }

    public static boolean verificarCredenciales(
            Context contexto, String email, String clave) {

        email = email.trim().toLowerCase(Locale.ROOT);

        SharedPreferences datos = contexto.getSharedPreferences(
                "UsuariosSECURENET", Context.MODE_PRIVATE);

        try {

            String saltGuardado = datos.getString(
                    "salt_" + email, null);

            String hashGuardado = datos.getString(
                    "hash_" + email, null);

            if (saltGuardado == null || hashGuardado == null) {
                return false;
            }

            byte[] salt = Base64.decode(
                    saltGuardado, Base64.NO_WRAP);

            byte[] hash = Base64.decode(
                    hashGuardado, Base64.NO_WRAP);

            return MessageDigest.isEqual(
                    hash, generarHash(clave, salt));

        } catch (Exception e) {

            return false;
        }
    }

    private void mensaje(String texto) {

        Toast.makeText(this,
                texto,
                Toast.LENGTH_SHORT).show();
    }
}