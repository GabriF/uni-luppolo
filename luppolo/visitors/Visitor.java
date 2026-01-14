package luppolo.visitors;

import luppolo.Expression;
import luppolo.operations.Pow;
import luppolo.operations.Product;
import luppolo.operations.Sum;
import luppolo.terms.Frazione;
import luppolo.terms.Symbol;

/**
 * Interfaccia per i visitatori dei tipi di nodi.
 *
 * <p>Un visitatore è una classe che implementa {@code Visitor} e fornisce l'implementazione di un
 * dato algoritmo per ogni tipo supportato dai visitatori. In questo progetto il pattern serve a
 * manipolare le espressioni.
 *
 * @see <a href="https://refactoring.guru/design-patterns/visitor">refactoring.guru</a>
 * @see <a
 *     href="https://blogs.oracle.com/javamagazine/post/the-visitor-design-pattern-in-depth">blogs.oracle</a>
 * @see <a href="https://en.wikipedia.org/wiki/Visitor_pattern">wikipedia</a>
 */
public interface Visitor {
  /**
   * Visita un nodo di tipo {@link Frazione}, eseguendo l'algoritmo specificato dal visitatore e
   * restituendo un'espressione.
   *
   * @param r il nodo {@link Frazione} su cui effettuare l'operazione del visitatore.
   * @return il valore prodotto dall'algoritmo implementato dal visitatore.
   * @throws NullPointerException se {@code r} è {@code null}.
   */
  public abstract Expression visit(Frazione r);

  /**
   * Visita un nodo di tipo {@link Symbol}, eseguendo l'algoritmo specificato dal visitatore e
   * restituendo un'espressione.
   *
   * @param s il nodo {@link Symbol} su cui effettuare l'operazione del visitatore.
   * @return il valore prodotto dall'algoritmo implementato dal visitatore.
   * @throws NullPointerException se {@code s} è {@code null}.
   */
  public abstract Expression visit(Symbol s);

  /**
   * Visita un nodo di tipo {@link Sum}, eseguendo l'algoritmo specificato dal visitatore e
   * restituendo un'espressione.
   *
   * @param s il nodo {@link Sum} su cui effettuare l'operazione del visitatore.
   * @return il valore prodotto dall'algoritmo implementato dal visitatore.
   * @throws NullPointerException se {@code s} è {@code null}.
   */
  public abstract Expression visit(Sum s);

  /**
   * Visita un nodo di tipo {@link Product}, eseguendo l'algoritmo specificato dal visitatore e
   * restituendo un'espressione.
   *
   * @param p il nodo {@link Product} su cui effettuare l'operazione del visitatore.
   * @return il valore prodotto dall'algoritmo implementato dal visitatore.
   * @throws NullPointerException se {@code p} è {@code null}.
   */
  public abstract Expression visit(Product p);

  /**
   * Visita un nodo di tipo {@link Pow}, eseguendo l'algoritmo specificato dal visitatore e
   * restituendo un'espressione.
   *
   * @param e il nodo {@link Pow} su cui effettuare l'operazione del visitatore.
   * @return il valore prodotto dall'algoritmo implementato dal visitatore.
   * @throws NullPointerException se {@code e} è {@code null}.
   */
  public abstract Expression visit(Pow e);
}
