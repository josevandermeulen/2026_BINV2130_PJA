package be.vinci.main;

import be.vinci.domaine.Adresse;
import be.vinci.domaine.Etudiant;
import be.vinci.validation.Validateur;

/**
 * Programme de démonstration : exécute le mécanisme de la séance et affiche le rapport obtenu.
 */
public class Main {

    public static void main(String[] args) {
        Validateur validateur = new Validateur();

        Etudiant valide = new Etudiant("Alice", "20240001", 60,
                new Adresse("rue de la Paix", 12));
        System.out.println("Étudiant valide :");
        System.out.println(validateur.valider(valide));

        Etudiant fautif = new Etudiant("Al", null, -5,
                new Adresse(null, 3));
        System.out.println();
        System.out.println("Étudiant fautif :");
        System.out.println(validateur.valider(fautif));

        // Question 6 : décommentez ces lignes une fois appliquerValeursParDefaut complétée
        // Etudiant sansSection = new Etudiant("Bob", "20240002", 30,
        //         new Adresse("rue Neuve", 5));
        // validateur.appliquerValeursParDefaut(sansSection);
        // System.out.println();
        // System.out.println("Section par défaut : " + sansSection.getSection());
    }

}
