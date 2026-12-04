package be.vinci.validation;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Le validateur générique : il contrôle n'importe quel objet à partir des annotations portées par
 * ses champs.
 *
 * Il ne connaît aucune classe du domaine. Tout passe par l'introspection : lire les champs
 * déclarés, repérer ceux qui portent une annotation, forcer leur accès puis lire leur valeur.
 * Ajouter une contrainte au domaine ne demande donc pas de le modifier.
 */
public class Validateur {

    // Question 2
    /**
     * Renvoie les champs d'une classe portant une annotation donnée.
     *
     * @param classe     la classe à inspecter
     * @param annotation l'annotation recherchée
     * @return les champs déclarés qui portent cette annotation
     */
    public List<Field> trouverChampsAnnotes(Class<?> classe, Class<? extends Annotation> annotation) {
        List<Field> champs = new ArrayList<>();
        for (Field champ : classe.getDeclaredFields()) {
            if (champ.isAnnotationPresent(annotation)) {
                champs.add(champ);
            }
        }
        champs.sort(Comparator.comparing(Field::getName));
        return champs;
    }

    // Question 3
    /**
     * Vérifie que les champs annotés « non nul » ont bien une valeur.
     *
     * @param objet l'objet à contrôler
     * @return les violations relevées, vide si aucune
     */
    public List<Violation> validerNonNul(Object objet) {
        List<Violation> violations = new ArrayList<>();
        for (Field champ : trouverChampsAnnotes(objet.getClass(), NonNul.class)) {
            if (lireValeur(champ, objet) == null) {
                violations.add(new Violation(champ.getName(), "ne peut pas être nul"));
            }
        }
        return violations;
    }

    // Question 3 : lecture d'un champ privé — setAccessible avant field.get
    private Object lireValeur(Field champ, Object objet) {
        try {
            champ.setAccessible(true);
            return champ.get(objet);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Champ illisible : " + champ.getName(), e);
        }
    }

    // Question 4
    /**
     * Vérifie que les champs annotés d'une longueur minimale l'atteignent.
     *
     * @param objet l'objet à contrôler
     * @return les violations relevées, vide si aucune
     */
    public List<Violation> validerLongueurMin(Object objet) {
        List<Violation> violations = new ArrayList<>();
        for (Field champ : trouverChampsAnnotes(objet.getClass(), LongueurMin.class)) {
            int minimum = champ.getAnnotation(LongueurMin.class).valeur();
            Object valeur = lireValeur(champ, objet);
            if (valeur instanceof String && ((String) valeur).length() < minimum) {
                violations.add(new Violation(champ.getName(),
                        "longueur minimale de " + minimum + " caractères"));
            }
        }
        return violations;
    }

    // Question 5
    /**
     * Applique toutes les validations connues et rassemble leurs violations.
     *
     * @param objet l'objet à contrôler
     * @return le rapport des violations relevées
     */
    public RapportValidation valider(Object objet) {
        RapportValidation rapport = new RapportValidation();
        rapport.ajouterToutes(validerNonNul(objet));
        rapport.ajouterToutes(validerLongueurMin(objet));
        rapport.ajouterToutes(validerPositif(objet));
        rapport.ajouterToutes(validerRecursivement(objet));
        return rapport;
    }

    // Question 6
    /**
     * Remplit les champs annotés « valeur par défaut » restés nuls avec la valeur de leur
     * annotation.
     *
     * @param objet l'objet à compléter
     */
    public void appliquerValeursParDefaut(Object objet) {
        for (Field champ : trouverChampsAnnotes(objet.getClass(), ValeurParDefaut.class)) {
            if (lireValeur(champ, objet) == null) {
                ecrireValeur(champ, objet, champ.getAnnotation(ValeurParDefaut.class).valeur());
            }
        }
    }

    // Question 6 : écriture d'un champ privé — setAccessible avant field.set
    private void ecrireValeur(Field champ, Object objet, Object valeur) {
        try {
            champ.setAccessible(true);
            champ.set(objet, valeur);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Champ non modifiable : " + champ.getName(), e);
        }
    }

    // Question 9 : support de @Positif
    /**
     * Vérifie que les champs annotés « positif » portent une valeur strictement positive.
     *
     * @param objet l'objet à contrôler
     * @return les violations relevées, vide si aucune
     */
    public List<Violation> validerPositif(Object objet) {
        List<Violation> violations = new ArrayList<>();
        for (Field champ : trouverChampsAnnotes(objet.getClass(), Positif.class)) {
            Object valeur = lireValeur(champ, objet);
            if (valeur instanceof Number && ((Number) valeur).doubleValue() <= 0) {
                violations.add(new Violation(champ.getName(), "doit être strictement positif"));
            }
        }
        return violations;
    }

    // Question 10 : support de @Valide — validation récursive d'un champ objet
    /**
     * Valide les champs annotés « à valider » en descendant dans l'objet qu'ils portent.
     *
     * C'est ce qui permet de contrôler l'adresse d'un étudiant en même temps que l'étudiant
     * lui-même, sans que le validateur connaisse l'une ou l'autre classe.
     *
     * @param objet l'objet à contrôler
     * @return les violations relevées dans les objets imbriqués, vide si aucune
     */
    public List<Violation> validerRecursivement(Object objet) {
        List<Violation> violations = new ArrayList<>();
        for (Field champ : trouverChampsAnnotes(objet.getClass(), Valide.class)) {
            Object valeur = lireValeur(champ, objet);
            if (valeur == null) {
                continue;
            }
            for (Violation violation : valider(valeur).getViolations()) {
                violations.add(new Violation(champ.getName() + "." + violation.getChamp(),
                        violation.getMessage()));
            }
        }
        return violations;
    }

}
