package org.example;

import java.util.ArrayList;
import java.util.List;

/**
 * ASTNode.java
 *
 * Represents a single node in the Abstract Syntax Tree (AST).
 * Each node has:
 *   - a type  (e.g., "IfStatement", "ForLoop", "BinaryOp")
 *   - an optional value  (e.g., the operator "+", or identifier name "x")
 *   - zero or more child nodes
 */
public class ASTNode {

    private final String       type;
    private final String       value;
    private final List<ASTNode> children;

    // ─── Constructors ──────────────────────────────────────────────────────────

    /** Node with a type only (structural node). */
    public ASTNode(String type) {
        this(type, null);
    }

    /** Node with a type and a literal/name value (leaf node). */
    public ASTNode(String type, String value) {
        this.type     = type;
        this.value    = value;
        this.children = new ArrayList<>();
    }

    // ─── Mutation ──────────────────────────────────────────────────────────────

    /**
     * Append a child node.
     * Null children are silently ignored to keep visitor code clean.
     */
    public void addChild(ASTNode child) {
        if (child != null) {
            children.add(child);
        }
    }

    // ─── Accessors ─────────────────────────────────────────────────────────────

    public String        getType()     { return type; }
    public String        getValue()    { return value; }
    public List<ASTNode> getChildren() { return children; }

    // ─── Pretty-print ──────────────────────────────────────────────────────────

    /**
     * Print the node as the root of a tree (no indent, no connector).
     */
    public void printTree() {
        String label = (value != null) ? type + " [" + value + "]" : type;
        System.out.println(label);
        for (int i = 0; i < children.size(); i++) {
            children.get(i).printSubTree("", i == children.size() - 1);
        }
    }

    /**
     * Recursive helper that renders branch/leaf connectors.
     *
     * @param indent  indentation string accumulated so far
     * @param isLast  whether this node is the last child of its parent
     */
    private void printSubTree(String indent, boolean isLast) {
        String connector  = isLast ? "└── " : "├── ";
        String childIndent = indent + (isLast ? "    " : "│   ");
        String label = (value != null) ? type + " [" + value + "]" : type;

        System.out.println(indent + connector + label);

        for (int i = 0; i < children.size(); i++) {
            children.get(i).printSubTree(childIndent, i == children.size() - 1);
        }
    }

    // ─── toString ──────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return (value != null) ? type + "[" + value + "]" : type;
    }
}