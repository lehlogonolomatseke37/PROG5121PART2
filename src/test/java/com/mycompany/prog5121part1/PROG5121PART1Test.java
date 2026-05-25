package com.mycompany.prog5121part1;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Placeholder test class for PROG5121PART1 main class.
 * The main() method is tested indirectly via Login and Message unit tests.
 */
public class PROG5121PART1Test {

    public PROG5121PART1Test() {
    }

    @BeforeAll
    public static void setUpClass() {
    }

    @AfterAll
    public static void tearDownClass() {
    }

    @BeforeEach
    public void setUp() {
    }

    @AfterEach
    public void tearDown() {
    }

    /**
     * Verifies the application class exists and is loadable.
     * Full integration is covered by LoginTest and MessageTest.
     */
    @Test
    public void testMainClassExists() {
        // Simply confirm the class can be instantiated without error.
        // main() requires interactive Scanner input so it is not called directly.
        assertNotNull(new PROG5121PART1(), "PROG5121PART1 class should be instantiable");
    }
}
