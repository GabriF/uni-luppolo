package luppolo.operations;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import luppolo.Expression;
import luppolo.ExpressionTypes;
import luppolo.visitors.Visitor;

/** Classe immutabile che rappresenta un nodo di tipo somma con operandi ordinati. */
public class Sum extends Operation {
  /** Costante contenente il tipo dell'espressione. */
  private static final ExpressionTypes TYPE = ExpressionTypes.SUM;

  /** Costante contenente il simbolo dell'operazione. */
  private static final String SYMBOL = "+";

  /**
   * Costruisce un oggetto {@code Sum} a partire dalla lista n-aria dei suoi operandi.
   *
   * @param operands la lista degli operandi.
   * @throws IllegalArgumentException se {@code operands} non contiene almeno due elementi.
   * @throws NullPointerException se {@code operands} è {@code null} o contiene {@code null}.
   */
  public Sum(List<Expression> operands) {
    Objects.requireNonNull(operands, "Sum.Sum(List<Expression>): operands is null");
    if (operands.size() < 2) throw new IllegalArgumentException("Sum.Sum(List<Expression>)");
    this.operands = new ArrayList<Expression>(operands);
    // si controlla this.operands e non operands perchè non so se l'implementazione di operands
    // dell'utente può contenere null o meno; se non può, il metodo operands.contains(Object o)
    // solleva
    // nullPointerException se l'argomento è null per specifiche
    if (this.operands.contains(null))
      throw new NullPointerException("Sum.Sum(List<Expression>): operands contains null");
    Collections.sort(this.operands);
    this.operands = List.copyOf(this.operands);
    assert repOk();
  }

  @Override
  public String getSymbol() {
    return SYMBOL;
  }

  /**
   * Restituisce la lista degli operandi.
   *
   * @return la lista degli operandi.
   */
  public List<Expression> getOperands() {
    return List.copyOf(operands);
  }

  @Override
  public int getOrder() {
    return TYPE.getOrder();
  }

  @Override
  public ExpressionTypes getType() {
    return TYPE;
  }

  @Override
  public Expression accept(Visitor v) {
    return v.visit(this);
  }

  @Override
  public boolean equals(Object obj) {
    if (!(obj instanceof Sum)) return false;
    return this.compareTo((Sum) obj) == 0;
  }

  @Override
  public int hashCode() {
    return Objects.hash(operands);
  }

  /**
   * Verifica l'invariante di rappresentazione
   *
   * <p>I_Sum(c) = c.operands != null AND c.operands è ordinata in modo ascendente AND c.operands
   * non contiene null AND c.operands.size() >= 2
   *
   * @return {@code true} se {@code this} soddisfa l'invariante di rappresentazione, {@code false}
   *     altrimenti
   */
  private boolean repOk() {
    if (operands == null || operands.size() < 2) return false;
    for (int i = 0; i < operands.size() - 1; i++) {
      // controlla sia ordine ascendente che presenza di null
      if (operands.get(i).compareTo(operands.get(i + 1)) > 0 || operands.get(i) == null)
        return false;
    }
    // la scorsa iterazione non controlla l'ultimo elemento
    if (operands.get(operands.size() - 1) == null) return false;
    return true;
  }
}
