/**
 * ControlFlow.g4
 * Context-Free Grammar for Control Flow Syntax Analyzer
 *
 * Supports:
 *   - if / if-else statements  (dangling-else resolved by nearest-match)
 *   - for loops
 *   - Nested and deeply nested structures
 *   - Block and single-line statement bodies
 *   - Basic expressions, variable declarations, method calls
 */
grammar ControlFlow;
// ═══════════════════════════════════════════════════════════════════════════════
//  PARSER RULES
// ═══════════════════════════════════════════════════════════════════════════════

/** Top-level rule: a program is zero or more statements. */
program
    : statement* EOF
    ;

/**
 * A statement is one of:
 *   - if / if-else
 *   - for loop
 *   - block  { ... }
 *   - variable declaration  (int x = 0;)
 *   - expression statement  (x = x + 1;)
 *   - empty statement       (;)
 */
statement
    : ifStmt        # IfStatement
    | forStmt       # ForStatement
    | block         # BlockStatement
    | varDeclStmt   # VarDeclStatement
    | exprStmt      # ExprStatement
    | emptyStmt     # EmptyStatement
    ;

/**
 * if ( condition ) thenBranch
 * if ( condition ) thenBranch else elseBranch
 *
 * The dangling-else problem is resolved automatically by ANTLR4:
 * it greedily associates 'else' with the nearest enclosing 'if'.
 */
ifStmt
    : IF LPAREN expr RPAREN statement (ELSE statement)?
    ;

/**
 * for ( init ; condition ; update ) body
 * Any of init / condition / update may be empty.
 */
forStmt
    : FOR LPAREN forInit SEMI expr? SEMI forUpdate RPAREN statement
    ;

/** Initializer part of a for-loop header. */
forInit
    : varDecl       # ForInitDecl
    | exprList      # ForInitExpr
    |               # ForInitEmpty
    ;

/** Update part of a for-loop header. */
forUpdate
    : exprList      # ForUpdateExpr
    |               # ForUpdateEmpty
    ;

/** Comma-separated list of expressions (used in for-update). */
exprList
    : expr (COMMA expr)*
    ;

/** Variable declaration statement: type id [= expr] ; */
varDeclStmt
    : varDecl SEMI
    ;

/** Core variable declaration (reused in for-init). */
varDecl
    : type ID (ASSIGN expr)?
    ;

/** Supported primitive / reference types. */
type
    : INT_TYPE      # IntType
    | DOUBLE_TYPE   # DoubleType
    | BOOLEAN_TYPE  # BooleanType
    | STRING_TYPE   # StringType
    ;

/** A brace-delimited block containing zero or more statements. */
block
    : LBRACE statement* RBRACE
    ;

/** An expression followed by a semicolon. */
exprStmt
    : expr SEMI
    ;

/** A lone semicolon — valid empty statement. */
emptyStmt
    : SEMI
    ;

// ─── Expressions (precedence encoded via separate alternatives) ────────────────

/**
 * Expression grammar with operator precedence (highest → lowest):
 *   1. Unary  !
 *   2. Multiplicative  * / %
 *   3. Additive  + -
 *   4. Relational  < > <= >=
 *   5. Equality  == !=
 *   6. Logical AND  &&
 *   7. Logical OR  ||
 *   8. Assignment  =
 *
 * ANTLR4 resolves left-recursion automatically.
 */
expr
    : NOT expr                              # NotExpr
    | expr (MUL | DIV | MOD) expr          # MulDivExpr
    | expr (ADD | SUB) expr                # AddSubExpr
    | expr (LT | GT | LE | GE) expr       # RelExpr
    | expr (EQ | NEQ) expr                 # EqExpr
    | expr AND expr                         # AndExpr
    | expr OR expr                          # OrExpr
    | ID ASSIGN expr                        # AssignExpr
    | ID LPAREN argList? RPAREN            # MethodCallExpr
    | LPAREN expr RPAREN                   # ParenExpr
    | ID                                    # IdExpr
    | INT_LITERAL                           # IntLiteralExpr
    | DOUBLE_LITERAL                        # DoubleLiteralExpr
    | BOOL_LITERAL                          # BoolLiteralExpr
    | STRING_LITERAL                        # StringLiteralExpr
    ;

/** Comma-separated arguments inside a method call. */
argList
    : expr (COMMA expr)*
    ;

// ═══════════════════════════════════════════════════════════════════════════════
//  LEXER RULES
// ═══════════════════════════════════════════════════════════════════════════════

// ─── Keywords ─────────────────────────────────────────────────────────────────
IF           : 'if' ;
ELSE         : 'else' ;
FOR          : 'for' ;
INT_TYPE     : 'int' ;
DOUBLE_TYPE  : 'double' ;
BOOLEAN_TYPE : 'boolean' ;
STRING_TYPE  : 'String' ;

// ─── Literals ─────────────────────────────────────────────────────────────────
BOOL_LITERAL    : 'true' | 'false' ;
INT_LITERAL     : [0-9]+ ;
DOUBLE_LITERAL  : [0-9]+ '.' [0-9]+ ;
STRING_LITERAL  : '"' ( ~["\\\r\n] | '\\' . )* '"' ;

// ─── Identifier (must come AFTER keywords) ────────────────────────────────────
ID : [a-zA-Z_][a-zA-Z_0-9]* ;

// ─── Arithmetic Operators ─────────────────────────────────────────────────────
ADD : '+' ;
SUB : '-' ;
MUL : '*' ;
DIV : '/' ;
MOD : '%' ;

// ─── Relational Operators ─────────────────────────────────────────────────────
EQ  : '==' ;
NEQ : '!=' ;
LE  : '<=' ;
GE  : '>=' ;
LT  : '<' ;
GT  : '>' ;

// ─── Logical Operators ────────────────────────────────────────────────────────
AND : '&&' ;
OR  : '||' ;
NOT : '!' ;

// ─── Assignment ───────────────────────────────────────────────────────────────
ASSIGN : '=' ;

// ─── Delimiters ───────────────────────────────────────────────────────────────
LPAREN : '(' ;
RPAREN : ')' ;
LBRACE : '{' ;
RBRACE : '}' ;
SEMI   : ';' ;
COMMA  : ',' ;

// ─── Skipped Tokens ───────────────────────────────────────────────────────────
WS            : [ \t\r\n]+           -> skip ;
LINE_COMMENT  : '//' ~[\r\n]*        -> skip ;
BLOCK_COMMENT : '/*' .*? '*/'        -> skip ;
