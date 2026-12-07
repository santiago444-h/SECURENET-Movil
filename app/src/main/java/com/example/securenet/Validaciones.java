package com.example.securenet;

public class Validaciones {

    public static boolean camposCompletos(String... campos) {
        for (String campo : campos) {
            if (campo == null || campo.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public static boolean telefonoValido(String telefono) {
        return telefono.matches("[0-9]{10}");
    }

    public static boolean contrasenaValida(String clave) {
        return clave.length() >= 6;
    }

    public static boolean contrasenasCoinciden(
            String clave, String confirmar) {
        return clave.equals(confirmar);
    }

    public static boolean accesoDemo(String correo, String clave) {
        return correo.equals("admin@securenet.com")
                && clave.equals("1234");
    }
}