package dev.headswap.config;

/** Contenido de config/headswap.json (solo afecta a TU cabeza). */
public final class HeadSwapConfig {

    /**
     * Skin que se usa como tu cabeza: link de NameMC, URL de un PNG, file:nombre.png, nick, UUID o hash de textura.
     * Vacio = se muestra tu cabeza original.
     */
    public String source = "";

    /** Oculta tu cabeza de equipamiento. */
    public boolean hide = false;
}
