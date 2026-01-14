package luppolo.visitors;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import luppolo.Expression;
import luppolo.ExpressionTypes;
import luppolo.operations.Pow;
import luppolo.operations.Product;
import luppolo.operations.Sum;
import luppolo.terms.Frazione;
import luppolo.terms.Symbol;

/**
 * Visitatore che implementa la semplificazione.
 *
 * @see <a
 *     href="https://gitlab.di.unimi.it/prog2/progetti/240916/-/blob/master/espressioni/3-Manipolazione.md?ref_type=heads#semplificazione">Definizione
 *     di semplificazione</a>
 */
public class SimplifyVisitor implements Visitor {
  @Override
  public Expression visit(Frazione r) {
    Objects.requireNonNull(r, "SimplifyVisitor.visit(Fraction): r is null");
    return r;
  }

  @Override
  public Expression visit(Symbol s) {
    Objects.requireNonNull(s, "SimplifyVisitor.visit(Symbol): s is null");
    return s;
  }

  @Override
  public Expression visit(Sum s) {
    Objects.requireNonNull(s, "SimplifyVisitor.visit(Sum): s is null");
    // 1 : calcola i nodi razionali
    // 2 : semplifica i sottoalberi
    // assumo tutti razionali e ne calcolo la somma, se trovo un nodo non
    // razionale inizio a semplificare
    boolean rational = true;
    Frazione result = Frazione.ZERO;
    List<Expression> simplifiedOperands = new ArrayList<Expression>();
    for (Expression e : s.getOperands()) {
      if (rational && e.getType() == ExpressionTypes.FRACTION) {
        result = result.somma((Frazione) e);
        // operazione per aggiungere i nodi razionali agli operandi
        // così da non perderli se ne trovassi uno non razionale
        simplifiedOperands.add(e);
      } else {
        rational = false;
        simplifiedOperands.add(e.accept(this));
      }
    }
    if (rational) return result;
    // 3 : tutti i fattori che sono a loro volta addizzioni sono sostituiti dai
    // propri fattori
    List<Expression> simplifiedCopy = List.copyOf(simplifiedOperands);
    simplifiedOperands.clear();
    for (Expression e : simplifiedCopy) {
      if (e.getType() == ExpressionTypes.SUM) {
        simplifiedOperands.addAll(((Sum) e).getOperands());
      } else {
        simplifiedOperands.add(e);
      }
    }

    // 4 : si raccolgono i termini razionali in un unico termine razionale
    // 5 : si raccolgono i termini non razionali identici (a meno di un fattore
    // moltiplicativo razionale) sostituendoli con il prodotto dato dalla somma dei
    // fattori moltiplicativi
    Map<Expression, Frazione> nonRationalCounter = new HashMap<Expression, Frazione>();
    Frazione rationalCounter = Frazione.ZERO;
    for (Expression e : simplifiedOperands) {
      if (e.getType() == ExpressionTypes.FRACTION) {
        rationalCounter = rationalCounter.somma((Frazione) e);
      } else {
        Frazione factor = Frazione.UNO;
        if (e.getType() == ExpressionTypes.PRODUCT) {
          Product prodE = (Product) e;
          List<Expression> prodEOperands = prodE.getOperands();
          Expression first = prodEOperands.get(0);
          if (first.getType() == ExpressionTypes.FRACTION) {
            factor = (Frazione) first;
            prodEOperands = prodEOperands.subList(1, prodEOperands.size());
          }
          e = prodEOperands.size() > 1 ? new Product(prodEOperands) : prodEOperands.get(0);
        }
        if (nonRationalCounter.containsKey(e)) factor = factor.somma(nonRationalCounter.get(e));
        nonRationalCounter.put(e, factor);
      }
    }
    simplifiedOperands.clear();
    // se i razionali fanno zero e i non razionali sono vuoti allora è l'espressione
    // zero
    // se i razionali fanno zero e i non razionali non sono vuoti allora riempie
    // solo con i razionali
    if (rationalCounter.equals(Frazione.ZERO) && nonRationalCounter.size() == 0)
      return Frazione.ZERO;
    else if (!rationalCounter.equals(Frazione.ZERO)) simplifiedOperands.add(rationalCounter);
    // aggiunge i non razionali
    for (Expression e : nonRationalCounter.keySet()) {
      Frazione exp = nonRationalCounter.get(e);
      if (exp.equals(Frazione.UNO)) simplifiedOperands.add(e);
      else simplifiedOperands.add(new Product(List.of(e, exp)).accept(this));
    }

    if (simplifiedOperands.size() == 1) return simplifiedOperands.get(0); // un solo membro
    else return new Sum(simplifiedOperands);
  }

  @Override
  public Expression visit(Product p) {
    Objects.requireNonNull(p, "SimplifyVisitor.visit(Product): p is null");
    // 1 : calcola i nodi razionali
    // 2 : semplifica i sottoalberi
    // assumo tutti razionali e ne calcolo il prodotto, se trovo un nodo non
    // razionale inizio a semplificare
    boolean rational = true;
    Frazione result = Frazione.UNO;
    List<Expression> simplifiedOperands = new ArrayList<Expression>();
    for (Expression e : p.getOperands()) {
      if (rational && e.getType() == ExpressionTypes.FRACTION) {
        result = result.prodotto((Frazione) e);
        // operazione per aggiungere i nodi razionali agli operandi
        // così da non perderli se ne trovassi uno non razionale
        simplifiedOperands.add(e);
      } else {
        rational = false;
        simplifiedOperands.add(e.accept(this));
      }
    }
    if (rational) return result;

    // 3 : tutti i fattori che sono a loro volta moltiplicazioni sono sostituiti dai
    // propri fattori
    List<Expression> simplifiedCopy = List.copyOf(simplifiedOperands);
    simplifiedOperands.clear();
    for (Expression e : simplifiedCopy) {
      if (e.getType() == ExpressionTypes.PRODUCT) {
        simplifiedOperands.addAll(((Product) e).getOperands());
      } else {
        simplifiedOperands.add(e);
      }
    }

    // 4 : si raccolgono i fattori non razionali identici sostituendoli con la
    // potenza data dalla somma dei loro esponenti
    Map<Expression, Frazione> nonRationalCounter = new HashMap<Expression, Frazione>();
    for (Expression e : simplifiedOperands) {
      Frazione exp = Frazione.UNO;
      if (e.getType() == ExpressionTypes.POW) {
        exp = ((Pow) e).getExp();
        e = ((Pow) e).getBase();
      }
      if (nonRationalCounter.containsKey(e)) exp = exp.somma(nonRationalCounter.get(e));
      nonRationalCounter.put(e, exp);
    }
    // 5 : si raccolgono i fattori razionali in un unico fattore razionale
    Frazione rationalCounter = Frazione.UNO;
    for (Expression e : List.copyOf(nonRationalCounter.keySet())) {
      if (e.getType() == ExpressionTypes.FRACTION) {
        Expression eValue = (new Pow(e, nonRationalCounter.get(e))).accept(new SimplifyVisitor());
        if (eValue.getType() == ExpressionTypes.FRACTION) {
          rationalCounter = rationalCounter.prodotto((Frazione) eValue);
          nonRationalCounter.remove(e);
        }
      }
    }
    simplifiedOperands.clear();
    if (rationalCounter.equals(Frazione.ZERO)) // se i razionali fanno zero, l'espressione è zero
    return Frazione.ZERO;
    else if (!rationalCounter.equals(
        Frazione.UNO)) // se i razionali non fanno uno, li aggiungo agli operandi
    simplifiedOperands.add(rationalCounter);
    // aggiungo i non razionali
    for (Expression e : nonRationalCounter.keySet()) {
      Frazione exp = nonRationalCounter.get(e);
      if (exp.equals(Frazione.UNO)) simplifiedOperands.add(e);
      else simplifiedOperands.add(new Pow(e, exp));
    }
    if (simplifiedOperands.size() == 0) return rationalCounter;
    else if (simplifiedOperands.size() < 2) return simplifiedOperands.get(0);
    return new Product(simplifiedOperands);
  }

  @Override
  public Expression visit(Pow e) {
    Objects.requireNonNull(e, "SimplifyVisitor.visit(Pow): e is null");
    // 1 : calcolo i nodi razionali
    if (e.getBase().getType() == ExpressionTypes.FRACTION) {
      try {
        return ((Frazione) e.getBase()).eleva(e.getExp());
      } catch (IllegalArgumentException exc) {
        return e;
      }
    }

    // 2 : semplifico i sotto-alberi
    // l'esponente è sempre una frazione quindi semplifico solo la base
    Expression base = e.getBase().accept(this);
    Frazione exp = e.getExp();

    // 3 : se la base è una potenza c^d si procede considerando come base c e come
    // esponente d * e.exp
    if (base.getType() == ExpressionTypes.POW) {
      Frazione expBase = ((Pow) base).getExp();
      base = ((Pow) base).getBase();
      exp = exp.prodotto(expBase);
    }

    // 4 : se l'esponente è 1 il risultato della semplificazione è la base
    if (exp.equals(Frazione.UNO)) return base;

    // 5 : caso base razionale
    if (base.getType() == ExpressionTypes.FRACTION) {
      try {
        return ((Frazione) base).eleva(exp);
      } catch (IllegalArgumentException exc) {
        throw exc;
        // throw new IllegalArgumentException("SimplifyVisitor.visit(Pow): 0^0");
      }
    }

    // 6 : arrivati a questo punto, se l'esponente è 0 (forma di indeterminazione
    // b^0) si segnala un errore
    if (exp.equals(Frazione.ZERO))
      throw new IllegalArgumentException("SimplifyVisitor.visit(Pow): b^0");

    // 7 : altrimenti il risultato della semplificazione è la base all'esponente
    return new Pow(base, exp);
  }
}
