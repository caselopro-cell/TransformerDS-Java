package utp.transformerds.alumno;

import utp.transformerds.ds.Resultado;
import utp.transformerds.ds.Solicitud;

public class PruebaAvl {

    public static void main(String[] args) {

        // Comprobar las cuatro rotaciones
        probarRotacion("LL", 30, 20, 10);
        probarRotacion("RR", 10, 20, 30);
        probarRotacion("LR", 30, 10, 20);
        probarRotacion("RL", 10, 30, 20);

        IndiceAvl arbol = new IndiceAvl();

        // Comprobar estado inicial
        verificar(arbol.altura() == 0
                && arbol.cantidad() == 0,
                "Estado inicial vacio");

        // Insertar nodos
        long[] claves = {30, 20, 40, 10, 25};

        for (long id : claves) {
            arbol.insertar(resultado(id));
        }

        // Comprobar duplicados
        verificar(!arbol.insertar(resultado(20))
                && arbol.cantidad() == 5,
                "Rechazar claves duplicadas");

        // Comprobar busqueda
        verificar(arbol.buscar(25) != null
                && arbol.buscar(99) == null,
                "Buscar claves existentes e inexistentes");

        // Eliminar y provocar rebalanceo
        verificar(arbol.eliminar(40)
                && arbol.buscar(40) == null
                && arbol.cantidad() == 4
                && arbol.altura() == 3
                && ordenCorrecto(arbol, 10, 20, 25, 30),
                "Eliminar nodo y conservar orden y altura");

        // Eliminar nodo con dos hijos
        verificar(arbol.eliminar(20)
                && arbol.buscar(20) == null
                && arbol.cantidad() == 3
                && arbol.altura() == 2
                && ordenCorrecto(arbol, 10, 25, 30),
                "Eliminar nodo con dos hijos");

        // Eliminar clave inexistente
        verificar(!arbol.eliminar(99)
                && arbol.cantidad() == 3,
                "Eliminar clave inexistente");

        // Eliminar todos los nodos
        for (Resultado r : arbol.enOrden()) {
            arbol.eliminar(r.id());
        }

        verificar(arbol.cantidad() == 0
                && arbol.altura() == 0
                && arbol.enOrden().length == 0,
                "Recuperar estado vacio");

        System.out.println(
                "Pruebas adicionales AVL aprobadas");
    }

    private static void probarRotacion(
            String nombre, long a, long b, long c) {

        IndiceAvl arbol = new IndiceAvl();

        arbol.insertar(resultado(a));
        arbol.insertar(resultado(b));
        arbol.insertar(resultado(c));

        verificar(arbol.altura() == 2
                && arbol.cantidad() == 3
                && ordenCorrecto(arbol, 10, 20, 30),
                "Rotacion " + nombre);
    }

    private static boolean ordenCorrecto(
            IndiceAvl arbol, long... esperado) {

        Resultado[] datos = arbol.enOrden();

        if (datos.length != esperado.length) {
            return false;
        }

        for (int i = 0; i < datos.length; i++) {
            if (datos[i].id() != esperado[i]) {
                return false;
            }
        }

        return true;
    }

    private static Resultado resultado(long id) {
        return new Resultado(
                new Solicitud(id, "Solicitud " + id),
                new String[]{"clima"},
                new double[]{1.0},
                new String[]{"clima"}
        );
    }

    private static void verificar(
            boolean condicion, String mensaje) {

        if (!condicion) {
            throw new AssertionError(mensaje);
        }

        System.out.println("[OK] " + mensaje);
    }
}