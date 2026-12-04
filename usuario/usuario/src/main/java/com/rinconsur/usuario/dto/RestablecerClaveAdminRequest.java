package com.rinconsur.usuario.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Clave nueva que el Administrador asigna a otro usuario (no pide la clave actual)")
public record RestablecerClaveAdminRequest(

        @Schema(description = "Clave nueva: mínimo 8 caracteres con mayúscula, minúscula y un símbolo (@#$%^&+=!._-)",
                example = "Nueva2026.", requiredMode = Schema.RequiredMode.REQUIRED)
        String nueva) {
}
