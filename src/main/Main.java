package main;

import arbolb.BTree;
import arbolb.BTreeNode;
import arbolb.arbolbplus.BPlusTree;
import arboldecision.DecisionTree;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Clase principal para la demostración de los árboles.
 * Puedes usar el output de esta clase para las capturas de tu presentación.
 */
public class Main {
    public static void main(String[] args) {
        
        System.out.println("==============================================");
        System.out.println("       DEMOSTRACIÓN: ÁRBOL B");
        System.out.println("==============================================");
        // Creamos un Árbol B con grado mínimo t=3
        BTree bTree = new BTree(3); 
        int[] keysToInsert = {10, 20, 5, 6, 12, 30, 7, 17};
        
        for (int key : keysToInsert) {
            bTree.insert(key);
            System.out.println("Insertando " + key + "...");
        }
        
        System.out.print("Recorrido inorden del Árbol B (Elementos ordenados): ");
        bTree.traverse(); // Debería imprimir ordenado
        
        System.out.println("Buscando clave 12: " + (bTree.search(12) != null ? "[¡ENCONTRADA!]" : "[NO ENCONTRADA]"));
        System.out.println("Buscando clave 99: " + (bTree.search(99) != null ? "[¡ENCONTRADA!]" : "[NO ENCONTRADA]"));


        System.out.println("\n==============================================");
        System.out.println("       DEMOSTRACIÓN: ÁRBOL B+");
        System.out.println("==============================================");
        // Creamos un Árbol B+ con orden m=3
        BPlusTree bPlusTree = new BPlusTree(3); 
        
        // Insertamos datos clave-valor simulando una base de datos real
        bPlusTree.insert(10, "Registro_Diez");
        bPlusTree.insert(20, "Registro_Veinte");
        bPlusTree.insert(5,  "Registro_Cinco");
        bPlusTree.insert(6,  "Registro_Seis");
        bPlusTree.insert(12, "Registro_Doce");
        bPlusTree.insert(30, "Registro_Treinta");
        bPlusTree.insert(7,  "Registro_Siete");
        bPlusTree.insert(17, "Registro_Diecisiete");
        
        System.out.println("Árbol B+ creado con 8 registros.");
        
        // Búsqueda exacta (baja hasta la hoja)
        System.out.println("Búsqueda exacta de clave 12: " + bPlusTree.search(12));
        
        // Búsqueda por rango (Aprovecha las hojas enlazadas)
        System.out.print("Búsqueda por rango (claves desde 5 hasta 15): ");
        List<String> rango = bPlusTree.rangeSearch(5, 15);
        System.out.println(rango); // Debería imprimir los valores de 5, 6, 7, 10 y 12


        System.out.println("\n==============================================");
        System.out.println("       DEMOSTRACIÓN: ÁRBOL DE DECISIÓN");
        System.out.println("==============================================");
        // Construimos el árbol de decisión usando el método de ejemplo predefinido
        DecisionTree dTree = DecisionTree.buildExampleTree();
        
        System.out.println("Escenario a evaluar: ¿Debería ir a jugar tenis hoy?");
        
        // Caso de prueba 1
        Map<String, String> caso1 = new HashMap<>();
        caso1.put("clima", "soleado");
        caso1.put("humedad", "normal");
        System.out.println("\nCondiciones Día 1:");
        System.out.println("- Clima: soleado");
        System.out.println("- Humedad: normal");
        System.out.println("-> Predicción del Árbol: " + dTree.predict(caso1));
        
        // Caso de prueba 2
        Map<String, String> caso2 = new HashMap<>();
        caso2.put("clima", "lluvioso");
        caso2.put("viento", "fuerte");
        System.out.println("\nCondiciones Día 2:");
        System.out.println("- Clima: lluvioso");
        System.out.println("- Viento: fuerte");
        System.out.println("-> Predicción del Árbol: " + dTree.predict(caso2));
        
        // Caso de prueba 3
        Map<String, String> caso3 = new HashMap<>();
        caso3.put("clima", "soleado");
        caso3.put("humedad", "alta");
        System.out.println("\nCondiciones Día 3:");
        System.out.println("- Clima: soleado");
        System.out.println("- Humedad: alta");
        System.out.println("-> Predicción del Árbol: " + dTree.predict(caso3));
        
        System.out.println("\n==============================================");
        System.out.println("Ejecución finalizada con éxito.");
    }
}

