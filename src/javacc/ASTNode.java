package javacc;

import java.util.*;

public abstract  class ASTNode {

    protected int line;
    protected  int column;

    public ASTNode(int line, int column) {
        this.line = line;
        this.column = column;
    }

    public abstract void print(int indent);

    protected void printIndent(int indent) {
        for (int i = 0; i < indent; i++) {
            System.out.print("  ");
        }
    }


    public abstract void printTree(String prefix, boolean isLast);

    protected void tree(String prefix, boolean isLast, String text) {
        System.out.print(prefix);
        System.out.print(isLast ? "└── " : "├── ");
        System.out.println(text);
    }
}

class ProgrameNode extends ASTNode {
    List<ASTNode> statements;

    public ProgrameNode() {
        super(0, 0);
        this.statements = new ArrayList<>();
    }

    public void addStatement(ASTNode stmt) {
        statements.add(stmt);
    }

    @Override
    public void print(int indent) {
        printIndent(indent);
        System.out.println("Program");
        for (ASTNode stateNode : statements) {
            stateNode.print(indent + 1);
        }
    }

    @Override
    public void printTree(String prefix, boolean isLast) {
        tree(prefix, isLast, "Program");
        String p = prefix + (isLast ? "    " : "│   ");
        for (int i = 0; i < statements.size(); i++) {
            statements.get(i).printTree(p, i == statements.size() - 1);
        }
    }
}

class DeclarationNode extends ASTNode {
    String type;
    String identifier;
    ASTNode initializer;  // can be null

    public DeclarationNode(String type, String id, ASTNode init, int line, int column) {
        super(line, column);
        this.type = type;
        this.identifier = id;
        this.initializer = init;
    }

    @Override
    public void print(int indent) {
        printIndent(indent);
        System.out.println("Declaration: " + type  + " " + identifier + " [Line " + line + "]");
        if (initializer != null) {
            printIndent(indent + 1);
            System.out.println("Initializer:");
            initializer.print(indent + 2);
        }
    }
    @Override
    public void printTree(String prefix, boolean isLast) {
        tree(prefix, isLast, "Declaration: " + type + " " + identifier);
        if (initializer != null) {
            initializer.printTree(prefix + (isLast ? "    " : "│   "), true);
        }
    }
}



class AssignmentNode extends ASTNode {
    private String variableName;
    private ASTNode expression;

    public AssignmentNode(String variableName, ASTNode expression, int line, int column) {
        super(line, column);
        this.variableName = variableName;
        this.expression = expression;
    }

    @Override
    public void print(int indent) {
        printIndent(indent);
        System.out.println("Assignment: " + variableName + " [Line " + line + "]");
        if (expression != null) {
            printIndent(indent + 1);
            System.out.println("Expression:");
            expression.print(indent + 2);
        }
    }
    @Override
    public void printTree(String prefix, boolean isLast) {
        tree(prefix, isLast, "Assignment: " + variableName);
        if (expression != null) {
            expression.printTree(prefix + (isLast ? "    " : "│   "), true);
        }
    }
}

class IfNode extends ASTNode {
    private ASTNode condition;
    private ASTNode thenStatement;
    private ASTNode elseStatement;

    public IfNode(ASTNode condition, ASTNode thenStatement, ASTNode elseStatement, int line, int column) {
        super(line, column);
        this.condition = condition;
        this.thenStatement = thenStatement;
        this.elseStatement = elseStatement;
    }

    @Override
    public void print(int indent) {
        printIndent(indent);
        System.out.println("IfStatement [Line " + line + "]");

        printIndent(indent + 1);
        System.out.println("Condition:");
        condition.print(indent + 2);

        printIndent(indent + 1);
        System.out.println("Then:");
        thenStatement.print(indent + 2);

        if (elseStatement != null) {
            printIndent(indent + 1);
            System.out.println("Else:");
            elseStatement.print(indent + 2);
        }
    }
    @Override
    public void printTree(String prefix, boolean isLast) {
        tree(prefix, isLast, "IfStatement");
        String p = prefix + (isLast ? "    " : "│   ");

        tree(p, false, "Condition");
        condition.printTree(p + "│   ", true);

        tree(p, elseStatement == null, "Then");
        thenStatement.printTree(p + "    ", true);

        if (elseStatement != null) {
            tree(p, true, "Else");
            elseStatement.printTree(p + "    ", true);
        }
    }
}

class WhileNode extends ASTNode {
    private ASTNode condition;
    private ASTNode body;

    public WhileNode(ASTNode condition, ASTNode body, int line, int column) {
        super(line, column);
        this.condition = condition;
        this.body = body;
    }

    @Override
    public void print(int indent) {
        printIndent(indent);
        System.out.println("WhileLoop [Line " + line + "]");

        printIndent(indent + 1);
        System.out.println("Condition:");
        condition.print(indent + 2);

        printIndent(indent + 1);
        System.out.println("Body:");
        body.print(indent + 2);
    }
    @Override
    public void printTree(String prefix, boolean isLast) {
        tree(prefix, isLast, "WhileLoop");
        String p = prefix + (isLast ? "    " : "│   ");

        tree(p, false, "Condition");
        condition.printTree(p + "│   ", true);

        tree(p, true, "Body");
        body.printTree(p + "    ", true);
    }
}



class ForNode extends ASTNode {
    ASTNode initialization;
    ASTNode condition;
    List<ASTNode> updates;
    ASTNode body;

    public ForNode(ASTNode init, ASTNode cond, List<ASTNode> upd, ASTNode body, int line, int col) {
        super(line, col);
        this.initialization = init;
        this.condition = cond;
        this.updates = upd != null ? upd : new ArrayList<>();
        this.body = body;
    }

    @Override
    public void print(int indent) {
        printIndent(indent);
        System.out.println("ForStatement [Line " + line + "]");

        if (initialization != null) {
            printIndent(indent + 1);
            System.out.println("Initialization:");
            initialization.print(indent + 2);
        }

        if (condition != null) {
            printIndent(indent + 1);
            System.out.println("Condition:");
            condition.print(indent + 2);
        }

        if (updates != null) {
            for (ASTNode update : updates) {
                update.print(indent + 2);
            }
        }

        printIndent(indent + 1);
        System.out.println("Body:");
        body.print(indent + 2);
    }
    @Override
    public void printTree(String prefix, boolean isLast) {
        tree(prefix, isLast, "ForLoop");
        String p = prefix + (isLast ? "    " : "│   ");

        if (initialization != null) initialization.printTree(p, false);
        if (condition != null) condition.printTree(p, false);
        if (updates != null) {
            for (ASTNode n : updates) {
                n.printTree(p, false);
            }
        }

        body.printTree(p, true);
    }
}




class ReturnNode extends ASTNode {
    private ASTNode expression;

    public ReturnNode(ASTNode expression, int line, int column) {
        super(line, column);
        this.expression = expression;
    }

    @Override
    public void print(int indent) {
        printIndent(indent);
        System.out.println("ReturnStatement [Line " + line + "]");
        if (expression != null) {
            printIndent(indent + 1);
            System.out.println("Expression:");
            expression.print(indent + 2);
        }
    }
    @Override
    public void printTree(String prefix, boolean isLast) {
        tree(prefix, isLast, "ReturnStatement");
        if (expression != null)
            expression.printTree(prefix + "    ", true);
    }
}



class BlockNode extends ASTNode {
     List<ASTNode> statements;

    public BlockNode( int line, int column) {
        super(line, column);
        this.statements = new ArrayList<>();
    }
    public void addStatement(ASTNode stmt) {
        statements.add(stmt);
    }

    @Override
    public void print(int indent) {
        printIndent(indent);
        System.out.println("Block [Line " + line + "]");
        for (ASTNode stmt : statements) {
            stmt.print(indent + 1);
        }
    }
    @Override
    public void printTree(String prefix, boolean isLast) {
        tree(prefix, isLast, "Block [Line " + line);
        String p = prefix + (isLast ? "    " : "│   ");
        for (int i = 0; i < statements.size(); i++) {
            statements.get(i).printTree(p, i == statements.size() - 1);
        }
    }
}



class BinaryOpNode extends ASTNode {
    private String operator;
    private ASTNode left;
    private ASTNode right;

    public BinaryOpNode(String operator, ASTNode left, ASTNode right, int line, int column) {
        super(line, column);
        this.operator = operator;
        this.left = left;
        this.right = right;
    }

    @Override
    public void print(int indent) {
        printIndent(indent);
        System.out.println("BinaryOp: " + operator + " [Line " + line + "]");

        printIndent(indent + 1);
        System.out.println("Left:");
        left.print(indent + 2);

        printIndent(indent + 1);
        System.out.println("Right:");
        right.print(indent + 2);
    }
    @Override
    public void printTree(String prefix, boolean isLast) {
        tree(prefix, isLast, "BinaryOp: " + operator);
        left.printTree(prefix + "    ", false);
        right.printTree(prefix + "    ", true);
    }
}

class UnaryOpNode extends ASTNode {
    private String operator;
    String identifier;
    private boolean isPrefix;

    public UnaryOpNode(String operator, String identifier,boolean isPrefix, int line, int column) {
        super(line, column);
        this.operator = operator;
        this.identifier = identifier;
        this.isPrefix = isPrefix;
    }

    @Override
    public void print(int indent) {
        printIndent(indent);
        String type = isPrefix ? "Prefix" : "Postfix";
        System.out.println("UnaryOp (" + type + "): " + operator + " [Line " + line + "]");

        printIndent(indent + 1);
        System.out.println("Operand:");
        printIndent(indent + 2);
        System.out.println(identifier);
    }

    @Override
    public void printTree(String prefix, boolean isLast) {
        tree(prefix, isLast, "UnaryOp: " + operator);
        System.out.println(prefix + "    └── " + identifier);
    }
}


class LiteralNode extends ASTNode {
    private String type;
    private String value;

    public LiteralNode(String value, String type, int line, int column) {
        super(line, column);
        this.type = type;
        this.value = value;
    }

    @Override
    public void print(int indent) {
        printIndent(indent);
        System.out.println(indent + "Literal: " + value + " (type: " + type + ")");
    }
    @Override
    public void printTree(String prefix, boolean isLast) {
        tree(prefix, isLast, "Literal: " + value);
    }
}

class IdentifierNode extends ASTNode {
    private String name;

    public IdentifierNode(String name, int line, int column) {
        super(line, column);
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public void print(int indent) {
        printIndent(indent);
        System.out.println("Identifier: " + name);
    }
    @Override
    public void printTree(String prefix, boolean isLast) {
        tree(prefix, isLast, "Identifier: " + name);
    }
}


