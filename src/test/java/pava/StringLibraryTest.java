package pava;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interpreter.Interpreter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(10)
class StringLibraryTest {
    private Interpreter interpreter;

    @BeforeEach
    void loadString() throws Exception {
        interpreter = new Interpreter();
        interpreter.eval(Files.readString(Path.of("src/main/lib/string.pava")));
    }

    @Test
    void charactersAndCodes() {
        assertEquals("h", interpreter.eval("charAt(\"hello\", 0);"));
        assertEquals("o", interpreter.eval("charAt(\"hello\", 4);"));
        assertNull(interpreter.eval("charAt(\"hello\", -1);"));
        assertNull(interpreter.eval("charAt(\"hello\", 5);"));
        assertNull(interpreter.eval("charAt(1, 0);"));
        assertNum(104, "charCodeAt(\"hello\", 0);");
        assertNull(interpreter.eval("charCodeAt(\"hello\", 9);"));
    }

    @Test
    void concatAndPlainNumbers() {
        assertEquals("ab", interpreter.eval("concat(\"a\", \"b\");"));
        assertEquals("12", interpreter.eval("concat(1, 2);"));
        assertEquals("12x", interpreter.eval("concat(12, \"x\");"));
        assertEquals("10", interpreter.eval("plain(10);"));
        assertEquals("1.5", interpreter.eval("plain(1.5);"));
        assertNull(interpreter.eval("concat(true, \"a\");"));
    }

    @Test
    void search() {
        assertEquals(Boolean.TRUE, interpreter.eval("includes(\"hello\", \"ell\");"));
        assertEquals(Boolean.FALSE, interpreter.eval("includes(\"hello\", \"x\");"));
        assertEquals(Boolean.TRUE, interpreter.eval("includes(\"hello\", \"\");"));
        assertEquals(Boolean.TRUE, interpreter.eval("startsWith(\"hello\", \"he\");"));
        assertEquals(Boolean.FALSE, interpreter.eval("startsWith(\"hi\", \"hello\");"));
        assertEquals(Boolean.TRUE, interpreter.eval("endsWith(\"hello\", \"lo\");"));
        assertEquals(Boolean.FALSE, interpreter.eval("endsWith(\"hi\", \"hello\");"));
        assertNum(1, "indexOf(\"hello\", \"ell\");");
        assertNum(-1, "indexOf(\"hello\", \"x\");");
        assertNum(0, "indexOf(\"hello\", \"\");");
        assertNum(3, "lastIndexOf(\"ababa\", \"ba\");");
        assertNum(-1, "lastIndexOf(\"ababa\", \"z\");");
        assertNum(5, "lastIndexOf(\"hello\", \"\");");
    }

    @Test
    void sliceAndReplace() {
        assertEquals("ell", interpreter.eval("substring(\"hello\", 1, 4);"));
        assertEquals("", interpreter.eval("substring(\"hello\", 2, 2);"));
        assertNull(interpreter.eval("substring(\"hello\", 3, 1);"));
        assertNull(interpreter.eval("substring(\"hello\", 0, 6);"));
        assertEquals("baa", interpreter.eval("replace(\"aaa\", \"a\", \"b\");"));
        assertEquals("hello", interpreter.eval("replace(\"hello\", \"z\", \"q\");"));
        assertEquals("hello", interpreter.eval("replace(\"hello\", \"\", \"q\");"));
        assertEquals("bbb", interpreter.eval("replaceAll(\"aaa\", \"a\", \"b\");"));
        assertEquals("ba", interpreter.eval("replaceAll(\"aaa\", \"aa\", \"b\");"));
        assertEquals("hexxo", interpreter.eval("replaceAll(\"hello\", \"l\", \"x\");"));
        assertEquals("hello", interpreter.eval("replaceAll(\"hello\", \"z\", \"q\");"));
    }

    @Test
    void caseAndTrim() {
        assertEquals("a1b", interpreter.eval("toLower(\"A1b\");"));
        assertEquals("A1B", interpreter.eval("toUpper(\"a1B\");"));
        assertEquals("a b", interpreter.eval("trim(\"  a b  \");"));
        assertEquals("", interpreter.eval("trim(\"   \");"));
        assertNull(interpreter.eval("toLower(1);"));
    }

    private void assertNum(double expected, String source) {
        Object value = interpreter.eval(source);
        assertTrue(value instanceof Double, source);
        assertEquals(expected, (Double) value, 0.0, source);
    }
}
