package co.cue.cafeteria.producto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** Cuerpo de POST /api/productos. Las anotaciones las revisa @Valid antes de entrar al controlador. */
public record NuevoProducto(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 60, message = "El nombre admite mÃ¡ximo 60 caracteres")
        String nombre,

        @NotNull(message = "La categor\u00EDa es obligatoria")
        Categoria categoria,

        @NotNull(message = "El precio es obligatorio")
        @Positive(message = "El precio debe ser mayor que cero")
        Integer precio,

        @NotNull(message = "El stock es obligatorio")
        @PositiveOrZero(message = "El stock no puede ser negativo")
        Integer stock) {
}
