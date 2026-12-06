package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;

/**
 * MATRIZ DE CONFUSIÓN
 * ===================
 * Tabla que resume el rendimiento del modelo comparando las etiquetas
 * reales con las que predijo. Permite ver dónde se equivoca el modelo.
 *
 * MODO SIMPLE (una clase por muestra):
 *   Tabla de N×N donde fila = clase real, columna = clase predicha.
 *   La diagonal principal son los aciertos; fuera de ella, los errores.
 *
 *   Ejemplo con 3 clases (alarm, music, weather):
 *              pred:alarm  pred:music  pred:weather
 *   real:alarm     [38]        [1]         [1]      ← 38 aciertos, 2 errores
 *   real:music      [0]       [46]         [2]
 *   real:weather    [1]        [2]        [45]
 *
 * MODO MULTIETIQUETA (varias clases posibles por muestra):
 *   Por cada clase se calcula una tabla binaria de 4 columnas:
 *   columna 0 = TN (true negative):  no era, no predijo  ✓
 *   columna 1 = FP (false positive): no era, pero predijo ✗
 *   columna 2 = FN (false negative): sí era, no predijo  ✗
 *   columna 3 = TP (true positive):  sí era, sí predijo  ✓
 *
 * El método copia() siempre devuelve una copia profunda para que
 * el llamador no pueda modificar los datos internos por accidente.
 */
public final class MatrizConfusion implements Estructuras.Matriz {

    // Tabla de conteos internos
    private final int[][] celdas;

    // true = modo multietiqueta, false = modo simple
    private final boolean multi;

    // Número de clases del modelo
    private final int clases;

    public MatrizConfusion(int clases, boolean multi) {
        this.clases = clases;
        this.multi = multi;
        // Modo simple: tabla cuadrada N×N
        // Modo multietiqueta: N filas × 4 columnas (TN, FP, FN, TP)
        this.celdas = new int[clases][multi ? 4 : clases];
    }

    /**
     * Registra una predicción sumando 1 en la celda correspondiente.
     *
     * @param reales    índices de las clases verdaderas de esta muestra
     * @param predichas índices de las clases que predijo el modelo
     */
    public void registrar(int[] reales, int[] predichas) {
        if (!multi) {
            // Modo simple: incrementar la celda [real][predicha]
            celdas[reales[0]][predichas[0]]++;
            return;
        }

        // Modo multietiqueta: para cada clase calcular TN/FP/FN/TP
        for (int k = 0; k < clases; k++) {
            boolean esReal    = contiene(reales, k);
            boolean esPredicha = contiene(predichas, k);

            if (esReal && esPredicha) {
                celdas[k][3]++; // TP: era de esa clase y el modelo acertó
            } else if (!esReal && esPredicha) {
                celdas[k][1]++; // FP: no era de esa clase pero el modelo dijo que sí
            } else if (esReal && !esPredicha) {
                celdas[k][2]++; // FN: era de esa clase pero el modelo no lo detectó
            } else {
                celdas[k][0]++; // TN: no era de esa clase y el modelo tampoco lo predijo
            }
        }
    }

    // Verifica si un valor está dentro de un arreglo (búsqueda lineal)
    private static boolean contiene(int[] arreglo, int valor) {
        for (int v : arreglo) {
            if (v == valor) return true;
        }
        return false;
    }

    /**
     * Devuelve una COPIA PROFUNDA de la matriz de conteos.
     * Profunda significa que modificar el arreglo devuelto no altera
     * los datos internos de esta clase.
     */
    public int[][] copia() {
        int[][] resultado = new int[celdas.length][];
        for (int i = 0; i < celdas.length; i++) {
            resultado[i] = celdas[i].clone(); // clone() copia cada fila
        }
        return resultado;
    }
}
