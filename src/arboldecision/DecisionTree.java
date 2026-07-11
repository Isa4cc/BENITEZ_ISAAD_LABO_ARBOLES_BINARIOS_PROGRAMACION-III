package arboldecision;

import java.util.Map;

/**
 * Implementación de un Árbol de Decisión.
 * Permite evaluar un conjunto de datos (representados como un diccionario/mapa de características)
 * y descender por las ramas hasta llegar a una conclusión o predicción.
 */
public class DecisionTree {
    
    private DecisionNode root;

    public DecisionTree(DecisionNode root) {
        this.root = root;
    }

    /**
     * Predice/Clasifica una nueva entrada evaluando las condiciones desde la raíz.
     * @param input Mapa con las características de entrada (ej. {"clima": "soleado", "dinero": "alto"})
     * @return La predicción final.
     */
    public String predict(Map<String, String> input) {
        return predictRecursive(this.root, input);
    }

    private String predictRecursive(DecisionNode node, Map<String, String> input) {
        // Si llegamos a una hoja, devolvemos la predicción
        if (node.isLeaf) {
            return node.prediction;
        }

        // Si es un nodo interno, obtenemos el valor de la característica de la entrada
        String inputValue = input.get(node.feature);
        
        // Si no se proporcionó el dato requerido, no podemos decidir
        if (inputValue == null) {
            return "Faltan datos (falta: " + node.feature + ")";
        }

        // Comparamos el valor de entrada con el threshold (condición de igualdad simple para este ejemplo)
        if (inputValue.equalsIgnoreCase(node.threshold)) {
            // Se cumple la condición
            return predictRecursive(node.trueBranch, input);
        } else {
            // No se cumple la condición
            return predictRecursive(node.falseBranch, input);
        }
    }

    /**
     * Construye un árbol de decisión de ejemplo para la presentación.
     * Escenario: ¿Debo jugar al tenis hoy?
     */
    public static DecisionTree buildExampleTree() {
        // Hojas (Conclusiones)
        DecisionNode playYes = new DecisionNode("Sí, jugar tenis");
        DecisionNode playNo = new DecisionNode("No, quedarse en casa");

        // Nodos internos (Preguntas / Condiciones)
        // Rama 1: Si hay humedad alta -> No, si es normal -> Sí
        DecisionNode humidityNode = new DecisionNode("humedad", "alta", playNo, playYes);
        
        // Rama 2: Si hay viento fuerte -> No, si es débil -> Sí
        DecisionNode windNode = new DecisionNode("viento", "fuerte", playNo, playYes);

        // Raíz: ¿Cómo está el clima?
        // Nota: En un caso real el árbol maneja más ramas, aquí usamos encadenamiento para simular (ej. si no es soleado, asumimos lluvia)
        // Para hacer el árbol binario estándar de este ejemplo:
        // Clima == soleado -> revisa humedad
        // Clima != soleado -> revisa viento (asumiendo que es lluvia u otro)
        DecisionNode root = new DecisionNode("clima", "soleado", humidityNode, windNode);

        return new DecisionTree(root);
    }
}

