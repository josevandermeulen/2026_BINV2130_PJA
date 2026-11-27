package domaine;

import util.Util;

import java.util.stream.IntStream;

/**
 * Estime le nombre de valeurs distinctes vues, sans les mémoriser.
 *
 * Là où un `Set` garde chaque valeur, cette structure ne retient qu'un tableau de registres
 * de taille fixe : la mémoire consommée ne dépend pas du nombre de valeurs traitées, au prix d'un
 * résultat approché. La précision se règle au constructeur, par le nombre de bits d'index.
 */
public class HyperLogLog {

    private final Hasher hasher;
    private final int nbBitsIndex;
    private final double alpha;
    final int[] registres;

    /**
     * Crée un estimateur vide.
     *
     * @param hasher      la fonction d'empreinte à employer
     * @param nbBitsIndex le nombre de bits d'index, entre 4 et 16 : plus il est grand, plus
     *                    l'estimation est précise et plus la mémoire occupée croît
     * @throws IllegalArgumentException si le hasher est null ou si la précision sort de [4, 16]
     */
    public HyperLogLog(Hasher hasher, int nbBitsIndex) {
        Util.checkObject(hasher);
        if (nbBitsIndex < 4 || nbBitsIndex > 16) {
            throw new IllegalArgumentException(
                    "La précision doit être comprise entre 4 et 16 bits");
        }
        this.hasher = hasher;
        this.nbBitsIndex = nbBitsIndex;
        this.registres = new int[1 << nbBitsIndex];
        this.alpha = alphaPour(registres.length);
    }

    // constantes du papier original, selon le nombre de registres m
    private static double alphaPour(int nbRegistres) {
        return switch (nbRegistres) {
            case 16 -> 0.673;
            case 32 -> 0.697;
            case 64 -> 0.709;
            default -> 0.7213 / (1 + 1.079 / nbRegistres);
        };
    }

    /**
     * Prend en compte une valeur dans l'estimation.
     *
     * Ajouter deux fois la même valeur ne change rien : c'est ce qui permet de compter des
     * valeurs distinctes sans les stocker.
     *
     * @param valeur la valeur observée
     * @throws IllegalArgumentException si la valeur est null ou vide
     */
    public void ajouter(String valeur) {
        Util.checkString(valeur);
        int hash = hasher.hash(valeur);
        int index = hash >>> (Integer.SIZE - nbBitsIndex);
        int reste = hash << nbBitsIndex;
        int nombreZeros = Integer.numberOfLeadingZeros(reste) + 1;
        if (nombreZeros > registres[index]) {
            registres[index] = nombreZeros;
        }
    }

    /**
     * Estime le nombre de valeurs distinctes ajoutées jusqu'ici.
     *
     * @return le nombre estimé de valeurs distinctes
     */
    public long estimerCardinalite() {
        double sommeInverses = IntStream.of(registres)
                .mapToDouble(registre -> Math.pow(2, -registre))
                .sum();
        return Math.round(alpha * registres.length * registres.length / sommeInverses);
    }

    // Question 1 : fusion de deux estimateurs (max registre par registre)
    /**
     * Fusionne un autre estimateur dans celui-ci, registre par registre.
     *
     * C'est ce qui permet d'estimer les valeurs distinctes de plusieurs sources sans jamais les
     * rassembler : chaque source est estimée séparément, puis les estimateurs sont fusionnés.
     *
     * @param autre l'estimateur à fusionner, de même taille que celui-ci
     * @throws IllegalArgumentException si l'autre estimateur est null ou n'a pas le même nombre de
     *                                  registres
     */
    public void fusionner(HyperLogLog autre) {
        Util.checkObject(autre);
        if (autre.registres.length != registres.length) {
            throw new IllegalArgumentException(
                    "Les deux HyperLogLog doivent avoir le même nombre de registres");
        }
        for (int i = 0; i < registres.length; i++) {
            registres[i] = Math.max(registres[i], autre.registres[i]);
        }
    }
}
