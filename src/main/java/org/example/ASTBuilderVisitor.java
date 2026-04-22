package org.example;

/**
 * ASTBuilderVisitor.java
 *
 * A visitor that walks the ANTLR parse tree produced by ControlFlowParser
 * and builds a custom AST made of ASTNode objects.
 *
 * Each visitXxx method corresponds to a grammar rule (or labeled alternative)
 * and returns an ASTNode that represents that construct.
 */
public class ASTBuilderVisitor extends ControlFlowBaseVisitor<ASTNode> {

    // ═══════════════════════════════════════════════════════════════════════════
    //  TOP-LEVEL
    // ═══════════════════════════════════════════════════════════════════════════

    @Override
    public ASTNode visitProgram(ControlFlowParser.ProgramContext ctx) {
        ASTNode node = new ASTNode("Program");
        for (ControlFlowParser.StatementContext stmt : ctx.statement()) {
            node.addChild(visit(stmt));
        }
        return node;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  STATEMENTS  (labeled alternatives of 'statement')
    // ═══════════════════════════════════════════════════════════════════════════

    @Override
    public ASTNode visitIfStatement(ControlFlowParser.IfStatementContext ctx) {
        return visit(ctx.ifStmt());
    }

    @Override
    public ASTNode visitForStatement(ControlFlowParser.ForStatementContext ctx) {
        return visit(ctx.forStmt());
    }

    @Override
    public ASTNode visitBlockStatement(ControlFlowParser.BlockStatementContext ctx) {
        return visit(ctx.block());
    }

    @Override
    public ASTNode visitVarDeclStatement(ControlFlowParser.VarDeclStatementContext ctx) {
        return visit(ctx.varDeclStmt());
    }

    @Override
    public ASTNode visitExprStatement(ControlFlowParser.ExprStatementContext ctx) {
        return visit(ctx.exprStmt());
    }

    @Override
    public ASTNode visitEmptyStatement(ControlFlowParser.EmptyStatementContext ctx) {
        return new ASTNode("EmptyStatement");
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  IF STATEMENT
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Builds:
     *   IfStatement
     *   ├── Condition
     *   │   └── <expr>
     *   ├── Then
     *   │   └── <statement>
     *   └── Else          (only when else-branch exists)
     *       └── <statement>
     */
    @Override
    public ASTNode visitIfStmt(ControlFlowParser.IfStmtContext ctx) {
        ASTNode node = new ASTNode("IfStatement");

        // Condition
        ASTNode condition = new ASTNode("Condition");
        condition.addChild(visit(ctx.expr()));
        node.addChild(condition);

        // Then branch (statement(0))
        ASTNode thenBranch = new ASTNode("Then");
        thenBranch.addChild(visit(ctx.statement(0)));
        node.addChild(thenBranch);

        // Else branch (statement(1)) — optional
        if (ctx.ELSE() != null) {
            ASTNode elseBranch = new ASTNode("Else");
            elseBranch.addChild(visit(ctx.statement(1)));
            node.addChild(elseBranch);
        }

        return node;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  FOR STATEMENT
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Builds:
     *   ForLoop
     *   ├── Init
     *   │   └── <forInit>
     *   ├── Condition
     *   │   └── <expr>   (may be absent → empty Condition node)
     *   ├── Update
     *   │   └── <forUpdate>
     *   └── Body
     *       └── <statement>
     */
    @Override
    public ASTNode visitForStmt(ControlFlowParser.ForStmtContext ctx) {
        ASTNode node = new ASTNode("ForLoop");

        // Init
        ASTNode init = new ASTNode("Init");
        if (ctx.forInit() != null) {
            ASTNode initChild = visit(ctx.forInit());
            if (initChild != null) init.addChild(initChild);
        }
        node.addChild(init);

        // Condition (optional expr)
        ASTNode cond = new ASTNode("Condition");
        if (ctx.expr() != null) {
            cond.addChild(visit(ctx.expr()));
        }
        node.addChild(cond);

        // Update
        ASTNode update = new ASTNode("Update");
        if (ctx.forUpdate() != null) {
            ASTNode updateChild = visit(ctx.forUpdate());
            if (updateChild != null) update.addChild(updateChild);
        }
        node.addChild(update);

        // Body
        ASTNode body = new ASTNode("Body");
        body.addChild(visit(ctx.statement()));
        node.addChild(body);

        return node;
    }

    // ─── for-init alternatives ─────────────────────────────────────────────────

    @Override
    public ASTNode visitForInitDecl(ControlFlowParser.ForInitDeclContext ctx) {
        return visit(ctx.varDecl());
    }

    @Override
    public ASTNode visitForInitExpr(ControlFlowParser.ForInitExprContext ctx) {
        return visit(ctx.exprList());
    }

    @Override
    public ASTNode visitForInitEmpty(ControlFlowParser.ForInitEmptyContext ctx) {
        return null; // parent handles null gracefully
    }

    // ─── for-update alternatives ───────────────────────────────────────────────

    @Override
    public ASTNode visitForUpdateExpr(ControlFlowParser.ForUpdateExprContext ctx) {
        return visit(ctx.exprList());
    }

    @Override
    public ASTNode visitForUpdateEmpty(ControlFlowParser.ForUpdateEmptyContext ctx) {
        return null;
    }

    // ─── exprList ─────────────────────────────────────────────────────────────

    @Override
    public ASTNode visitExprList(ControlFlowParser.ExprListContext ctx) {
        if (ctx.expr().size() == 1) {
            return visit(ctx.expr(0));
        }
        ASTNode node = new ASTNode("ExprList");
        for (ControlFlowParser.ExprContext e : ctx.expr()) {
            node.addChild(visit(e));
        }
        return node;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  VARIABLE DECLARATION
    // ═══════════════════════════════════════════════════════════════════════════

    @Override
    public ASTNode visitVarDeclStmt(ControlFlowParser.VarDeclStmtContext ctx) {
        return visit(ctx.varDecl());
    }

    /**
     * Builds:
     *   VarDecl
     *   ├── Type [int]
     *   ├── Identifier [x]
     *   └── Initializer    (only when '= expr' is present)
     *       └── <expr>
     */
    @Override
    public ASTNode visitVarDecl(ControlFlowParser.VarDeclContext ctx) {
        ASTNode node = new ASTNode("VarDecl");
        node.addChild(visit(ctx.type()));
        node.addChild(new ASTNode("Identifier", ctx.ID().getText()));
        if (ctx.expr() != null) {
            ASTNode init = new ASTNode("Initializer");
            init.addChild(visit(ctx.expr()));
            node.addChild(init);
        }
        return node;
    }

    // ─── type alternatives ────────────────────────────────────────────────────

    @Override public ASTNode visitIntType    (ControlFlowParser.IntTypeContext     ctx) { return new ASTNode("Type", "int");     }
    @Override public ASTNode visitDoubleType (ControlFlowParser.DoubleTypeContext  ctx) { return new ASTNode("Type", "double");  }
    @Override public ASTNode visitBooleanType(ControlFlowParser.BooleanTypeContext ctx) { return new ASTNode("Type", "boolean"); }
    @Override public ASTNode visitStringType (ControlFlowParser.StringTypeContext  ctx) { return new ASTNode("Type", "String");  }

    // ═══════════════════════════════════════════════════════════════════════════
    //  BLOCK
    // ═══════════════════════════════════════════════════════════════════════════

    @Override
    public ASTNode visitBlock(ControlFlowParser.BlockContext ctx) {
        ASTNode node = new ASTNode("Block");
        for (ControlFlowParser.StatementContext stmt : ctx.statement()) {
            node.addChild(visit(stmt));
        }
        return node;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  EXPRESSION STATEMENT
    // ═══════════════════════════════════════════════════════════════════════════

    @Override
    public ASTNode visitExprStmt(ControlFlowParser.ExprStmtContext ctx) {
        ASTNode node = new ASTNode("ExprStatement");
        node.addChild(visit(ctx.expr()));
        return node;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  EXPRESSIONS  (labeled alternatives of 'expr')
    // ═══════════════════════════════════════════════════════════════════════════

    // ─── Unary NOT ─────────────────────────────────────────────────────────────

    @Override
    public ASTNode visitNotExpr(ControlFlowParser.NotExprContext ctx) {
        ASTNode node = new ASTNode("UnaryOp", "!");
        node.addChild(visit(ctx.expr()));
        return node;
    }

    // ─── Binary operators ─────────────────────────────────────────────────────

    @Override
    public ASTNode visitMulDivExpr(ControlFlowParser.MulDivExprContext ctx) {
        return buildBinaryNode(ctx.expr(0), ctx.getChild(1).getText(), ctx.expr(1));
    }

    @Override
    public ASTNode visitAddSubExpr(ControlFlowParser.AddSubExprContext ctx) {
        return buildBinaryNode(ctx.expr(0), ctx.getChild(1).getText(), ctx.expr(1));
    }

    @Override
    public ASTNode visitRelExpr(ControlFlowParser.RelExprContext ctx) {
        return buildBinaryNode(ctx.expr(0), ctx.getChild(1).getText(), ctx.expr(1));
    }

    @Override
    public ASTNode visitEqExpr(ControlFlowParser.EqExprContext ctx) {
        return buildBinaryNode(ctx.expr(0), ctx.getChild(1).getText(), ctx.expr(1));
    }

    @Override
    public ASTNode visitAndExpr(ControlFlowParser.AndExprContext ctx) {
        return buildBinaryNode(ctx.expr(0), "&&", ctx.expr(1));
    }

    @Override
    public ASTNode visitOrExpr(ControlFlowParser.OrExprContext ctx) {
        return buildBinaryNode(ctx.expr(0), "||", ctx.expr(1));
    }

    /** Helper: creates a BinaryOp node with left and right children. */
    private ASTNode buildBinaryNode(ControlFlowParser.ExprContext left,
                                    String operator,
                                    ControlFlowParser.ExprContext right) {
        ASTNode node = new ASTNode("BinaryOp", operator);
        node.addChild(visit(left));
        node.addChild(visit(right));
        return node;
    }

    // ─── Assignment ───────────────────────────────────────────────────────────

    @Override
    public ASTNode visitAssignExpr(ControlFlowParser.AssignExprContext ctx) {
        ASTNode node = new ASTNode("Assignment");
        node.addChild(new ASTNode("Identifier", ctx.ID().getText()));
        node.addChild(visit(ctx.expr()));
        return node;
    }

    // ─── Method call ──────────────────────────────────────────────────────────

    @Override
    public ASTNode visitMethodCallExpr(ControlFlowParser.MethodCallExprContext ctx) {
        ASTNode node = new ASTNode("MethodCall", ctx.ID().getText());
        if (ctx.argList() != null) {
            ASTNode args = new ASTNode("Arguments");
            for (ControlFlowParser.ExprContext arg : ctx.argList().expr()) {
                args.addChild(visit(arg));
            }
            node.addChild(args);
        }
        return node;
    }

    // ─── Parenthesised expression ─────────────────────────────────────────────

    @Override
    public ASTNode visitParenExpr(ControlFlowParser.ParenExprContext ctx) {
        // Transparent: don't add an extra node for parentheses
        return visit(ctx.expr());
    }

    // ─── Atoms / Leaves ───────────────────────────────────────────────────────

    @Override
    public ASTNode visitIdExpr(ControlFlowParser.IdExprContext ctx) {
        return new ASTNode("Identifier", ctx.ID().getText());
    }

    @Override
    public ASTNode visitIntLiteralExpr(ControlFlowParser.IntLiteralExprContext ctx) {
        return new ASTNode("IntLiteral", ctx.INT_LITERAL().getText());
    }

    @Override
    public ASTNode visitDoubleLiteralExpr(ControlFlowParser.DoubleLiteralExprContext ctx) {
        return new ASTNode("DoubleLiteral", ctx.DOUBLE_LITERAL().getText());
    }

    @Override
    public ASTNode visitBoolLiteralExpr(ControlFlowParser.BoolLiteralExprContext ctx) {
        return new ASTNode("BoolLiteral", ctx.BOOL_LITERAL().getText());
    }

    @Override
    public ASTNode visitStringLiteralExpr(ControlFlowParser.StringLiteralExprContext ctx) {
        return new ASTNode("StringLiteral", ctx.STRING_LITERAL().getText());
    }
}