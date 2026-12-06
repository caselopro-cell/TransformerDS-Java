package utp.transformerds.alumno;

import utp.transformerds.ds.Resultado;
import utp.transformerds.ds.Solicitud;

public class ComparacionArboles {

    public static void main(String[] args) {

        int[] tamanos = {10, 100, 1000};

        System.out.println("COMPARACION ABB VS AVL");
        System.out.println("==============================");

        for (int n : tamanos) {
            comparar(n);
        }

        System.out.println("Comparacion completada");
    }

    private static void comparar(int n) {

        IndiceAbb abb = new IndiceAbb();
        IndiceAvl avl = new IndiceAvl();

        // Insertar las mismas claves ascendentes
        for (int i = 1; i <= n; i++) {

            Resultado r = resultado(i);

            abb.insertar(r);
            avl.insertar(r);
        }

        // Obtener alturas
        int alturaAbb = abb.altura();
        int alturaAvl = avl.altura();

        // Calcular reduccion porcentual
        double reduccion =
                (1.0 - (double) alturaAvl / alturaAbb)
                * 100;

        // Verificar cantidad de nodos
        verificar(abb.cantidad() == n
                && avl.cantidad() == n,
                "Cantidad incorrecta");

        // Verificar recorrido inorden
        Resultado[] datosAbb = abb.enOrden();
        Resultado[] datosAvl = avl.enOrden();

        verificar(datosAbb.length == n
                && datosAvl.length == n,
                "Longitud incorrecta");

        for (int i = 0; i < n; i++) {
            verificar(datosAbb[i].id() == i + 1
                    && datosAvl[i].id() == i + 1,
                    "Recorrido incorrecto");
        }

        // Verificar busqueda
        verificar(abb.buscar(n) != null
                && avl.buscar(n) != null,
                "Error de busqueda");

        verificar(alturaAvl < alturaAbb,
                "El AVL no redujo la altura");

        // Mostrar resultados
        System.out.println("\nCantidad: " + n);
        System.out.println("Altura ABB: " + alturaAbb);
        System.out.println("Altura AVL: " + alturaAvl);

        System.out.printf(
                "Reduccion de altura: %.2f%%%n",
                reduccion);

        System.out.println("[OK] Recorridos identicos");
        System.out.println("[OK] Busqueda correcta");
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
    }
}