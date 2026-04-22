package org.example;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

import java.util.ArrayList;
import java.util.List;

/**
 * SyntaxErrorListener.java
 *
 * A custom ANTLR error listener that collects syntax errors into a list
 * instead of writing directly to stderr.  This lets Main.java decide how
 * to display them and whether to abort AST construction.
 */
public class SyntaxErrorListener extends BaseErrorListener {

    /** Immutable snapshot of one syntax error. */
    public static class SyntaxError {
        public final int    line;
        public final int    charPositionInLine;
        public final String message;

        public SyntaxError(int line, int charPositionInLine, String message) {
            this.line               = line;
            this.charPositionInLine = charPositionInLine;
            this.message            = message;
        }

        @Override
        public String toString() {
            return String.format("  [Line %d, Col %d] %s", line, charPositionInLine + 1, message);
        }
    }

    private final List<SyntaxError> errors = new ArrayList<>();

    // ─── ANTLR callback ───────────────────────────────────────────────────────

    @Override
    public void syntaxError(Recognizer<?, ?> recognizer,
                            Object           offendingSymbol,
                            int              line,
                            int              charPositionInLine,
                            String           msg,
                            RecognitionException e) {
        errors.add(new SyntaxError(line, charPositionInLine, msg));
    }

    // ─── Accessors ────────────────────────────────────────────────────────────

    /** Returns true if at least one error was recorded. */
    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    /** Returns the collected errors in order of occurrence. */
    public List<SyntaxError> getErrors() {
        return errors;
    }

    /** Prints all errors to stdout with a header. */
    public void printErrors() {
        System.out.println("──────────────────────────────────────────");
        System.out.println(" SYNTAX ERRORS  (" + errors.size() + " found)");
        System.out.println("──────────────────────────────────────────");
        for (SyntaxError err : errors) {
            System.out.println(err);
        }
    }
}