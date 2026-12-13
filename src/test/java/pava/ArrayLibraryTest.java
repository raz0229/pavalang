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
class ArrayLibraryTest {
    private Interpreter interpreter;

    @BeforeEach
    void loadArray() throws Exception {
        interpreter = new Interpreter();
        interpreter.eval(Files.readString(Path.of("src/main/lib/array.pava")));
    }

    @Test
    void pushPopAndJoin() {
        assertList(List.of(1.0, 2.0, 3.0), "push([1, 2], 3);");
        assertList(List.of(1.0, 2.0), "pop([1, 2, 3]);");
        assertList(List.of(), "pop([]);");
        assertEquals("1, 2, 3", interpreter.eval("join([1, 2, 3], \", \");"));
        assertEquals("a-b", interpreter.eval("join([\"a\", \"b\"], \"-\");"));
        assertEquals("true, nil", interpreter.eval("join([true, nil], \", \");"));
        assertEquals("", interpreter.eval("join([], \",\");"));
        assertNull(interpreter.eval("join([1], 2);"));
        assertNull(interpreter.eval("push(\"ab\", 1);"));
    }

    @Test
    void setAndSlice() {
        assertList(List.of(9.0, 2.0), "setAt([1, 2], 0, 9);");
        assertList(List.of(1.0, 2.0, 3.0), "setAt([1, 2], 2, 3);");
        List<?> grown = evalList("setAt([1], 3, 7);");
        assertEquals(4, grown.size());
        assertEquals(1.0, grown.get(0));
        assertNull(grown.get(1));
        assertNull(grown.get(2));
        assertEquals(7.0, grown.get(3));
        assertNull(interpreter.eval("setAt([1], -1, 4);"));
        assertList(List.of(2.0, 3.0), "slice([1, 2, 3, 4], 1, 3);");
        assertList(List.of(), "slice([1, 2], 1, 1);");
        assertNull(interpreter.eval("slice([1, 2], 0, 3);"));
    }

    @Test
    void orderAndEnds() {
        assertList(List.of(3.0, 2.0, 1.0), "reverse([1, 2, 3]);");
        assertEquals(Boolean.TRUE, interpreter.eval("contains([1, 2], 2);"));
        assertEquals(Boolean.FALSE, interpreter.eval("contains([1, 2], 4);"));
        assertNum(1, "first([1, 2]);");
        assertNull(interpreter.eval("first([]);"));
        assertNum(2, "last([1, 2]);");
        assertNull(interpreter.eval("last([]);"));
        assertEquals(Boolean.TRUE, interpreter.eval("isEmpty([]);"));
        assertEquals(Boolean.FALSE, interpreter.eval("isEmpty([1]);"));
        List<?> blanks = evalList("fixedArray(2);");
        assertEquals(2, blanks.size());
        assertNull(blanks.get(0));
        assertNull(blanks.get(1));
        List<?> fromText = evalList("fixedArray(\"3\");");
        assertEquals(3, fromText.size());
        assertNull(fromText.get(2));
        assertNull(interpreter.eval("fixedArray(-1);"));
    }

    private void assertNum(double expected, String source) {
        Object value = interpreter.eval(source);
        assertTrue(value instanceof Double, source);
        assertEquals(expected, (Double) value, 0.0, source);
    }

    private void assertList(List<?> expected, String source) {
        assertEquals(expected, evalList(source), source);
    }

    private List<?> evalList(String source) {
        Object value = interpreter.eval(source);
        assertTrue(value instanceof List, source);
        return (List<?>) value;
    }
}
