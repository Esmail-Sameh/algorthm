package com.university.registration;

import com.university.registration.io.CatalogParser;
import com.university.registration.io.CatalogParser.ParsedCatalog;
import com.university.registration.util.SampleData;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CatalogParserTest {

    @Test
    void parsesCsvWithHeaderPrerequisitesAndPassedFlag() {
        ParsedCatalog p = CatalogParser.parse("""
                code,title,credits,prerequisites,slot,passed
                CS101, Intro, 3, , Sun 08:00, yes
                CS201, "Data Structures, Part 1", 3, CS101; MA101, Sun 10:00, no
                """);
        assertTrue(p.errors().isEmpty());
        assertEquals(2, p.courses().size());
        assertEquals("Data Structures, Part 1", p.courses().get(1).title());
        assertEquals(java.util.List.of("CS101", "MA101"), p.courses().get(1).prerequisites());
        assertEquals(java.util.Set.of("CS101"), p.passed());
    }

    @Test
    void parsesTabSeparatedTextPastedFromExcel() {
        ParsedCatalog p = CatalogParser.parse("CS101\tIntro\t3\t\tSun 08:00\tno\nCS201\tDS\t3\tCS101\t\tno");
        assertEquals(2, p.courses().size());
        assertEquals(java.util.List.of("CS101"), p.courses().get(1).prerequisites());
    }

    @Test
    void badLinesAreReportedAndSkipped() {
        ParsedCatalog p = CatalogParser.parse("CS101, Intro, three\nCS102, OOP, 3\nCS102, Again, 3\nX");
        assertEquals(1, p.courses().size());
        assertEquals(3, p.errors().size());
        assertTrue(p.errors().get(0).startsWith("Line 1"));
    }

    @Test
    void formatThenParseRoundTrips() {
        var sample = SampleData.sample();
        ParsedCatalog p = CatalogParser.parse(CatalogParser.format(sample.courses(), sample.passed()));
        assertEquals(sample.courses(), p.courses());
        assertEquals(sample.passed(), p.passed());
    }

    @Test
    void parsesTheSemesterColumn() {
        ParsedCatalog p = CatalogParser.parse("CS101, Intro, 3, , , no, 2\nCS102, OOP, 3, CS101, , no\nCS103, Bad, 3, , , no, x");
        assertEquals(2, p.courses().get(0).semester());
        assertEquals(0, p.courses().get(1).semester());
        assertEquals(1, p.errors().size());
        assertTrue(p.errors().get(0).startsWith("Line 3"));
    }
}
