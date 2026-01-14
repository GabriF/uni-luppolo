package luppolo.visitors;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import luppolo.Expression;
import luppolo.ExpressionTypes;
import luppolo.operations.Pow;
import luppolo.operations.Product;
import luppolo.operations.Sum;
import luppolo.terms.Frazione;
import luppolo.terms.Symbol;

/**
 * Visitatore che implementa la derivazione.
 *
 * @see <a
 *     href="https://gitlab.di.unimi.it/prog2/progetti/240916/-/blob/master/espressioni/3-Manipolazione.md?ref_type=heads#derivazione">Definizione
 *     di derivazione</a>
 */
public class DeriveVisitor implements Visitor {
  /** Il simbolo da derivare nell'espressione passata al visitor */
  private final Symbol derivSymbol;

  /**
   * Costruisce un visitatore per derivare un'espressione in base al simbolo specificato.
   *
   * @param derivSymbol il simbolo rispetto a cui derivare
   * @throws NullPointerException se {@code derivSymbol} è {@code null}
   */
  public DeriveVisitor(Symbol derivSymbol) {
    Objects.requireNonNull(derivSymbol, "DeriveVisitor.DeriveVisitor(Symbol): derivSymbol is null");
    this.derivSymbol = derivSymbol;
  }

  @Override
  public Expression visit(Frazione r) {
    Objects.requireNonNull(r, "DeriveVisitor.visit(Fraction): r is null");
    return Frazione.ZERO;
  }

  @Override
  public Expression visit(Symbol s) {
    Objects.requireNonNull(s, "DeriveVisitor.visit(Symbol): s is null");
    if (s.equals(derivSymbol)) return Frazione.UNO;
    return Frazione.ZERO;
  }

  @Override
  public Expression visit(Sum s) {
    Objects.requireNonNull(s, "DeriveVisitor.visit(Sum): s is null");
    List<Expression> derivates = new ArrayList<Expression>();
    for (Expression e : s.getOperands()) {
      derivates.add(e.accept(this));
    }

    return new Sum(derivates);
  }

  @Override
  public Expression visit(Product p) {
    Objects.requireNonNull(p, "DeriveVisitor.visit(Product): p is null");
    boolean allFraction = true;
    List<Expression> derivatesSum = new ArrayList<Expression>();
    List<Expression> pOperands = p.getOperands();
    for (int i = 0; i < pOperands.size(); i++) {
      if (pOperands.get(i).accept(new SimplifyVisitor()).getType() != ExpressionTypes.FRACTION)
        allFraction = false;
      Expression derivate = pOperands.get(i).accept(this);
      List<Expression> derivateProd = new ArrayList<Expression>();
      derivateProd.add(derivate);
      for (int j = 0; j < pOperands.size(); j++) {
        if (i != j) derivateProd.add(pOperands.get(j));
      }
      derivatesSum.add(new Product(derivateProd));
    }
    if (allFraction) return Frazione.ZERO;
    return new Sum(derivatesSum);
  }

  @Override
  public Expression visit(Pow e) {
    Objects.requireNonNull(e, "DeriveVisitor.visit(Pow): e is null");
    Frazione exp = e.getExp();
    Expression base = e.getBase();
    Frazione expDiff = exp.somma(Frazione.num(-1));
    Expression baseDerivate = base.accept(this);
    Pow eDiff = new Pow(base, expDiff);
    return new Product(List.of(exp, eDiff, baseDerivate));
  }
}
