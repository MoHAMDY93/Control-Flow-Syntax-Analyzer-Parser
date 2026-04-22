# Control Flow Syntax Analyzer & Parser

A compiler front-end system that performs **lexical analysis**, **syntax validation**, and **AST construction** for structured programming control-flow constructs using **ANTLR4** and **Java**.

---

## Supported Constructs

| Construct         | Example                              |
|-------------------|--------------------------------------|
| `if`              | `if (x > 0) x = 1;`                 |
| `if-else`         | `if (x > 0) { … } else { … }`       |
| `for`             | `for (int i=0; i<n; i=i+1) { … }`   |
| Nested structures | `if` inside `for`, `for` inside `if` |
| Empty blocks      | `if (true) { }` or `for(;;) ;`       |
| Variable decl.    | `int x = 5;`                         |
| Expressions       | Arithmetic, relational, logical, assignment |

---

## Project Structure

```
ControlFlowParser/
├── pom.xml                          Maven build file
├── build.sh                         Convenience build/run script
├── README.md
│
├── src/
│   ├── main/
│   │   ├── antlr4/
│   │   │   └── ControlFlow.g4       ← Grammar (CFG definition)
│   │   └── java/
│   │       ├── Main.java            ← Entry point
│   │       ├── ASTNode.java         ← AST node class
│   │       ├── ASTBuilderVisitor.java  ← Parse-tree → AST visitor
│   │       └── SyntaxErrorListener.java ← Custom error collector
│   └── test/
│       ├── test1_simple_if.cf
│       ├── test2_if_else.cf
│       ├── test3_for_loop.cf
│       ├── test4_nested.cf
│       ├── test5_empty_blocks.cf
│       ├── test6_dangling_else.cf
│       └── test7_syntax_errors.cf
```

---

## Prerequisites

| Tool        | Minimum version |
|-------------|----------------|
| Java (JDK)  | 11             |
| Maven       | 3.6            |

ANTLR4 is downloaded automatically by Maven — no manual installation needed.

---

## Build & Run

### Quick start (build + run all tests)
```bash
chmod +x build.sh
./build.sh run
```

### Build only
```bash
./build.sh
# or
mvn package
```

### Run on a specific file
```bash
java -jar target/ControlFlowParser-1.0.0.jar src/test/test4_nested.cf
```

### Run without a file (built-in demo)
```bash
java -jar target/ControlFlowParser-1.0.0.jar
```

---

## Output Format

For each source file the program prints three sections:

### 1. Token List (Lexical Analysis)
```
══════════════════════════════════════════
  TOKENS
══════════════════════════════════════════
  [  0] INT_TYPE             → "int"
  [  1] ID                   → "x"
  [  2] ASSIGN               → "="
  [  3] INT_LITERAL          → "5"
  [  4] SEMI                 → ";"
  ...
```

### 2. Syntax Validation
```
══════════════════════════════════════════
  SYNTAX VALIDATION
══════════════════════════════════════════
  ✓  No syntax errors detected. Source is syntactically valid.
```
Or, on failure:
```
──────────────────────────────────────────
 SYNTAX ERRORS  (2 found)
──────────────────────────────────────────
  [Line 2, Col 4] missing ';' at 'if'
  [Line 2, Col 7] missing '(' at '>'
```

### 3. Abstract Syntax Tree
```
══════════════════════════════════════════
  ABSTRACT SYNTAX TREE (AST)
══════════════════════════════════════════
Program
├── VarDecl
│   ├── Type [int]
│   ├── Identifier [x]
│   └── Initializer
│       └── IntLiteral [5]
├── IfStatement
│   ├── Condition
│   │   └── BinaryOp [>]
│   │       ├── Identifier [x]
│   │       └── IntLiteral [0]
│   ├── Then
│   │   └── Block
│   │       └── ExprStatement
│   │           └── Assignment
│   │               ├── Identifier [x]
│   │               └── BinaryOp [+]
│   │                   ├── Identifier [x]
│   │                   └── IntLiteral [1]
│   └── Else
│       └── Block
│           └── ExprStatement
│               └── Assignment
│                   ├── Identifier [x]
│                   └── IntLiteral [0]
└── ForLoop
    ├── Init
    │   └── VarDecl
    │       ├── Type [int]
    │       └── Identifier [i]
    │           └── Initializer
    │               └── IntLiteral [0]
    ├── Condition
    │   └── BinaryOp [<]
    │       ├── Identifier [i]
    │       └── IntLiteral [5]
    ├── Update
    │   └── Assignment
    │       ├── Identifier [i]
    │       └── BinaryOp [+]
    │           ├── Identifier [i]
    │           └── IntLiteral [1]
    └── Body
        └── Block
            └── ...
```

---

## Grammar Design (CFG)

The grammar is defined in `src/main/antlr4/ControlFlow.g4`.

### Key rules

```
program   → statement*
statement → ifStmt | forStmt | block | varDeclStmt | exprStmt | emptyStmt
ifStmt    → 'if' '(' expr ')' statement ('else' statement)?
forStmt   → 'for' '(' forInit ';' expr? ';' forUpdate ')' statement
block     → '{' statement* '}'
```

### Dangling-Else Resolution

ANTLR4 resolves the dangling-else problem via **greedy matching**: the optional `else` alternative is taken whenever an `else` token is present, so it binds to the nearest enclosing `if`. This matches the behaviour of C, Java, and most C-family languages.

---

## Key Design Decisions

| Decision | Rationale |
|----------|-----------|
| Visitor pattern for AST | Cleanly separates grammar from tree-building logic |
| Labeled grammar alternatives (`# LabelName`) | ANTLR4 generates one `visitXxx` per alternative instead of one per rule, giving finer-grained AST control |
| Fat JAR via maven-shade | Single `java -jar` command, no classpath hassle |
| Custom `SyntaxErrorListener` | Collects all errors before reporting rather than printing to stderr mid-stream |

---

## Test Cases

| File | Tests |
|------|-------|
| `test1_simple_if.cf` | Single-line if body, no else |
| `test2_if_else.cf` | Block if-else |
| `test3_for_loop.cf` | Standard for loop with all three parts |
| `test4_nested.cf` | for inside if, if-else inside for, 3 levels deep |
| `test5_empty_blocks.cf` | Empty `{}`, empty `for(;;)`, lone `;` |
| `test6_dangling_else.cf` | Dangling-else bound to nearest if |
| `test7_syntax_errors.cf` | Missing `;` and `(` — verifies error reporting |
