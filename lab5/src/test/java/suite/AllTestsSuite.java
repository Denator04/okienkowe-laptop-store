package suite;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Wszystkie testy Lab5")
@SelectClasses({ModelTestSuite.class, IoTestSuite.class, FacadeTestSuite.class, UiTestSuite.class,
        RestTestSuite.class})
public class AllTestsSuite {
}
