package com.example.securenet;

import org.junit.Test;

import static org.junit.Assert.*;

public class ValidacionesTest {

    @Test
    public void camposVacios() {

        assertFalse(
                Validaciones.camposCompletos("", ""));
    }

    @Test
    public void camposDiligenciados() {

        assertTrue(
                Validaciones.camposCompletos(
                        "admin@securenet.com", "1234"));
    }

    @Test
    public void accesoCorrecto() {

        assertTrue(
                Validaciones.accesoDemo(
                        "admin@securenet.com", "1234"));
    }

    @Test
    public void accesoIncorrecto() {

        assertFalse(
                Validaciones.accesoDemo(
                        "admin@securenet.com", "incorrecta"));
    }

    @Test
    public void telefonoCorrecto() {

        assertTrue(
                Validaciones.telefonoValido("3001234567"));
    }

    @Test
    public void telefonoIncorrecto() {

        assertFalse(
                Validaciones.telefonoValido("12345"));
    }

    @Test
    public void contrasenaCorrecta() {

        assertTrue(
                Validaciones.contrasenaValida("Securenet123"));
    }

    @Test
    public void contrasenaCorta() {

        assertFalse(
                Validaciones.contrasenaValida("123"));
    }

    @Test
    public void contrasenasIguales() {

        assertTrue(
                Validaciones.contrasenasCoinciden(
                        "Securenet123", "Securenet123"));
    }

    @Test
    public void contrasenasDiferentes() {

        assertFalse(
                Validaciones.contrasenasCoinciden(
                        "Securenet123", "123456"));
    }
}