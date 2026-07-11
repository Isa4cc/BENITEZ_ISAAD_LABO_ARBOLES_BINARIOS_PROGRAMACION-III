package arboldecision;

/**
 * Representa un nodo en un Árbol de Decisión.
 * Se utiliza para clasificación básica. Un nodo puede representar una pregunta/condición
 * (con ramas verdadera/falsa) o una hoja con una predicción (resultado final).
 */
public class DecisionNode {
    
    // Atributos para un Nodo Interno (Condición)
    String feature;        // Nombre de la característica a evaluar (ej. "clima")
    String threshold;      // Valor de corte o valor a comparar (ej. "lluvia")
    DecisionNode trueBranch;  // Rama por si la condición se cumple
    DecisionNode falseBranch; // Rama por si la condición NO se cumple
    
    // Atributo para un Nodo Hoja (Resultado)
    String prediction;     // El resultado final si es hoja (ej. "No salir")
    boolean isLeaf;        // Indica si este nodo es una conclusión
    
    /**
     * Constructor para crear un nodo interno (de condición).
     */
    public DecisionNode(String feature, String threshold, DecisionNode trueBranch, DecisionNode falseBranch) {
        this.feature = feature;
        this.threshold = threshold;
        this.trueBranch = trueBranch;
        this.falseBranch = falseBranch;
        this.isLeaf = false;
    }
    
    /**
     * Constructor para crear un nodo hoja (de resultado o predicción).
     */
    public DecisionNode(String prediction) {
        this.prediction = prediction;
        this.isLeaf = true;
    }
}

