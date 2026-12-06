package utp.transformerds.alumno;

import utp.transformerds.ds.Resultado;
import utp.transformerds.ds.Solicitud;

public class PruebaAbb {

    public static void main(String[] args) {

        IndiceAbb arbol = new IndiceAbb();

        // Prueba 1: eliminar en un arbol vacio
        verificar(!arbol.eliminar(10),
                "Eliminar en arbol vacio");

        // Prueba 2: insertar una raiz
        verificar(arbol.insertar(resultado(10)),
                "Insertar raiz");

        // Prueba 3: eliminar la unica raiz
        verificar(arbol.eliminar(10),
                "Eliminar raiz unica");

        verificar(arbol.cantidad() == 0
                && arbol.altura() == 0,
                "Recuperar estado vacio");

        // Prueba 4: raiz con hijo izquierdo
        arbol.insertar(resultado(10));
        arbol.insertar(resultado(5));

        verificar(arbol.eliminar(10)
                && arbol.buscar(5) != null
                && arbol.cantidad() == 1,
                "Eliminar raiz con hijo izquierdo");

        arbol.eliminar(5);

        // Prueba 5: raiz con hijo derecho
        arbol.insertar(resultado(10));
        arbol.insertar(resultado(15));

        verificar(arbol.eliminar(10)
                && arbol.buscar(15) != null
                && arbol.cantidad() == 1,
                "Eliminar raiz con hijo derecho");

        arbol.eliminar(15);

        // Prueba 6: sucesor con hijo derecho
        long[] claves = {20, 10, 40, 30, 35, 50};

        for (long id : claves) {
            arbol.insertar(resultado(id));
        }

        verificar(arbol.eliminar(20)
                && arbol.buscar(20) == null
                && arbol.buscar(35) != null
                && arbol.cantidad() == 5,
                "Eliminar raiz conservando descendientes");

        // Prueba 7: eliminar todos los nodos
        for (Resultado r : arbol.enOrden()) {
            arbol.eliminar(r.id());
        }

        verificar(arbol.cantidad() == 0
                && arbol.altura() == 0
                && arbol.enOrden().length == 0,
                "Eliminar todos los nodos");

        System.out.println("Pruebas adicionales ABB aprobadas");
    }

    private static Resultado resultado(long id) {
        return new Resultado(
                new Solicitud(id, "Solicitud " + id),
                new String[]{"clima"},
                new double[]{1.0},
                new String[]{"clima"}
        );
    }

    private static void verificar(boolean condicion,
                                  String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }

        System.out.println("[OK] " + mensaje);
    }
}