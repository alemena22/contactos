package mx.edu.utez.contactos.model.structures;

import mx.edu.utez.contactos.model.Contacto;
import mx.edu.utez.contactos.model.structures.nodos.NodoDoble;

import java.text.Normalizer;

public class BusquedaBinaria {

    // porNombre = false -> clave "apellido nombre" (ej. "perez juan")
    // porNombre = true  -> clave "nombre apellido" (ej. "juan perez")
    private static String clave(Contacto c, boolean porNombre) {
        String nombre = c.getNombre() != null ? c.getNombre() : "";
        String apellido = c.getApellidoPaterno() != null ? c.getApellidoPaterno() : "";
        if (porNombre) {
            return normalizar(nombre + " " + apellido);
        }
        return normalizar(apellido + " " + nombre);
    }

    private static String normalizar(String texto) {
        return Normalizer.normalize(texto.trim().toLowerCase(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
    }

    // Busca contactos cuyo nombre o apellido empiece con el texto.
    // Como la búsqueda binaria solo funciona sobre un arreglo ordenado por UNA clave,
    // se hacen dos arreglos (uno ordenado por apellido y otro por nombre),
    // se busca en los dos y se juntan los resultados sin repetir.
    public static Contacto[] buscar(ListaDoble lista, String texto) {
        Contacto[] porApellido = buscarPorPrefijo(aArregloOrdenado(lista, false), texto, false);
        Contacto[] porNombre = buscarPorPrefijo(aArregloOrdenado(lista, true), texto, true);

        Contacto[] temp = new Contacto[porApellido.length + porNombre.length];
        int total = 0;
        for (Contacto c : porApellido) {
            temp[total++] = c;
        }
        for (Contacto c : porNombre) {
            boolean repetido = false;
            for (int i = 0; i < porApellido.length; i++) {
                if (porApellido[i].getIdContacto() == c.getIdContacto()) {
                    repetido = true;
                    break;
                }
            }
            if (!repetido) temp[total++] = c;
        }

        Contacto[] resultados = new Contacto[total];
        for (int i = 0; i < total; i++) {
            resultados[i] = temp[i];
        }
        return resultados;
    }

    public static Contacto[] aArregloOrdenado(ListaDoble lista, boolean porNombre) {
        int total = 0;
        for (NodoDoble n = lista.getInicio(); n != null; n = n.siguiente) total++;

        Contacto[] arr = new Contacto[total];
        int i = 0;
        for (NodoDoble n = lista.getInicio(); n != null; n = n.siguiente) {
            arr[i] = n.dato;
            i++;
        }

        mergeSort(arr, porNombre);
        return arr;
    }

    private static void mergeSort(Contacto[] arr, boolean porNombre) {
        for (int tam = 1; tam < arr.length; tam = tam * 2) {
            for (int izq = 0; izq + tam < arr.length; izq = izq + 2 * tam) {
                int medio = izq + tam - 1;
                int der = izq + 2 * tam - 1;
                if (der >= arr.length) der = arr.length - 1;

                mezclar(arr, izq, medio, der, porNombre);
            }
        }
    }

    private static void mezclar(Contacto[] arr, int izq, int medio, int der, boolean porNombre) {
        Contacto[] temp = new Contacto[der - izq + 1];
        int i = izq;
        int j = medio + 1;
        int k = 0;

        while (i <= medio && j <= der) {
            if (clave(arr[i], porNombre).compareTo(clave(arr[j], porNombre)) <= 0) {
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

    public static Contacto[] buscarPorPrefijo(Contacto[] arr, String prefijo, boolean porNombre) {
        String p = normalizar(prefijo);

        int izq = 0, der = arr.length;
        while (izq < der) {
            int medio = (izq + der) / 2;
            if (clave(arr[medio], porNombre).compareTo(p) < 0) izq = medio + 1;
            else der = medio;
        }

        int fin = izq;
        while (fin < arr.length && clave(arr[fin], porNombre).startsWith(p)) fin++;

        Contacto[] resultados = new Contacto[fin - izq];
        for (int i = 0; i < resultados.length; i++) {
            resultados[i] = arr[izq + i];
        }
        return resultados;
    }
}
