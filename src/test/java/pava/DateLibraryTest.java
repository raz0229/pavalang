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
class DateLibraryTest {
    private Interpreter interpreter;

    @BeforeEach
    void loadDate() throws Exception {
        interpreter = new Interpreter();
        interpreter.eval(Files.readString(Path.of("src/main/lib/date.pava")));
    }

    @Test
    void quotAndRemainder() {
        assertNum(3, "quot(10, 3);");
        assertNum(14, "quot(100, 7);");
        assertNum(0, "quot(2, 5);");
        assertNum(1, "rem(10, 3);");
        assertNull(interpreter.eval("quot(10, 0);"));
        assertNull(interpreter.eval("quot(-1, 2);"));
        assertNull(interpreter.eval("quot(1 / 0, 2);"));
    }

    @Test
    void epochAndClock() {
        assertNum(1970, "year(0);");
        assertNum(1, "month(0);");
        assertNum(1, "day(0);");
        assertNum(0, "hour(0);");
        assertNum(0, "minute(0);");
        assertNum(0, "second(0);");
        assertNum(4, "weekday(0);");
        assertNum(0, "utc(1970, 1, 1);");
        assertNum(86400000, "utc(1970, 1, 2);");
        assertNull(interpreter.eval("year(-1);"));
        assertNull(interpreter.eval("utc(1969, 12, 31);"));
        Object now = interpreter.eval("now();");
        assertTrue(now instanceof Double);
        assertTrue(Math.abs((Double) now - System.currentTimeMillis()) < 5000);
    }

    @Test
    void calendarRoundTrip() {
        for (int month = 1; month <= 12; month++) {
            String at = "utc(2024, " + month + ", 15, 3, 4, 5)";
            assertNum(2024, "year(" + at + ");");
            assertNum(month, "month(" + at + ");");
            assertNum(15, "day(" + at + ");");
            assertNum(3, "hour(" + at + ");");
            assertNum(4, "minute(" + at + ");");
            assertNum(5, "second(" + at + ");");
        }
        assertNum(29, "day(utc(2020, 2, 29));");
        assertNum(29, "day(utc(2000, 2, 29));");
        assertNum(86400000, "utc(2020, 3, 1) - utc(2020, 2, 29);");
        assertNull(interpreter.eval("utc(2021, 2, 29);"));
        assertNull(interpreter.eval("utc(2100, 2, 29);"));
        assertNull(interpreter.eval("utc(2024, 4, 31);"));
        assertNull(interpreter.eval("utc(2024, 1, 1, 24, 0, 0);"));
    }

    private void assertNum(double expected, String source) {
        Object value = interpreter.eval(source);
        assertTrue(value instanceof Double, source);
        assertEquals(expected, (Double) value, 0.0, source);
    }
}
