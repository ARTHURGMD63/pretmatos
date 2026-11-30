package fr.lafabrique.pretmatos.domaine;

/**Conflit avec l'état actu : l'API rep 409 */

public class ConflitException extends RuntimeException {
    
    public ConflitException(String message) {
        super(message);
    }
}