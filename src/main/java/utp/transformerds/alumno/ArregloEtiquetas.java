package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;

/**
 * ARREGLO DE ETIQUETAS — CODIFICADOR DE CLASES
 * =============================================
 * Traduce nombres de clases (Strings) a sus índices numéricos (int[]).
 *
 * El modelo Transformer trabaja internamente con números, no con texto.
 * Este componente hace la traducción: dado un arreglo de nombres de clases
 * y un arreglo de etiquetas a codificar, devuelve los índices correspondientes.
 *
 * Ejemplo:
 *   clases    = ["alarm_set", "play_music", "weather_query"]
 *   etiquetas = ["weather_query", "alarm_set"]
 *   resultado = [2, 0]   ← índices de cada etiqueta dentro de clases
 *
 * Reglas que se validan:
 *   - Cada etiqueta debe existir en el arreglo de clases.
 *   - No se permite que una misma etiqueta aparezca dos veces.
 *
 * Algoritmo: búsqueda lineal O(n*m) donde n = etiquetas y m = clases.
 * Es sencillo y suficiente para la cantidad de clases que maneja el modelo.
 */
public final class ArregloEtiquetas implements Estructuras.Etiquetas {

    /**
     * Codifica cada etiqueta del arreglo a su índice en clases.
     *
     * @param clases    arreglo con todos los nombres de clase posibles
     * @param etiquetas arreglo con las etiquetas que se quieren codificar
     * @return arreglo de índices con la misma longitud que etiquetas
     * @throws IllegalArgumentException si una etiqueta no existe en clases
     *                                  o si una etiqueta se repite
     */
    public int[] codificar(String[] clases, String[] etiquetas) {
        int[] resultado = new int[etiquetas.length];

        for (int i = 0; i < etiquetas.length; i++) {

            // Buscar linealmente el índice de esta etiqueta en clases
            int indice = -1;
            for (int j = 0; j < clases.length; j++) {
                if (clases[j].equals(etiquetas[i])) {
                    indice = j;
                    break; // encontrado, no hace falta seguir
                }
            }

            // Si no se encontró en clases, la etiqueta es inválida
            if (indice == -1) {
                throw new IllegalArgumentException(
                    "Etiqueta desconocida o repetida: " + etiquetas[i]);
            }

            // Verificar que esta etiqueta no haya aparecido antes en el arreglo
            for (int k = 0; k < i; k++) {
                if (etiquetas[k].equals(etiquetas[i])) {
                    throw new IllegalArgumentException(
                        "Etiqueta desconocida o repetida: " + etiquetas[i]);
                }
            }

            resultado[i] = indice;
        }

        return resultado;
    }
}
