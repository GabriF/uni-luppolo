package luppolo.utilities;

/**
 * Classe contenente funzioni di utilità per il progetto.
 *
 * <p>Non istanziabile.
 */
public class Utility {
  /**
   * Costruttore vuoto privato per evitare che la classe venga istanziata.
   *
   * @throws AssertionError sempre.
   */
  private Utility() {
    throw new AssertionError();
  }

  /** Eccezione per segnalare che non esiste una radice naturale per una certa radice n-esima . */
  @SuppressWarnings("serial")
  public static class NonExistentNaturalRootException extends Exception {
    /**
     * Costruisce l'eccezione corredata dalla stringa {@code s}.
     *
     * @param s la stringa di commento a {@code this}.
     */
    public NonExistentNaturalRootException(String s) {
      super(s);
    }
  }

  /**
   * Restituisce la radice naturale n-esima di un numero.
   *
   * <p>Restituisce la radice naturale {@code n}-esima di {@code arg}. Se non esiste solleva {@code
   * NonExistentNaturalRootException}.
   *
   * @param arg il radicando.
   * @param n l'indice.
   * @return la radice naturale {@code n}-esima di {@code arg}.
   * @throws IllegalArgumentException se {@code arg} è negativo e {@code n} è pari oppure se {@code
   *     n} è minore o ouguale a 0.
   * @throws NonExistentNaturalRootException se una radice naturale {@code n}-esima di {@code arg}
   *     non esiste.
   */
  public static int naturalNthRoot(int arg, int n) throws NonExistentNaturalRootException {
    if (n <= 0) {
      throw new IllegalArgumentException("Utility.naturalNthRoot: illegal index");
    } else if (arg < 0 && n % 2 == 0) {
      throw new IllegalArgumentException("Utility.naturalNthRoot: illegal index and arg");
    }

    // Calcolo della radice n-esima
    int radice = (int) Math.pow(Math.abs(arg), 1.0 / n);

    if (Math.pow(radice, n) == Math.abs(arg)) {
      return arg < 0 ? -radice : radice;
    } else {
      throw new NonExistentNaturalRootException(
          "Utility.naturalNthRoot: natural " + n + "th root of " + arg + " does not exist");
    }
  }
}
