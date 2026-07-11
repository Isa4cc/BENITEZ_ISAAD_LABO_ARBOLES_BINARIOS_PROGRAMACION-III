package arbolb;

/**
 * Representa un nodo dentro de un Árbol B.
 * Un Árbol B es un árbol de búsqueda auto-balanceado que mantiene los datos ordenados.
 */
public class BTreeNode {
    int[] keys;          // Arreglo de claves almacenadas en este nodo
    int t;               // Grado mínimo (define el rango para el número de claves)
    BTreeNode[] children; // Arreglo de punteros a nodos hijos
    int n;               // Número actual de claves en este nodo
    boolean leaf;        // Verdadero si el nodo es una hoja, falso si es un nodo interno

    /**
     * Constructor para inicializar un nodo del Árbol B.
     * @param t Grado mínimo del árbol.
     * @param leaf Define si el nodo será una hoja.
     */
    public BTreeNode(int t, boolean leaf) {
        this.t = t;
        this.leaf = leaf;

        // Un nodo puede contener como máximo 2*t - 1 claves
        this.keys = new int[2 * t - 1];
        
        // Un nodo puede tener como máximo 2*t hijos
        this.children = new BTreeNode[2 * t];
        
        // Inicialmente el nodo está vacío
        this.n = 0;
    }

    /**
     * Recorre en inorden los elementos del subárbol que tiene como raíz a este nodo.
     */
    public void traverse() {
        // Hay n claves y n+1 hijos.
        // Se recorren alternativamente los hijos y se imprimen las claves.
        int i;
        for (i = 0; i < this.n; i++) {
            // Si no es una hoja, primero recorremos el hijo izquierdo de la clave actual
            if (!this.leaf) {
                children[i].traverse();
            }
            // Imprimimos la clave actual
            System.out.print(keys[i] + " ");
        }

        // Finalmente, imprimimos el último hijo
        if (!this.leaf) {
            children[i].traverse();
        }
    }

    /**
     * Busca una clave en el subárbol que tiene como raíz a este nodo.
     * @param k La clave a buscar.
     * @return El nodo que contiene la clave, o null si no se encuentra.
     */
    public BTreeNode search(int k) {
        // Encontramos la primera clave que sea mayor o igual a k
        int i = 0;
        while (i < n && k > keys[i]) {
            i++;
        }

        // Si encontramos la clave en este nodo, lo devolvemos
        if (i < n && keys[i] == k) {
            return this;
        }

        // Si la clave no se encontró y este nodo es una hoja, la clave no está en el árbol
        if (leaf) {
            return null;
        }

        // Si no es una hoja, bajamos recursivamente por el hijo correspondiente
        return children[i].search(k);
    }
}

