package org.example;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Scanner {
    int current;
    String text;
    int line;
    Map<String, TokenType> keywordMap;

    public Scanner(String text) {
        this.text = text;
        this.current = 0;
        // start at 1 for readability
        this.line = 1;
        this.keywordMap = Scanner.getKeywordMap();
    }

    private static Map<String, TokenType> getKeywordMap() {
        Map<String, TokenType> keywordMap = new HashMap();
        keywordMap.put("and", TokenType.AND);
        keywordMap.put("class", TokenType.CLASS);
        keywordMap.put("else", TokenType.ELSE);
        keywordMap.put("false", TokenType.FALSE);
        keywordMap.put("fun", TokenType.FUN);
        keywordMap.put("for", TokenType.FOR);
        keywordMap.put("if", TokenType.IF);
        keywordMap.put("nil", TokenType.NIL);
        keywordMap.put("or", TokenType.OR);
        keywordMap.put("print", TokenType.PRINT);
        keywordMap.put("return", TokenType.RETURN);
        keywordMap.put("super", TokenType.SUPER);
        keywordMap.put("this", TokenType.THIS);
        keywordMap.put("true", TokenType.TRUE);
        keywordMap.put("var", TokenType.VAR);
        keywordMap.put("while", TokenType.WHILE);
        return keywordMap;
    }

    public List<Token> scan() {
        List<Token> tokens = new ArrayList<Token>();
        int start = 0;
        while (start < text.length()) {
            if (!this.isNextNonToken()) {
                tokens.add(this.scanToken(start));
            }
            start = this.current;
            if (start >= this.text.length()) {
                break;
            }
        }

        tokens.add(new Token(TokenType.EOF, "", null, line));

        return tokens;
    }

    // as side effect increments to next token
    private Boolean isNextNonToken() {
        String next = this.peek();
        if (next.equals(" ")) {
            this.advance();
            return true;
        }
        if (next.equals("\n")) {
            this.line += 1;
            this.advance();
            return true;
        }
        return false;
    }

    // as a side effect increments line and current
    private Token scanToken(int start) {
        String currentString = this.advance();
        switch (currentString) {
            case "(":
                return createToken(TokenType.LEFT_PAREN, start);
            case ")":
                return createToken(TokenType.RIGHT_PAREN, start);
            case "{":
                return createToken(TokenType.LEFT_BRACE, start);
            case "}":
                return createToken(TokenType.RIGHT_BRACE, start);
            case ",":
                return createToken(TokenType.COMMA, start);
            case ".":
                return createToken(TokenType.DOT, start);
            case "-":
                return createToken(TokenType.MINUS, start);
            case "+":
                return createToken(TokenType.PLUS, start);
            case ";":
                return createToken(TokenType.SEMICOLON, start);
            case "/":
                return createToken(TokenType.SLASH, start);
            case "*":
                return createToken(TokenType.STAR, start);
            case "!":
                if ("=".equals(peek())) {
                    this.advance();
                    return createToken(TokenType.BANG_EQUAL, start);
                }
                return createToken(TokenType.BANG, start);
            case "=":
                if ("=".equals(peek())) {
                    this.advance();
                    return createToken(TokenType.EQUAL_EQUAL, start);
                }
                return createToken(TokenType.EQUAL, start);
            case ">":
                if ("=".equals(peek())) {
                    this.advance();
                    return createToken(TokenType.GREATER_EQUAL, start);
                }
                return createToken(TokenType.GREATER, start);
            case "<":
                if ("=".equals(peek())) {
                    this.advance();
                    return createToken(TokenType.LESS_EQUAL, start);
                }
                return createToken(TokenType.LESS, start);
            case "\"":
                while (!this.advance().equals("\"")) {
                }
                ;
                return createToken(TokenType.STRING, start);

            default:
                if (isNumber(currentString)) {
                    while (this.isNumber(this.peek())) {
                        this.advance();
                    }
                    return createToken(TokenType.NUMBER, start);
                }
                if (isAlphaNumeric(currentString)) {
                    while (this.isAlphaNumeric(this.peek())) {
                        this.advance();
                    }
                    String substring = this.text.substring(start, this.current);
                    System.out.println("ID substring" + substring);
                    TokenType type = this.keywordMap.getOrDefault(substring, TokenType.IDENTIFIERS);
                    return createToken(type, start);
                }
                // This should be an error but i'm lazy
                return createToken(TokenType.NIL, start);
        }
    }

    private boolean isNumber(String currentText) {
        return currentText.matches("[0-9]");
    }

    private boolean isAlphaNumeric(String currentText) {
        return currentText.matches("[0-9,a-z,A-Z]");
    }

    private Token createToken(TokenType type, int start) {
        return new Token(type, this.text.substring(start, this.current), null, this.line);
    }

    private String advance() {
        return String.valueOf(this.text.charAt(this.current++));
    }

    private String peek() {
        if (this.current + 1 > this.text.length()) {
            return "";
        }
        return String.valueOf(this.text.charAt(current));
    }

    private String peekPeek() {
        if (this.current + 2 >= this.text.length()) {
            return "";
        }
        return String.valueOf(this.text.charAt(current));
    }
}
