package fr.lafabrique.pretmatos.domaine;

/** Si il manque qql chose : l'API rep 404 */
public class IntrouvableException extends RuntimeException {

    public IntrouvableException(String message) {
        super(message) ;
    }
    
}