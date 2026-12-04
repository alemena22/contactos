package mx.edu.utez.contactos.model.structures;

import mx.edu.utez.contactos.model.Contacto;
import mx.edu.utez.contactos.model.structures.nodos.NodoDoble;

import java.text.Normalizer;

public class BusquedaBinaria {
    private static String clave(Contacto c) {
        return normalizar(c.getApellidoPaterno() + " " + c.getNombre());
    }

    private static String normalizar(String texto) {
        return Normalizer.normalize(texto.trim().toLowerCase(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
    }

    public static Contacto[] aArregloOrdenado(ListaDoble lista) {
        int total = 0;
        for (NodoDoble n = lista.getInicio(); n != null; n = n.siguiente) total++;

        Contacto[] arr = new Contacto[total];
        int i = 0;
        for (NodoDoble n = lista.getInicio(); n != null; n = n.siguiente) {
            arr[i] = n.dato;
            i++;
        }

        mergeSort(arr);
        return arr;
    }

    private static void mergeSort(Contacto[] arr) {
        for (int tam = 1; tam < arr.length; tam = tam * 2) {
            for (int izq = 0; izq + tam < arr.length; izq = izq + 2 * tam) {
                int medio = izq + tam - 1;
                int der = izq + 2 * tam - 1;
                if (der >= arr.length) der = arr.length - 1;

                mezclar(arr, izq, medio, der);
            }
        }
    }

    private static void mezclar(Contacto[] arr, int izq, int medio, int der) {
        Contacto[] temp = new Contacto[der - izq + 1];
        int i = izq;
        int j = medio + 1;
        int k = 0;

        while (i <= medio && j <= der) {
            if (clave(arr[i]).compareTo(clave(arr[j])) <= 0) {
                temp[k++] = arr[i++];
            } else {
                temp[k++] = arr[j++];
            }
        }

        while (i <= medio) temp[k++] = arr[i++];
        while (j <= der) temp[k++] = arr[j++];

        for (k = 0; k < temp.length; k++) {
            arr[izq + k] = temp[k];
        }
    }

    public static Contacto[] buscarPorPrefijo(Contacto[] arr, String prefijo) {
        String p = normalizar(prefijo);

        int izq = 0, der = arr.length;
        while (izq < der) {
            int medio = (izq + der) / 2;
            if (clave(arr[medio]).compareTo(p) < 0) izq = medio + 1;
            else der = medio;
        }

        int fin = izq;
        while (fin < arr.length && clave(arr[fin]).startsWith(p)) fin++;

        Contacto[] resultados = new Contacto[fin - izq];
        for (int i = 0; i < resultados.length; i++) {
            resultados[i] = arr[izq + i];
        }
        return resultados;
    }
}
