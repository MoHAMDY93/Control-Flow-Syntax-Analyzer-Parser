package org.example;

import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ParseTree;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Main.java
 *
 * Entry point for the Control Flow Syntax Analyzer & Parser.
 *
 * Usage:
 *   java -cp target/classes:lib/* Main <source-file>
 *
 * Pipeline:
 *   Source File
 *       │
 *       ▼
 *   Lexical Analysis  (ControlFlowLexer)
 *       │  Tokens
 *       ▼
 *   Syntax Analysis   (ControlFlowParser)
 *       │  Parse Tree
 *       ▼
 *   Validation        (SyntaxErrorListener)
 *       │
 *       ▼
 *   AST Construction  (ASTBuilderVisitor)
 *       │
 *       ▼
 *   Output (token list · error report · AST)
 */
public class Main {

    public static void main(String[] args) throws IOException {

        // ── 1. Resolve input ─────────────────────────────────────────────────
        String sourceFile;
        if (args.length < 1) {
            System.out.println("Usage: java Main <source-file>");
            System.out.println("No file provided — using built-in demo input.\n");
            sourceFile = null;
        } else {
            sourceFile = args[0];
        }

        String sourceCode;
        if (sourceFile != null) {
            sourceCode = new String(Files.readAllBytes(Paths.get(sourceFile)));
        } else {
            // Built-in demo used when no file is supplied
            sourceCode =
                    "int x = 0;\n" +
                            "if (x < 10) {\n" +
                            "    x = x + 1;\n" +
                            "} else {\n" +
                            "    x = 0;\n" +
                            "}\n" +
                            "for (int i = 0; i < 5; i = i + 1) {\n" +
                            "    if (i == 3) {\n" +
                            "        x = x + i;\n" +
                            "    }\n" +
                            "}\n";
        }

        printBanner("SOURCE CODE");
        System.out.println(sourceCode);

        // ── 2. Lexical Analysis ──────────────────────────────────────────────
        CharStream input = CharStreams.fromString(sourceCode);

        ControlFlowLexer lexer = new ControlFlowLexer(input);
        // Attach custom error listener to lexer as well
        SyntaxErrorListener lexerErrorListener = new SyntaxErrorListener();
        lexer.removeErrorListeners();
        lexer.addErrorListener(lexerErrorListener);

        CommonTokenStream tokens = new CommonTokenStream(lexer);
        tokens.fill();  // force full tokenization

        printBanner("TOKENS");
        printTokens(tokens, lexer);

        if (lexerErrorListener.hasErrors()) {
            printBanner("LEXER ERRORS");
            lexerErrorListener.printErrors();
            System.out.println("\nAnalysis aborted due to lexer errors.");
            System.exit(1);
        }

        // ── 3. Syntax Analysis (Parsing) ─────────────────────────────────────
        ControlFlowParser parser = new ControlFlowParser(tokens);

        // Replace default error listener with our custom one
        SyntaxErrorListener parserErrorListener = new SyntaxErrorListener();
        parser.removeErrorListeners();
        parser.addErrorListener(parserErrorListener);

        ParseTree tree = parser.program();   // start rule

        // ── 4. Validation Report ─────────────────────────────────────────────
        printBanner("SYNTAX VALIDATION");
        if (parserErrorListener.hasErrors()) {
            parserErrorListener.printErrors();
            System.out.println("\n✗  Source code contains syntax errors. AST will not be generated.");
            System.exit(1);
        } else {
            System.out.println("  ✓  No syntax errors detected. Source is syntactically valid.");
        }

        // ── 5. AST Construction ──────────────────────────────────────────────
        ASTBuilderVisitor builder = new ASTBuilderVisitor();
        ASTNode ast = builder.visit(tree);

        printBanner("ABSTRACT SYNTAX TREE (AST)");
        if (ast != null) {
            ast.printTree();
        } else {
            System.out.println("  (empty program)");
        }

        System.out.println("\n══════════════════════════════════════════");
        System.out.println("  Analysis complete.");
        System.out.println("══════════════════════════════════════════\n");
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    /** Prints a section header. */
    private static void printBanner(String title) {
        System.out.println("\n══════════════════════════════════════════");
        System.out.printf ("  %s%n", title);
        System.out.println("══════════════════════════════════════════");
    }

    /**
     * Prints each token with its index, type name, and text.
     * Skips EOF for brevity.
     */
    private static void printTokens(CommonTokenStream tokens, ControlFlowLexer lexer) {
        String[] tokenNames = lexer.getRuleNames();
        int index = 0;
        for (Token token : tokens.getTokens()) {
            if (token.getType() == Token.EOF) continue;

            String typeName;
            int type = token.getType();
            // getVocabulary().getSymbolicName gives the lexer rule name
            typeName = lexer.getVocabulary().getSymbolicName(type);
            if (typeName == null) typeName = "UNKNOWN";

            System.out.printf("  [%3d] %-20s → \"%s\"%n",
                    index++,
                    typeName,
                    token.getText().replace("\n", "\\n").replace("\r", "\\r"));
        }
    }
}