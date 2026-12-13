package pava;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interpreter.Interpreter;
import java.nio.file.Files;
import java.nio.file.Path;
import lexer.Lexer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class MathLibraryTest {
    private Interpreter interpreter;

    @BeforeEach
    void loadMath() throws Exception {
        interpreter = new Interpreter();
        interpreter.eval(Files.readString(Path.of("src/main/lib/math.pava")));
    }

    @Test
    @Timeout(10)
    void integerDivideModMaxMin() {
        assertNum(5, "divide(10, 2);");
        assertNull(interpreter.eval("divide(1, 0);"));
        assertNum(1, "mod(10, 3);");
        assertNum(2, "mod(-1, 3);");
        assertNull(interpreter.eval("mod(10, 0);"));
        assertNum(2, "mod(-10, 3);");
        assertNum(-2, "mod(10, -3);");
        assertNum(-1, "mod(-10, -3);");
        assertNum(-1, "mod(-1, -3);");
        assertNum(0, "mod(0, 5);");
        assertNum(0, "mod(5, 1);");
        assertNum(1, "mod(-8, 3);");
        assertNum(-1, "mod(8, -3);");
        assertNum(30, "mod(1000003, 97);");
        assertNum(-2, "mod(-5, -3);");
        assertNum(0, "mod(6, -3);");
        assertNum(0, "mod(-6, -3);");
        assertNum(0, "mod(-6, 3);");
        assertNum(5, "max(2, 5);");
        assertNum(5, "max(5, 2);");
        assertNum(-1, "max(-1, -4);");
        assertNum(3, "max(3, 3);");
        assertNum(5, "max(-2, 5);");
        assertNum(5, "max(5, -2);");
        assertNum(2, "min(2, 5);");
        assertNum(-4, "min(-1, -4);");
        assertNum(3, "min(3, 3);");
        assertNum(-2, "min(-2, 5);");
        assertNum(-2, "min(5, -2);");
    }

    @Test
    @Timeout(10)
    void nonFiniteDividendStops() {
        assertNull(interpreter.eval("mod(1 / 0, 0.5);"));
    }

    @Test
    void standardLibraryLexes() throws Exception {
        String[] names = {"array", "date", "map", "math", "stack", "string"};
        for (String name : names) {
            String source = Files.readString(Path.of("src/main/lib", name + ".pava"));
            Lexer lexer = new Lexer(source);
            lexer.scanTokens();
            assertEquals(0, lexer.errorCode, name);
        }
    }

    private void assertNum(double expected, String source) {
        Object value = interpreter.eval(source);
        assertTrue(value instanceof Double, source);
        assertEquals(expected, (Double) value, 0.0, source);
    }
}
