package com.literalura.enums;

public enum Idioma {
    PORTUGUES("pt"),
    INGLES("en"),
    ESPANHOL("es"),
    FRANCES("fr"),
    OUTROS("");

    private String codigoApi;

    Idioma(String codigoApi) {
        this.codigoApi = codigoApi;
    }

    public String getCodigoApi() {
        return codigoApi;
    }

     public static Idioma fromString(String text) {
        for (Idioma idioma : Idioma.values()) {
            if (idioma.codigoApi.equalsIgnoreCase(text)) {
                return idioma;
            }
        }

        return OUTROS;
    }
}