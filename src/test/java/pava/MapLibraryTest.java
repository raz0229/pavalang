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
class MapLibraryTest {
    private Interpreter interpreter;

    @BeforeEach
    void loadMap() throws Exception {
        interpreter = new Interpreter();
        interpreter.eval(Files.readString(Path.of("src/main/lib/map.pava")));
    }

    @Test
    void setGetAndReplace() {
        assertNum(1, "get(set(empty(), \"a\", 1), \"a\");");
        assertNull(interpreter.eval("get(empty(), \"a\");"));
        assertEquals(Boolean.FALSE, interpreter.eval("has(empty(), \"a\");"));
        assertEquals(Boolean.TRUE, interpreter.eval("has(set(empty(), \"a\", nil), \"a\");"));
        assertNull(interpreter.eval("get(set(empty(), \"a\", nil), \"a\");"));
        assertNum(4, "let m = set(empty(), \"a\", 1); m = set(m, \"a\", 4); get(m, \"a\");");
        assertNum(1, "let m = set(empty(), \"a\", 1); m = set(m, \"a\", 4); size(m);");
    }

    @Test
    void removeKeysAndValues() {
        String built = "let m = set(set(empty(), \"a\", 1), \"b\", 2);";
        assertEquals(Boolean.FALSE, interpreter.eval(built + " m = remove(m, \"a\"); has(m, \"a\");"));
        assertNum(2, built + " m = remove(m, \"a\"); get(m, \"b\");");
        assertNum(2, built + " size(m);");
        assertNum(2, built + " m = remove(m, \"missing\"); size(m);");
        assertList(List.of("a", "b"), built + " keys(m);");
        assertList(List.of(1.0, 2.0), built + " values(m);");
        assertNull(interpreter.eval("get(nil, \"a\");"));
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
