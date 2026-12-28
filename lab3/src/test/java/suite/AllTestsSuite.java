package suite;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Wszystkie testy Lab3")
@SelectClasses({ModelTestSuite.class, FacadeTestSuite.class, UiTestSuite.class})
public class AllTestsSuite {
}
