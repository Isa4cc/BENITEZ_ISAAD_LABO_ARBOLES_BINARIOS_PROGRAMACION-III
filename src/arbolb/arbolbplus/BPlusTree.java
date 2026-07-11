package arbolb.arbolbplus;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementación de un Árbol B+.
 * A diferencia del Árbol B regular, el Árbol B+ almacena los valores
 * únicamente en los nodos hoja. Además, las hojas forman una lista enlazada
 * lo que hace que las búsquedas por rango sean extremadamente eficientes.
 */
public class BPlusTree {
    private int order; // Máximo número de hijos por nodo (orden del árbol)
    private Node root;

    public BPlusTree(int order) {
        this.order = order;
        this.root = new LeafNode(); // El árbol comienza con una hoja vacía
    }

    // --- CLASES INTERNAS PARA LOS NODOS ---

    /**
     * Clase base para los nodos. Define el método abstracto de inserción
     * que se implementará polimórficamente en hojas y nodos internos.
     */
    abstract class Node {
        List<Integer> keys;
        Node() {
            keys = new ArrayList<>();
        }
        // Devuelve el resultado de una división, o null si no hubo división
        abstract SplitResult insert(int key, String value);
    }

    /**
     * Estructura auxiliar para manejar el retorno cuando un nodo se divide (split).
     * Sube la clave mediana y el nuevo nodo hermano al padre.
     */
    class SplitResult {
        int upKey;
        Node sibling;
        SplitResult(int upKey, Node sibling) {
            this.upKey = upKey;
            this.sibling = sibling;
        }
    }

    /**
     * NODO INTERNO (Índice):
     * Solo contiene claves de enrutamiento y punteros a los hijos.
     * NO contiene los datos reales.
     */
    class InternalNode extends Node {
        List<Node> children;
        
        InternalNode() {
            super();
            children = new ArrayList<>();
        }

        @Override
        SplitResult insert(int key, String value) {
            // Buscamos por qué hijo debemos descender
            int pos = 0;
            while (pos < keys.size() && key >= keys.get(pos)) {
                pos++;
            }
            
            // Inserción recursiva en el hijo
            SplitResult result = children.get(pos).insert(key, value);
            
            // Si el hijo se dividió, debemos absorber la clave y el nuevo hijo
            if (result != null) {
                keys.add(pos, result.upKey);
                children.add(pos + 1, result.sibling);
                
                // Si este nodo interno ahora está lleno (overflow), lo dividimos
                if (children.size() > order) {
                    int mid = keys.size() / 2;
                    InternalNode sibling = new InternalNode();
                    
                    // La clave del medio SUBE (no se queda en el interno izquierdo ni derecho)
                    int upKey = keys.get(mid);
                    
                    sibling.keys.addAll(keys.subList(mid + 1, keys.size()));
                    sibling.children.addAll(children.subList(mid + 1, children.size()));
                    
                    keys.subList(mid, keys.size()).clear();
                    children.subList(mid + 1, children.size()).clear();
                    
                    return new SplitResult(upKey, sibling);
                }
            }
            return null;
        }
    }

    /**
     * NODO HOJA (Datos):
     * Contiene las claves y los valores asociados.
     * Incluye un puntero 'next' que forma una lista enlazada con las demás hojas.
     */
    class LeafNode extends Node {
        List<String> values; // Los datos asociados a cada clave
        LeafNode next;       // ¡La magia del B+! Enlace a la siguiente hoja

        LeafNode() {
            super();
            values = new ArrayList<>();
            next = null;
        }

        @Override
        SplitResult insert(int key, String value) {
            int pos = 0;
            // Buscamos la posición correcta para mantener las claves ordenadas
            while (pos < keys.size() && keys.get(pos) < key) {
                pos++;
            }
            
            // Si la clave ya existe, la actualizamos
            if (pos < keys.size() && keys.get(pos) == key) {
                values.set(pos, value);
                return null;
            }
            
            keys.add(pos, key);
            values.add(pos, value);

            // Verificamos overflow
            if (keys.size() >= order) {
                int mid = keys.size() / 2;
                LeafNode sibling = new LeafNode();
                
                // En las hojas, la clave mediana SE COPIA al hermano (se queda en la hoja)
                sibling.keys.addAll(keys.subList(mid, keys.size()));
                sibling.values.addAll(values.subList(mid, values.size()));
                
                keys.subList(mid, keys.size()).clear();
                values.subList(mid, values.size()).clear();
                
                // Actualizamos la lista enlazada
                sibling.next = this.next;
                this.next = sibling;
                
                // Devolvemos la primera clave del nuevo hermano para que suba al índice
                return new SplitResult(sibling.keys.get(0), sibling);
            }
            return null;
        }
    }

    // --- MÉTODOS PÚBLICOS DE LA ESTRUCTURA ---

    /**
     * Inserta un par (clave, valor) en el árbol.
     */
    public void insert(int key, String value) {
        SplitResult result = root.insert(key, value);
        // Si la raíz se dividió, el árbol crece en altura (nueva raíz interna)
        if (result != null) {
            InternalNode newRoot = new InternalNode();
            newRoot.keys.add(result.upKey);
            newRoot.children.add(root);
            newRoot.children.add(result.sibling);
            root = newRoot;
        }
    }

    /**
     * Búsqueda exacta de una clave.
     */
    public String search(int key) {
        LeafNode leaf = findLeaf(root, key);
        for (int i = 0; i < leaf.keys.size(); i++) {
            if (leaf.keys.get(i) == key) {
                return leaf.values.get(i);
            }
        }
        return null; // No encontrada
    }

    /**
     * Búsqueda por rango. 
     * Esta es la mayor ventaja del B+ sobre el B normal.
     * Se encuentra la primera hoja y luego se usa el enlace 'next'.
     */
    public List<String> rangeSearch(int startKey, int endKey) {
        List<String> result = new ArrayList<>();
        
        // 1. Encontrar la hoja donde empezaría startKey
        LeafNode leaf = findLeaf(root, startKey);
        
        // 2. Recorrer secuencialmente a través de la lista enlazada
        while (leaf != null) {
            for (int i = 0; i < leaf.keys.size(); i++) {
                int currentKey = leaf.keys.get(i);
                
                if (currentKey >= startKey && currentKey <= endKey) {
                    result.add(leaf.values.get(i));
                } else if (currentKey > endKey) {
                    // Como están ordenadas, si pasamos el límite, terminamos inmediatamente
                    return result; 
                }
            }
            leaf = leaf.next; // Saltamos a la siguiente hoja (muy rápido, sin bajar del root)
        }
        return result;
    }

    /**
     * Método auxiliar para navegar desde la raíz hasta encontrar la hoja correspondiente.
     */
    private LeafNode findLeaf(Node node, int key) {
        if (node instanceof LeafNode) {
            return (LeafNode) node;
        }
        InternalNode internal = (InternalNode) node;
        int i = 0;
        while (i < internal.keys.size() && key >= internal.keys.get(i)) {
            i++;
        }
        return findLeaf(internal.children.get(i), key);
    }
}

