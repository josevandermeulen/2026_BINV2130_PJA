package be.vinci.validation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marque un champ texte à remplir automatiquement s'il est nul : le validateur y écrit
 * la valeur portée par l'annotation.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface ValeurParDefaut {

    /**
     * La valeur écrite dans le champ quand il est nul.
     *
     * @return la valeur par défaut
     */
    String valeur();

}
