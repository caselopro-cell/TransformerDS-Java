package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Resultado;

/**
 * ÍNDICE ABB — ÁRBOL BINARIO DE BÚSQUEDA
 * ========================================
 * Organiza los resultados por ID numérico en un árbol binario donde:
 *   - Los nodos con ID menor quedan a la IZQUIERDA
 *   - Los nodos con ID mayor quedan a la DERECHA
 *
 * Esto permite buscar cualquier resultado en O(log n) en promedio,
 * sin recorrer todos los elementos como haría una lista.
 *
 * Ejemplo con IDs insertados en orden 4, 2, 6, 1, 3:
 *
 *          4
 *        /   \
 *       2     6
 *      / \
 *     1   3
 *
 * El recorrido INORDEN (izq → raíz → der) da los IDs en orden ascendente.
 *
 * ADVERTENCIA: si se insertan IDs ya ordenados (1,2,3,4...) el árbol degenera
 * en una lista y pierde su ventaja. Para eso existe el AVL (ver IndiceAvl).
 *
 * Operaciones y su complejidad (n = cantidad de nodos):
 *   - insertar  : O(altura) ≈ O(log n) promedio, O(n) peor caso
 *   - buscar    : O(altura)
 *   - eliminar  : O(altura)
 *   - enOrden   : O(n) recorre todo el árbol
 *   - altura    : O(n) cuenta niveles recursivamente
 */
public final class IndiceAbb implements Estructuras.Indice {

    // ── Nodo interno ──────────────────────────────────────────────────────
    private static final class Nodo {
        Resultado resultado; // dato almacenado
        Nodo izq;            // subárbol izquierdo (IDs menores)
        Nodo der;            // subárbol derecho (IDs mayores)

        Nodo(Resultado resultado) {
            this.resultado = resultado;
        }
    }

    // Raíz del árbol (null si está vacío)
    private Nodo raiz;

    // Cantidad de nodos en el árbol
    private int cantidad;

    /**
     * Inserta un resultado en el lugar correcto del árbol según su ID.
     * Si el ID ya existe, NO lo reemplaza (conserva el original).
     * Retorna true si se insertó, false si el ID ya existía.
     */
    public boolean insertar(Resultado resultado) {
        if (raiz == null) {
            raiz = new Nodo(resultado);
            cantidad++;
            return true;
        }
        return insertar(raiz, resultado);
    }

    // Versión recursiva: baja por el árbol comparando IDs hasta encontrar
    // un hueco (null) donde insertar el nuevo nodo.
    private boolean insertar(Nodo nodo, Resultado resultado) {
        long clave = resultado.id();
        if (clave < nodo.resultado.id()) {
            // El nuevo ID es menor: ir a la izquierda
            if (nodo.izq == null) {
                nodo.izq = new Nodo(resultado);
                cantidad++;
                return true;
            }
            return insertar(nodo.izq, resultado);
        } else if (clave > nodo.resultado.id()) {
            // El nuevo ID es mayor: ir a la derecha
            if (nodo.der == null) {
                nodo.der = new Nodo(resultado);
                cantidad++;
                return true;
            }
            return insertar(nodo.der, resultado);
        }
        // ID igual: duplicado, no se inserta
        return false;
    }

    /**
     * Busca un resultado por ID recorriendo el árbol.
     * En cada nodo decide si ir a izquierda, derecha, o si ya lo encontró.
     * Retorna null si el ID no existe.
     */
    public Resultado buscar(long id) {
        Nodo n = raiz;
        while (n != null) {
            if (id < n.resultado.id()) {
                n = n.izq; // buscar en la mitad izquierda
            } else if (id > n.resultado.id()) {
                n = n.der; // buscar en la mitad derecha
            } else {
                return n.resultado; // encontrado
            }
        }
        return null;
    }

    /**
     * Elimina el nodo con el ID dado. Hay 3 casos:
     *   1. El nodo no tiene hijos (hoja): se elimina directamente.
     *   2. El nodo tiene un solo hijo: ese hijo sube a su lugar.
     *   3. El nodo tiene dos hijos: se reemplaza con el sucesor inorden
     *      (el menor del subárbol derecho) y se elimina ese sucesor.
     */
    public boolean eliminar(long id) {
        int antes = cantidad;
        raiz = eliminar(raiz, id);
        return cantidad < antes;
    }

    private Nodo eliminar(Nodo nodo, long id) {
        if (nodo == null) {
            return null; // ID no encontrado
        }
        if (id < nodo.resultado.id()) {
            nodo.izq = eliminar(nodo.izq, id);
        } else if (id > nodo.resultado.id()) {
            nodo.der = eliminar(nodo.der, id);
        } else {
            // Nodo encontrado
            cantidad--;
            if (nodo.izq == null) return nodo.der; // caso 1 y 2 (sin hijo izq)
            if (nodo.der == null) return nodo.izq; // caso 2 (sin hijo der)

            // Caso 3: dos hijos → buscar sucesor inorden (mínimo del lado derecho)
            Nodo sucesor = minimo(nodo.der);
            nodo.resultado = sucesor.resultado; // copiar el dato del sucesor
            // Eliminar el sucesor del subárbol derecho
            // (compensamos el decremento que ya hicimos arriba)
            cantidad++;
            nodo.der = eliminar(nodo.der, sucesor.resultado.id());
        }
        return nodo;
    }

    // Desciende siempre a la izquierda hasta encontrar el nodo más pequeño
    private Nodo minimo(Nodo nodo) {
        while (nodo.izq != null) {
            nodo = nodo.izq;
        }
        return nodo;
    }

    /**
     * Devuelve todos los resultados ordenados de menor a mayor ID.
     * Usa el recorrido INORDEN: izquierda → raíz → derecha.
     */
    public Resultado[] enOrden() {
        Resultado[] resultado = new Resultado[cantidad];
        int[] indice = {0};
        inorden(raiz, resultado, indice);
        return resultado;
    }

    private void inorden(Nodo nodo, Resultado[] arreglo, int[] indice) {
        if (nodo == null) return;
        inorden(nodo.izq, arreglo, indice);   // primero todos los menores
        arreglo[indice[0]++] = nodo.resultado; // luego este nodo
        inorden(nodo.der, arreglo, indice);    // luego todos los mayores
    }

    /**
     * Retorna la cantidad de resultados en el árbol.
     */
    public int cantidad() {
        return cantidad;
    }

    /**
     * Retorna la altura del árbol (cantidad de niveles).
     * Un árbol vacío tiene altura 0. Un árbol con solo la raíz tiene altura 1.
     */
    public int altura() {
        return altura(raiz);
    }

    private int altura(Nodo nodo) {
        if (nodo == null) return 0;
        // La altura es 1 (este nodo) + la mayor altura entre sus dos ramas
        return 1 + Math.max(altura(nodo.izq), altura(nodo.der));
    }
}
