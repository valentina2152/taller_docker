package co.cue.cafeteria.producto;

import java.util.List;

public record ResumenInventario(int productos, int unidades, long valorInventario, int agotados) {

    public static ResumenInventario de(List<Producto> lista) {
        int unidades = 0;
        long valor = 0;
        int agotados = 0;
        for (Producto producto : lista) {
            unidades += producto.getStock();
            valor += (long) producto.getPrecio() * producto.getStock();
            if (producto.getStock() == 0) {
                agotados++;
            }
        }
        return new ResumenInventario(lista.size(), unidades, valor, agotados);
    }
}
