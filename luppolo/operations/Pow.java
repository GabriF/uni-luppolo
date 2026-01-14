package luppolo.operations;

import java.util.List;
import java.util.Objects;
import luppolo.Expression;
import luppolo.ExpressionTypes;
import luppolo.terms.Frazione;
import luppolo.visitors.Visitor;

/** Classe immutabile che rappresenta l'operazione potenza. */
public class Pow extends Operation {
  /** Costante contenente il tipo dell'espressione */
  private static final ExpressionTypes TYPE = ExpressionTypes.POW;

  /** Costante contenente il simbolo dell'operazione */
  private static final String SYMBOL = "^";

  /**
   * Costruisce un oggetto {@code Pow} a partire dalla base e dall'esponente.
   *
   * <p>La base di una potenza è una qualsiasi espressione. L'esponente è un razionale.
   *
   * @param base la base di tipo {@link Expression} della potenza
   * @param exp l'esponente di tipo {@link Frazione} della potenza
   * @throws NullPointerException se {@code base} è {@code null} o {@code exp} è {@code nul}
   */
  public Pow(Expression base, Frazione exp) {
    Objects.requireNonNull(base, "Pow.Pow(Expression, Fraction): base is null");
    Objects.requireNonNull(exp, "Pow.Pow(Expression, Fraction): exp is null");
    this.operands = List.of(base, exp);
    assert repOk();
  }

  /**
   * Restituisce la base della potenza.
   *
   * @return la base della potenza.
   */
  public Expression getBase() {
    return operands.get(0);
  }

  /**
   * Restituisce l'esponente della potenza.
   *
   * @return l'esponente della potenza.
   */
  public Frazione getExp() {
    return (Frazione) operands.get(1);
  }

  @Override
  public String getSymbol() {
    return SYMBOL;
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
    if (!(obj instanceof Pow)) return false;
    return this.compareTo((Pow) obj) == 0;
  }

  @Override
  public int hashCode() {
    return Objects.hash(operands);
  }

  /**
   * Verifica l'invariante di rappresentazione.
   *
   * <p>I_Pow(c) = c.operands.size() == 2 AND c.operands != null AND c.operands.get(0) != null AND
   * c.operands.get(1) != null AND c.operands.get(1) è di tipo Fraction
   *
   * @return {@code true} se {@code this} soddisfa l'invariante di rappresentazione, {@code false}
   *     altrimenti.
   */
  private boolean repOk() {
    return operands.size() == 2
        && operands != null
        && operands.get(0) != null
        && operands.get(1) != null
        && operands.get(1).getType() == ExpressionTypes.FRACTION;
  }
}
