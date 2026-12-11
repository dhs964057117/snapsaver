package com.suanss.workpair;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReportRulesTest {
    @Test public void idsAreValidAndUnique(){String a=ReportRules.id(),b=ReportRules.id();assertTrue(ReportRules.validId(a));assertNotEquals(a,b);}
    @Test public void mediaRejectsTraversalAndUnexpectedExtensions(){assertFalse(ReportRules.validMedia("../report.jpg"));assertFalse(ReportRules.validMedia(ReportRules.id()+".pdf"));assertFalse(ReportRules.validMedia("photos/"+ReportRules.id()+".jpg"));assertTrue(ReportRules.validMedia(ReportRules.id()+".jpg"));}
    @Test public void cleanPreservesSurrogatePairs(){assertEquals("A😀",ReportRules.clean("A😀B",2));}
    @Test public void cleanNormalizesNewlinesAndNulls(){assertEquals("a\nb\nc",ReportRules.clean("a\r\nb\rc\u0000",30));}
    @Test public void filenameCannotEscapeDirectory(){String name=ReportRules.exportName("../../Kitchen / Sink: Repair");assertFalse(name.contains("/"));assertFalse(name.startsWith("."));assertTrue(name.endsWith(".pdf"));}
    @Test public void blankFilenameHasFallback(){assertEquals("work-report.pdf",ReportRules.exportName(" ... "));}
    @Test public void filenameRetainsUnicode(){assertEquals("维修报告.pdf",ReportRules.exportName("维修报告"));}
}
