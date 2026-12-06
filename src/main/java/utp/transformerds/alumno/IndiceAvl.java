package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Resultado;

/**
 * ÍNDICE AVL — ÁRBOL BINARIO AUTO-BALANCEADO
 * ===========================================
 * Extiende la idea del ABB pero garantiza que el árbol SIEMPRE esté
 * balanceado: la diferencia de altura entre el subárbol izquierdo y el
 * derecho de cualquier nodo nunca supera 1.
 *
 * Esto evita el peor caso del ABB (árbol degenerado en lista) y garantiza
 * que buscar, insertar y eliminar sean siempre O(log n).
 *
 * Cuando una inserción o eliminación rompe el balance, se aplica una
 * ROTACIÓN para restaurarlo. Hay 4 casos posibles:
 *
 *   LL (izq-izq):  rotación simple a la derecha
 *   RR (der-der):  rotación simple a la izquierda
 *   LR (izq-der):  rotar hijo izq a la izquierda, luego rotar raíz a la derecha
 *   RL (der-izq):  rotar hijo der a la derecha, luego rotar raíz a la izquierda
 *
 * Ejemplo de rotación LL (insertar 1 en árbol 3→2):
 *
 *     3            2
 *    /    →       / \
 *   2            1   3
 *  /
 * 1
 *
 * Operaciones y su complejidad (siempre, no solo en promedio):
 *   - insertar  : O(log n)
 *   - buscar    : O(log n)
 *   - eliminar  : O(log n)
 *   - enOrden   : O(n)
 *   - altura    : O(1) cada nodo guarda su altura
 */
public final class IndiceAvl implements Estructuras.Indice {

    // ── Nodo interno ──────────────────────────────────────────────────────
    private static final class Nodo {
        Resultado resultado; // dato almacenado
        Nodo izq;            // subárbol izquierdo
        Nodo der;            // subárbol derecho
        int altura;          // altura de este nodo (hoja = 1)

        Nodo(Resultado resultado) {
            this.resultado = resultado;
            this.altura = 1;
        }
    }

    // Raíz del árbol
    private Nodo raiz;

    // Cantidad de nodos
    private int cantidad;

    // ── Utilidades de altura y balance ────────────────────────────────────

    // Altura de un nodo (0 si es null, para no necesitar null-checks en todos lados)
    private static int altura(Nodo n) {
        return n == null ? 0 : n.altura;
    }

    // Recalcula la altura de un nodo a partir de sus hijos
    private static void actualizarAltura(Nodo n) {
        n.altura = 1 + Math.max(altura(n.izq), altura(n.der));
    }

    // Factor de balance: positivo = más pesado a la izquierda, negativo = derecha
    private static int balance(Nodo n) {
        return n == null ? 0 : altura(n.izq) - altura(n.der);
    }

    // ── Rotaciones ────────────────────────────────────────────────────────

    /**
     * Rotación a la DERECHA: el hijo izquierdo sube a ser la nueva raíz.
     * Se usa cuando el subárbol izquierdo es demasiado alto.
     *
     *     y              x
     *    / \            / \
     *   x   T3   →    T1   y
     *  / \                / \
     * T1  T2            T2   T3
     */
    private static Nodo rotarDerecha(Nodo y) {
        Nodo x = y.izq;
        Nodo T2 = x.der;
        x.der = y;   // y baja a ser hijo derecho de x
        y.izq = T2;  // T2 (el subárbol del medio) se reubica
        actualizarAltura(y); // y primero porque ahora está debajo
        actualizarAltura(x);
        return x;    // x es la nueva raíz de este subárbol
    }

    /**
     * Rotación a la IZQUIERDA: el hijo derecho sube a ser la nueva raíz.
     * Se usa cuando el subárbol derecho es demasiado alto.
     *
     *   x                y
     *  / \              / \
     * T1   y    →      x   T3
     *     / \         / \
     *    T2  T3      T1  T2
     */
    private static Nodo rotarIzquierda(Nodo x) {
        Nodo y = x.der;
        Nodo T2 = y.izq;
        y.izq = x;   // x baja a ser hijo izquierdo de y
        x.der = T2;  // T2 se reubica
        actualizarAltura(x);
        actualizarAltura(y);
        return y;    // y es la nueva raíz
    }

    /**
     * Revisa el balance del nodo y aplica la rotación necesaria.
     * Se llama después de cada inserción o eliminación, al subir por la recursión.
     */
    private static Nodo balancear(Nodo n) {
        actualizarAltura(n);
        int b = balance(n);

        // Caso LL: pesado a la izquierda, hijo izq también pesa a la izquierda
        if (b > 1 && balance(n.izq) >= 0) {
            return rotarDerecha(n);
        }
        // Caso LR: pesado a la izquierda, hijo izq pesa a la derecha
        if (b > 1 && balance(n.izq) < 0) {
            n.izq = rotarIzquierda(n.izq); // primero rotar el hijo
            return rotarDerecha(n);
        }
        // Caso RR: pesado a la derecha, hijo der también pesa a la derecha
        if (b < -1 && balance(n.der) <= 0) {
            return rotarIzquierda(n);
        }
        // Caso RL: pesado a la derecha, hijo der pesa a la izquierda
        if (b < -1 && balance(n.der) > 0) {
            n.der = rotarDerecha(n.der); // primero rotar el hijo
            return rotarIzquierda(n);
        }
        return n; // ya estaba balanceado
    }

    // ── Operaciones públicas ──────────────────────────────────────────────

    /**
     * Inserta un resultado y rebalancea el árbol si es necesario.
     * Retorna true si se insertó, false si el ID ya existía.
     */
    public boolean insertar(Resultado resultado) {
        int antes = cantidad;
        raiz = insertar(raiz, resultado);
        return cantidad > antes;
    }

    private Nodo insertar(Nodo nodo, Resultado resultado) {
        // Paso 1: inserción normal de ABB
        if (nodo == null) {
            cantidad++;
            return new Nodo(resultado);
        }
        long clave = resultado.id();
        if (clave < nodo.resultado.id()) {
            nodo.izq = insertar(nodo.izq, resultado);
        } else if (clave > nodo.resultado.id()) {
            nodo.der = insertar(nodo.der, resultado);
        } else {
            return nodo; // duplicado: no insertar
        }
        // Paso 2: al subir por la recursión, rebalancear si hizo falta
        return balancear(nodo);
    }

    /**
     * Busca un resultado por ID. Igual que el ABB, O(log n) garantizado.
     */
    public Resultado buscar(long id) {
        Nodo n = raiz;
        while (n != null) {
            if (id < n.resultado.id()) {
                n = n.izq;
            } else if (id > n.resultado.id()) {
                n = n.der;
            } else {
                return n.resultado;
            }
        }
        return null;
    }

    /**
     * Elimina el nodo con el ID dado y rebalancea el árbol.
     * Misma lógica de 3 casos que el ABB, más rebalanceo al subir.
     */
    public boolean eliminar(long id) {
        int antes = cantidad;
        raiz = eliminar(raiz, id);
        return cantidad < antes;
    }

    private Nodo eliminar(Nodo nodo, long id) {
        if (nodo == null) return null;

        if (id < nodo.resultado.id()) {
            nodo.izq = eliminar(nodo.izq, id);
        } else if (id > nodo.resultado.id()) {
            nodo.der = eliminar(nodo.der, id);
        } else {
            // Nodo encontrado
            cantidad--;
            if (nodo.izq == null) return nodo.der;
            if (nodo.der == null) return nodo.izq;

            // Dos hijos: reemplazar con el sucesor inorden
            Nodo sucesor = minimo(nodo.der);
            nodo.resultado = sucesor.resultado;
            cantidad++; // compensar el decremento que ya hicimos
            nodo.der = eliminar(nodo.der, sucesor.resultado.id());
        }
        if (nodo == null) return null;
        // Rebalancear al subir
        return balancear(nodo);
    }

    private Nodo minimo(Nodo nodo) {
        while (nodo.izq != null) nodo = nodo.izq;
        return nodo;
    }

    /**
     * Devuelve todos los resultados ordenados por ID (recorrido inorden).
     */
    public Resultado[] enOrden() {
        Resultado[] resultado = new Resultado[cantidad];
        int[] indice = {0};
        inorden(raiz, resultado, indice);
        return resultado;
    }

    private void inorden(Nodo nodo, Resultado[] arreglo, int[] indice) {
        if (nodo == null) return;
        inorden(nodo.izq, arreglo, indice);
        arreglo[indice[0]++] = nodo.resultado;
        inorden(nodo.der, arreglo, indice);
    }

    public int cantidad() { return cantidad; }

    /**
     * Retorna la altura actual del árbol.
       * La altura del AVL es O(log n) gracias al balanceo.
       * Consultar la altura almacenada tiene costo O(1).
       */
    public int altura() { return altura(raiz); }
}
