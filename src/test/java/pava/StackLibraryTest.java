package pava;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interpreter.Interpreter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(10)
class StackLibraryTest {
    private Interpreter interpreter;

    @BeforeEach
    void loadStack() throws Exception {
        interpreter = new Interpreter();
        interpreter.eval(Files.readString(Path.of("src/main/lib/stack.pava")));
    }

    @Test
    void pushPeekAndPop() {
        assertNum(2, "let s = []; s = push(s, 1); s = push(s, 2); peek(s);");
        assertList(List.of(1.0), "let s = []; s = push(s, 1); s = push(s, 2); pop(s);");
        assertNull(interpreter.eval("peek([]);"));
        assertList(List.of(), "pop([]);");
        assertEquals(Boolean.TRUE, interpreter.eval("isEmpty([]);"));
        assertEquals(Boolean.FALSE, interpreter.eval("isEmpty(push([], 1));"));
        assertNull(interpreter.eval("push(1, 2);"));
    }

    private void assertNum(double expected, String source) {
        Object value = interpreter.eval(source);
        assertTrue(value instanceof Double, source);
        assertEquals(expected, (Double) value, 0.0, source);
    }

    private void assertList(List<?> expected, String source) {
        Object value = interpreter.eval(source);
        assertTrue(value instanceof List, source);
        assertEquals(expected, value, source);
    }
}
