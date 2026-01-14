package luppolo.visitors;

import java.util.ArrayList;
import java.util.Collections;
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
 * Visitatore che implementa l'espansione.
 *
 * @see <a
 *     href="https://gitlab.di.unimi.it/prog2/progetti/240916/-/blob/master/espressioni/3-Manipolazione.md?ref_type=heads#espansione">Definizione
 *     di espansione</a>
 */
public class ExpandVisitor implements Visitor {
  @Override
  public Expression visit(Frazione r) {
    Objects.requireNonNull(r, "ExpandVisitor.visit(Fraction): r is null");
    return r;
  }

  @Override
  public Expression visit(Symbol s) {
    Objects.requireNonNull(s, "ExpandVisitor.visit(Symbol): s is null");
    return s;
  }

  @Override
  public Expression visit(Sum s) {
    Objects.requireNonNull(s, "ExpandVisitor.visit(Sum): s is null");
    // I nodi addizione non vengono ulteriormente modificati (ossia sono espansi
    // come somma dell'espansione dei propri addendi)
    List<Expression> expandedOperands = new ArrayList<Expression>();
    for (Expression e : s.getOperands()) {
      expandedOperands.add(e.accept(this));
    }
    return new Sum(expandedOperands);
  }

  @Override
  public Expression visit(Product p) {
    Objects.requireNonNull(p, "ExpandVisitor.visit(Product): p is null");
    List<Expression> expandedOperands = new ArrayList<Expression>();

    // 1 : espansione dei sottoalberi
    for (Expression e : p.getOperands()) {
      expandedOperands.add(e.accept(this));
    }

    // 2 : si dividono i fattori in due espressioni: la prima corrispondente
    // all'espansione del prodotto di tutti i fattori tranne l'ultimo e la seconda
    // dall'ultimo fattore
    Expression first = null;
    if (expandedOperands.size() > 2) {
      first = (new Product(expandedOperands.subList(0, expandedOperands.size() - 1))).accept(this);
    } else {
      first = expandedOperands.get(0);
    }
    Expression last = expandedOperands.get(expandedOperands.size() - 1);

    // 3 : a questo punto si procede componendo le due espressioni:
    // se almeno una delle due è una addizione, si applica la proprietà
    // distributiva;
    // se nessuna delle due è una addizione, si raccolgono in una unica
    // moltiplicazione
    // i fattori delle due sottoespressioni;
    // se sono entrambe somme si applica (a + b) * (c + d) = ac + ad + bc + bd
    ExpressionTypes firstType = first.getType();
    ExpressionTypes lastType = last.getType();
    if (firstType == ExpressionTypes.SUM && lastType != ExpressionTypes.SUM) {
      return applyDistributiveProdToSum((Sum) first, last);
    } else if (firstType != ExpressionTypes.SUM && lastType == ExpressionTypes.SUM) {
      return applyDistributiveProdToSum((Sum) last, first);
    } else if (firstType == ExpressionTypes.SUM && lastType == ExpressionTypes.SUM) {
      Sum firstSum = (Sum) first;
      Sum lastSum = (Sum) last;
      List<Expression> sumOperands = new ArrayList<Expression>();
      for (Expression e0 : firstSum.getOperands()) {
        for (Expression e1 : lastSum.getOperands()) {
          sumOperands.add(new Product(List.of(e0, e1)));
        }
      }
      return new Sum(sumOperands);
    } else { // nessuna delle due è un'addizione
      /*
        List<Expression> operands = new ArrayList<Expression>();
        if (first.isLeaf() || firstType == ExpressionTypes.POW) {
          operands.add(first);
        } else {
          operands.addAll(((Product) first).getOperands());
        }
        if (last.isLeaf() || lastType == ExpressionTypes.POW) {
          operands.add(last);
        } else {
          operands.addAll(((Product) last).getOperands());
        }

        return new Product(operands);
      */
      return new Product(expandedOperands);
    }
  }

  /**
   * Calcola l'espressione ottenuta applicando la distributiva del prodotto rispetto alla somma
   *
   * @param e0 la somma
   * @param e1 l'espressione che moltiplica {@code e0} su cui calcola la distributiva
   * @return l'espressione ottenuta applicando la distributiva del prodotto rispetto alla somma
   *     {@code e0}
   * @throws NullPointerException se {@code e0} è {@code null} oppure se {@code e1} è {@code null}
   */
  private Expression applyDistributiveProdToSum(Sum e0, Expression e1) {
    Objects.requireNonNull(e0, "ExpandVisitor.visit(Sum, Expression): e0 is null");
    Objects.requireNonNull(e1, "ExpandVisitor.visit(Sum, Expression): e1 is null");
    List<Expression> sumOperands = new ArrayList<Expression>();
    for (Expression e : e0.getOperands()) {
      sumOperands.add(new Product(List.of(e, e1)));
    }
    return new Sum(sumOperands);
  }

  @Override
  public Expression visit(Pow e) {
    Objects.requireNonNull(e, "ExpandVisitor.visit(Pow): e is null");
    // Se l'esponente è 0 la potenza viene espansa come 1...
    if (e.getExp().equals(Frazione.ZERO)) return Frazione.UNO;
    // 1 : espansione dei sottoalberi (solo la base)
    Expression baseExpanded = e.getBase().accept(this);
    // ...se l'esponente è 1 come l'espansione della base.
    if (e.getExp().equals(Frazione.UNO)) return baseExpanded;

    // 2 : I nodi potenza con esponente p/q vengono espansi come l'espansione del
    // prodotto della base per se stessa ∣p∣ volte, elevata a (p/|p|)/q
    int absP = Math.abs(e.getExp().num());
    if (absP != 1) { // se il numeratore dell'esponente è uno non devo fare un nuovo prodotto
      List<Expression> operands = Collections.nCopies(absP, baseExpanded);
      baseExpanded = new Product(operands).accept(this);
    }
    Frazione exp = Frazione.numDen(((int) Math.signum(e.getExp().num())), e.getExp().den());
    if (exp.equals(Frazione.UNO)) return baseExpanded;
    else return new Pow(baseExpanded, exp);
  }
}
