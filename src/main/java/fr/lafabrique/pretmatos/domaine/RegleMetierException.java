package fr.lafabrique.pretmatos.domaine;

/** Une règle du pret est bypass : L'API rep 422 */

public class RegleMetierException extends RuntimeException {

    public RegleMetierException(String message) {
        super(message);
    }

     
}