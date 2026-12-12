package pepin.pepeforge.util.env;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlatformAdaptersTest {

    private static final String PREFIX = PlatformAdaptersTest.class.getName() + "$";
    private static final String WARNING = "Could not initialize the test adapter; using the fallback.";

    private final Logger logger = Logger.getLogger("PepeForge");
    private final List<LogRecord> records = new ArrayList<>();
    private final Handler handler = new Handler() {
        @Override
        public void publish(LogRecord record) {
            records.add(record);
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }
    };

    @BeforeEach
    void captureLog() {
        logger.addHandler(handler);
    }

    @AfterEach
    void releaseLog() {
        logger.removeHandler(handler);
    }

    @Test
    void loadsTheAdapterThroughItsNoArgumentConstructor() {
        Greeter adapter = PlatformAdapters.load(Greeter.class, PREFIX + "Working", WARNING, Fallback::new);

        assertInstanceOf(Working.class, adapter);
        assertTrue(records.isEmpty());
    }

    @Test
    void passesConstructorArguments() {
        Greeter adapter = PlatformAdapters.load(Greeter.class, PREFIX + "WithArgument", WARNING, Fallback::new,
                new Class<?>[] {String.class}, "native");

        assertEquals("native", adapter.greet());
    }

    @Test
    void missingClassFallsBackWithAWarning() {
        Greeter adapter = PlatformAdapters.load(Greeter.class, PREFIX + "Missing", WARNING, Fallback::new);

        assertInstanceOf(Fallback.class, adapter);
        assertWarned(ClassNotFoundException.class);
    }

    @Test
    void failingStaticInitializerFallsBackOnFirstAndLaterLoads() {
        Greeter first = PlatformAdapters.load(Greeter.class, PREFIX + "BrokenInitializer", WARNING, Fallback::new);
        assertInstanceOf(Fallback.class, first);
        assertWarned(ExceptionInInitializerError.class);

        records.clear();
        // The JVM then reports the class as unusable instead of running its initializer again.
        Greeter second = PlatformAdapters.load(Greeter.class, PREFIX + "BrokenInitializer", WARNING, Fallback::new);
        assertInstanceOf(Fallback.class, second);
        assertWarned(NoClassDefFoundError.class);
    }

    @Test
    void throwingConstructorFallsBackWithAWarning() {
        Greeter adapter = PlatformAdapters.load(Greeter.class, PREFIX + "ThrowingConstructor", WARNING,
                Fallback::new);

        assertInstanceOf(Fallback.class, adapter);
        assertWarned(java.lang.reflect.InvocationTargetException.class);
    }

    @Test
    void adapterOfTheWrongTypeIsAProgrammingError() {
        assertThrows(ClassCastException.class,
                () -> PlatformAdapters.load(Greeter.class, PREFIX + "NotAGreeter", WARNING, Fallback::new));
        assertTrue(records.isEmpty());
    }

    private void assertWarned(Class<? extends Throwable> cause) {
        assertEquals(1, records.size());
        LogRecord record = records.get(0);
        assertSame(Level.WARNING, record.getLevel());
        assertEquals(WARNING, record.getMessage());
        assertInstanceOf(cause, record.getThrown());
    }

    public interface Greeter {
        String greet();
    }

    public static final class Fallback implements Greeter {
        @Override
        public String greet() {
            return "fallback";
        }
    }

    public static final class Working implements Greeter {
        @Override
        public String greet() {
            return "working";
        }
    }

    public static final class WithArgument implements Greeter {
        private final String greeting;

        public WithArgument(String greeting) {
            this.greeting = greeting;
        }

        @Override
        public String greet() {
            return greeting;
        }
    }

    public static final class BrokenInitializer implements Greeter {
        static {
            if (Boolean.parseBoolean("true")) {
                throw new IllegalStateException("Platform API changed shape");
            }
        }

        @Override
        public String greet() {
            return "broken";
        }
    }

    public static final class ThrowingConstructor implements Greeter {
        public ThrowingConstructor() {
            throw new IllegalStateException("Platform API rejected the adapter");
        }

        @Override
        public String greet() {
            return "throwing";
        }
    }

    public static final class NotAGreeter {
    }
}
