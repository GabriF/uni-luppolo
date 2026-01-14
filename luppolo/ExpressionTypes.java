package luppolo;

/*
 * Questa classe dovrebbe facilitare l'estensione per nuovi tipi di espressioni, fornendo dati comuni.
 * Rompe leggermente il concetto di suddividere il codice in moduli indipendenti, ma vengono fornite
 * istruzioni chiare nella documentazione e fornisce una "interfaccia" comune per tutti i tipi.
 */

/**
 * Classe enum di utilità implementativa per controllare il tipo e gestire l'ordine dei tipi di
 * nodo.
 *
 * <p>Quando si vuole estendere {@link Expression} con un nuovo nodo bisogna:
 *
 * <ol>
 *   <li>Scegliere dove posizionare la nuova classe, per convenzione {@link luppolo.operations} per
 *       i nodi interni e {@code luppolo.terms} per le foglie
 *   <li>Aggiungere la nuova classe a questa enumarazione, inserendola nella relazione d'ordine
 *   <li>Dotare la classe di una costante TYPE e assegnarla alla relativa enumerazione
 *       ExpressionTypes
 * </ol>
 */
public enum ExpressionTypes {
  /** Rappresenta un tipo razionale */
  FRACTION(1),
  /** Rappresenta un tipo simbolo */
  SYMBOL(2),
  /** Rappresenta un tipo potenza */
  POW(3),
  /** Rappresenta un tipo prodotto */
  PRODUCT(4),
  /** Rappresenta un tipo somma */
  SUM(5);

  /**
   * L'ordine dell'espressione all'interno della relazione; più è basso {@code order} meno vale
   * l'espressione.
   */
  private int order;

  /**
   * Costruttore di un nuova enumerazione con relativo ordine.
   *
   * @param order la posizione all'interno della relazione, più è basso meno vale l'espressione.
   */
  private ExpressionTypes(int order) {
    this.order = order;
  }

  /**
   * Restituisce la posizione di {@code this} nella relazione.
   *
   * @return la posizione di {@code this} nella relazione.
   */
  public int getOrder() {
    return order;
  }
}
