package ua.ntu.autosalon.controller.manager;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReportServletTest {
    @Test
    void textIsQuotedAndInnerQuotesAreDoubled() {
        assertEquals("\"Іван \"\"Бос\"\" Петренко\"", ReportServlet.csv("Іван \"Бос\" Петренко"));
    }

    @Test
    void formulasAreNeutralized() {
        assertEquals("\"'=SUM(A1:A9)\"", ReportServlet.csv("=SUM(A1:A9)"));
        assertEquals("\"'@cmd\"", ReportServlet.csv("@cmd"));
        assertEquals("\"'-1+1\"", ReportServlet.csv("-1+1"));
    }

    @Test
    void nullBecomesEmptyCell() {
        assertEquals("", ReportServlet.csv(null));
    }
}
