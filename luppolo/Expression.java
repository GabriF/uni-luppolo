package luppolo;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;
import java.util.Stack;
import luppolo.operations.Pow;
import luppolo.operations.Product;
import luppolo.operations.Sum;
import luppolo.terms.Frazione;
import luppolo.terms.Symbol;
import luppolo.visitors.SimplifyVisitor;
import luppolo.visitors.Visitor;

/*
 * MATERIALE EXTRADIDATTICO UTILIZZATO:
 * - https://refactoring.guru/design-patterns per chiarire alcuni concetti sui pattern
 * - Appunti del corso di altro studente per eventuali mancanze, imprecisioni o aggiornamenti degli argomenti trattati in PDJ ed EJ
 * - Confronto con studente (di altra Università) per l'implementazione del metodo Operation.compareTo
 */

/**
 * Interfaccia rappresentante un'espressione.
 *
 * <p>Un espressione ammette una relazione d'ordine totale, quindi implementa {@link Comparable}
 *
 * <p>Vedere {@link ExpressionTypes} per i dettagli su come estendere le espressioni aggiungendo un
 * nuovo nodo.
 *
 * @see <a
 *     href="https://gitlab.di.unimi.it/prog2/progetti/240916/-/tree/master/espressioni?ref_type=heads#le-espressioni-algebriche">Definizione
 *     di espressione</a>
 */
public interface Expression extends Comparable<Expression> {
  // visitor pattern

  /**
   * Accetta un visitatore {@code v}.
   *
   * <p>Accetta il visitatore {@code v}, ovvero restituisce il risultato dell'algoritmo implementato
   * dal visitatore {@code v} con input e sul tipo di {@code this}
   *
   * @param v il visitatore.
   * @return il risultato dell'algoritmo implementato dal visitatore {@code v} con input e sul tipo
   *     di {@code this}.
   */
  public Expression accept(Visitor v);

  // metodi astratti

  /**
   * Restituisce la posizione nella relazione d'ordine di {@code this}.
   *
   * @return la posizione nella relazione d'ordine di {@code this}.
   */
  public abstract int getOrder();

  /**
   * Restituisce una stringa contenente la rappresentazione ad albero dell'espressione
   *
   * @return la rappresentazione ad albero dell'espressione.
   * @see <a
   *     href="https://gitlab.di.unimi.it/prog2/progetti/240916/-/blob/master/espressioni/1-Rappresentazione.md?ref_type=heads#albero-testuale">Definizione
   *     di albero testuale</a>
   */
  public abstract String treeRepresentation();

  /**
   * Restituisce una stringa contenente la rappresentazione linearizzata dell'espressione.
   *
   * @return la rappresentazione lineare dell'espressione.
   * @see <a
   *     href="https://gitlab.di.unimi.it/prog2/progetti/240916/-/blob/master/espressioni/1-Rappresentazione.md?ref_type=heads#forma-linearizzata">Definizione
   *     di rappresentazione linearizzata</a>
   */
  public abstract String linearRepresentation();

  /**
   * Indica se {@code this} è una foglia dell'espressione.
   *
   * <p>Restituisce {@code true} se {@code this} è un nodo foglia, {@code false} altrimenti.
   *
   * @return {@code true} se {@code this} è una foglia, {@code false} altrimenti.
   */
  public abstract boolean isLeaf();

  /**
   * Compara due espressioni.
   *
   * <p>Restituisce un numero positivo, zero o un numero negativo rispettivamente se {@code this} è
   * maggiore, uguale o minore a {@code e}.
   *
   * @param e l'espressione da comparare a {@code this}.
   * @throws NullPointerException se {@code e} è {@code null}.
   * @return un numero positivo, zero o un numero negativo rispettivamente se {@code this} è
   *     maggiore, uguale o minore a {@code e}.
   */
  public abstract int compareTo(Expression e);

  /**
   * Restituisce il tipo dell'espressione radice enumerato da {@link ExpressionTypes}.
   *
   * @return il tipo dell'espressione radice enumerato da {@link ExpressionTypes}.
   */
  public abstract ExpressionTypes getType();

  // builders

  /**
   * Restituisce un'espressione costruita a partire dalla notazione polacca. {@code rep} deve essere
   * correttamente formattata.
   *
   * @param rep la stringa in formato polacco.
   * @return l'espressione a partire da {@code rep}.
   * @throws NullPointerException se {@code rep} è {@code null}.
   * @see <a
   *     href="https://gitlab.di.unimi.it/prog2/progetti/240916/-/blob/master/espressioni/2-Costruzione.md?ref_type=heads#notazione-polacca">Definizione
   *     di notazione polacca</a>
   */
  public static Expression polishBuilder(String rep) {
    Objects.requireNonNull(rep, "Expression.polishBuilder(String): rep is null");
    rep = (new StringBuilder(rep)).reverse().toString().trim(); // giro la stringa
    String[] elems = rep.split(" ");
    Stack<Expression> stack = new Stack<Expression>();

    for (String e : elems) {
      switch (e) {
        case "-":
          stack.push(
              new Sum(
                  List.of(stack.pop(), new Product(List.of(Frazione.numDen(-1, 1), stack.pop())))));
          break;
        case "+":
          stack.push(new Sum(List.of(stack.pop(), stack.pop())));
          break;
        case "*":
          stack.push(new Product(List.of(stack.pop(), stack.pop())));
          break;
        case "^":
          stack.push(new Pow(stack.pop(), (Frazione) stack.pop().accept(new SimplifyVisitor())));
          break;
        case "/":
          stack.push(
              new Product(List.of(stack.pop(), new Pow(stack.pop(), Frazione.numDen(-1, 1)))));
          break;
        default:
          Expression app = null;
          if (e.matches("[a-z]")) {
            app = new Symbol(e);
          } else {
            app = Frazione.numDen(Integer.parseInt(new String(new StringBuilder(e).reverse())), 1);
          }
          stack.push(app);
      }
    }

    return stack.pop();
  }

  /**
   * Restituisce un'espressione costruita a partire da un programma lineare.
   *
   * @param linearProgram lo stream di input da cui leggere il programma lineare.
   * @return l'espressione a partire da {@code linearProgram}.
   * @throws NullPointerException se {@code linearProgram} è {@code null}.
   * @see <a
   *     href="https://gitlab.di.unimi.it/prog2/progetti/240916/-/blob/master/espressioni/2-Costruzione.md?ref_type=heads#programmi-lineari">Definizione
   *     di programma lineare</a>
   */
  public static Expression linearBuilder(InputStream linearProgram) {
    Objects.requireNonNull(
        linearProgram, "Expression.linearBuilder(InputStream): linearProgram is null");
    List<Expression> exprs = new ArrayList<Expression>();
    Scanner scan = new Scanner(linearProgram);
    while (scan.hasNext()) {
      String raw = scan.nextLine().trim();
      String operation = String.valueOf(raw.charAt(0));
      if (operation.equals(".")) {
        String operand = raw.substring(2);
        if (operand.matches("[a-z]")) exprs.add(new Symbol(operand));
        else exprs.add(Frazione.num(Integer.parseInt(operand)));
      } else {
        // Estrae gli operandi come espressioni dalla lista
        String[] strOperands = raw.substring(2).split(" ");
        List<Expression> operands = new ArrayList<Expression>();
        for (String op : strOperands) {
          operands.add(exprs.get(Integer.parseInt(op)));
        }

        switch (operation) {
          case "+":
            exprs.add(new Sum(operands));
            break;
          case "*":
            exprs.add(new Product(operands));
            break;
          case "^":
            Expression base = operands.get(0);
            Expression exp = operands.get(1);
            for (Expression e : operands.subList(2, operands.size())) {
              exp = new Pow(exp, (Frazione) e.accept(new SimplifyVisitor()));
            }
            exprs.add(new Pow(base, (Frazione) exp.accept(new SimplifyVisitor())));
            break;
          case "-":
            List<Expression> subOperands = new ArrayList<Expression>();
            subOperands.add(operands.get(0));
            for (Expression e : operands.subList(1, operands.size())) {
              subOperands.add(new Product(List.of(e, Frazione.num(-1))));
            }
            exprs.add(new Sum(subOperands));
            break;
          case "/":
            List<Expression> divOperands = new ArrayList<Expression>();
            divOperands.add(operands.get(0));
            for (Expression e : operands.subList(1, operands.size())) {
              divOperands.add(new Pow(e, Frazione.num(-1)));
            }
            exprs.add(new Product(divOperands));
            break;
          default:
            break;
        }
      }
    }
    scan.close();

    return exprs.get(exprs.size() - 1);
  }
}
