package com.clinica.config;

/** Utilidad para normalizar roles al formato de Spring Security (ROLE_XXX). */
public final class Roles {

    private Roles() {}

    public static String normalizar(String rol) {
        if (rol == null) return null;
        String r = rol.trim().toUpperCase();
        if (r.isEmpty()) return r;
        return r.startsWith("ROLE_") ? r : "ROLE_" + r;
    }

    public static boolean esRolValido(String rol) {
        String r = normalizar(rol);
        return "ROLE_ADMIN".equals(r) || "ROLE_RECEPCIONISTA".equals(r) || "ROLE_MEDICO".equals(r);
    }
}
