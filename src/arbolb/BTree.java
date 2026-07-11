package arbolb;

/**
 * Implementación principal del Árbol B.
 * Incluye operaciones fundamentales como inserción y búsqueda.
 */
public class BTree {
    private BTreeNode root;
    private int t; // Grado mínimo (determina la capacidad de los nodos)

    /**
     * Constructor del Árbol B.
     * @param t Grado mínimo. Un nodo puede tener entre t-1 y 2t-1 claves.
     */
    public BTree(int t) {
        this.root = null;
        this.t = t;
    }

    /**
     * Recorre todo el árbol y muestra sus claves ordenadas.
     */
    public void traverse() {
        if (this.root != null) {
            this.root.traverse();
        }
        System.out.println();
    }

    /**
     * Busca una clave en todo el árbol.
     * @param k Clave a buscar.
     * @return El nodo que la contiene, o null si no existe.
     */
    public BTreeNode search(int k) {
        return (root == null) ? null : root.search(k);
    }

    /**
     * Inserta una nueva clave en el Árbol B.
     * @param k Clave a insertar.
     */
    public void insert(int k) {
        // Si el árbol está vacío
        if (root == null) {
            root = new BTreeNode(t, true);
            root.keys[0] = k; // Insertamos la primera clave
            root.n = 1;       // Aumentamos el contador de claves
        } else {
            // Si la raíz está llena, el árbol crece en altura
            if (root.n == 2 * t - 1) {
                BTreeNode s = new BTreeNode(t, false); // Nueva raíz
                s.children[0] = root; // La raíz anterior pasa a ser el primer hijo
                
                // Dividimos la antigua raíz
                splitChild(0, s, root);
                
                // Decidimos por cuál de los dos nuevos hijos bajará la inserción
                int i = 0;
                if (s.keys[0] < k) {
                    i++;
                }
                insertNonFull(s.children[i], k);
                
                // Actualizamos la raíz del árbol
                root = s;
            } else {
                // Si la raíz no está llena, llamamos al método de inserción normal
                insertNonFull(root, k);
            }
        }
    }

    /**
     * Inserta en un nodo que sabemos que NO está lleno.
     * Es un método auxiliar recursivo.
     */
    private void insertNonFull(BTreeNode node, int k) {
        int i = node.n - 1;

        if (node.leaf) {
            // Si es hoja, encontramos la posición donde insertar desplazando claves mayores
            while (i >= 0 && node.keys[i] > k) {
                node.keys[i + 1] = node.keys[i];
                i--;
            }
            node.keys[i + 1] = k;
            node.n = node.n + 1;
        } else {
            // Si no es hoja, buscamos el hijo por el que debemos bajar
            while (i >= 0 && node.keys[i] > k) {
                i--;
            }
            
            // Verificamos si el hijo donde vamos a bajar está lleno
            if (node.children[i + 1].n == 2 * t - 1) {
                // Si el hijo está lleno, lo dividimos primero
                splitChild(i + 1, node, node.children[i + 1]);
                
                // Después de dividir, la clave del medio del hijo subió a este nodo.
                // Determinamos cuál de los dos nuevos hijos será el receptor.
                if (node.keys[i + 1] < k) {
                    i++;
                }
            }
            insertNonFull(node.children[i + 1], k);
        }
    }

    /**
     * Divide un nodo hijo 'y' que está lleno.
     * Sube su clave central al nodo padre 'node'.
     */
    private void splitChild(int i, BTreeNode node, BTreeNode y) {
        BTreeNode z = new BTreeNode(y.t, y.leaf);
        z.n = t - 1; // El nuevo nodo tendrá t-1 claves

        // Copiamos la segunda mitad de claves de 'y' a 'z'
        for (int j = 0; j < t - 1; j++) {
            z.keys[j] = y.keys[j + t];
        }

        // Si no es hoja, también copiamos los punteros a los hijos
        if (!y.leaf) {
            for (int j = 0; j < t; j++) {
                z.children[j] = y.children[j + t];
            }
        }

        // Reducimos el número de claves de 'y'
        y.n = t - 1;

        // Hacemos espacio en el padre ('node') para el nuevo hijo ('z')
        for (int j = node.n; j >= i + 1; j--) {
            node.children[j + 1] = node.children[j];
        }
        node.children[i + 1] = z;

        // Hacemos espacio en el padre para la clave que va a subir desde 'y'
        for (int j = node.n - 1; j >= i; j--) {
            node.keys[j + 1] = node.keys[j];
        }

        // Subimos la clave central de 'y' al padre
        node.keys[i] = y.keys[t - 1];
        node.n = node.n + 1;
    }
}

