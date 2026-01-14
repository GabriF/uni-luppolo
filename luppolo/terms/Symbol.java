package luppolo.terms;

import java.util.Objects;
import luppolo.Expression;
import luppolo.ExpressionTypes;
import luppolo.visitors.Visitor;

/**
 * Classe immutabile che rappresenta un simbolo appartenente all'alfabeto {@literal \(\{a, \cdots,
 * z\}\)}.
 */
public class Symbol implements Term {
  /** Costante contenente il tipo dell'espressione. */
  private static final ExpressionTypes TYPE = ExpressionTypes.SYMBOL;

  /** Il simbolo che rappresenta la classe. */
  private char symbol;

  /**
   * Costruisce un simbolo col carattere specificato.
   *
   * @param symbol una stringa di un solo carattere, il simbolo da rappresentare.
   * @throws IllegalArgumentException se {@code symbol} non contiene esattamente un carattere o non
   *     appartiene a {@literal \(\{a, \cdots, z\}\)}.
   * @throws NullPointerException se {@code symbol} è {@code null}.
   */
  public Symbol(String symbol) {
    Objects.requireNonNull(symbol, "Symbol.Symbol(String): symbol is null");
    if (!(symbol.length() == 1))
      throw new IllegalArgumentException("Symbol: symbol must have only one character");
    char c = symbol.charAt(0);
    if (c < 'a' || c > 'z')
      throw new IllegalArgumentException("Symbol: " + c + " is not a valid symbol");
    this.symbol = c;

    assert repOk();
  }

  /**
   * Restituisce il simbolo rappresentato {@code this}.
   *
   * @return il simbolo rappresentato da {@code this}.
   */
  public String getSymbol() {
    return String.valueOf(symbol);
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
  public int compareTo(Expression e) {
    Objects.requireNonNull(e, "Symbol.compareTo(Expression): e is null");
    if (this.getClass() != e.getClass()) return this.getOrder() - e.getOrder();
    return this.symbol - ((Symbol) e).symbol;
  }

  @Override
  public Expression accept(Visitor v) {
    return v.visit(this);
  }

  @Override
  public boolean equals(Object o) {
    if (o instanceof Symbol) {
      return ((Symbol) o).symbol == this.symbol;
    }
    return false;
  }

  @Override
  public int hashCode() {
    return Objects.hash(symbol);
  }

  // AF_Symbol(c) = x appartenente a {a, ..., z}
  @Override
  public String toString() {
    return String.valueOf(symbol);
  }

  /**
   * Verifica l'invariante di rappresentazione.
   *
   * <p>I_Symbol(c) = c.symbol appartiene a {a, ..., z}
   *
   * @return {@code true} se l'invariante di rappresentazione è soddisfatto, {@code false}
   *     altrimenti.
   */
  private boolean repOk() {
    return symbol >= 'a' && symbol <= 'z';
  }
}
