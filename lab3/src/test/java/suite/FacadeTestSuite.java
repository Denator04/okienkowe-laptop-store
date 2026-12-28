package suite;

import data.DataGeneratorTest;
import facade.StoreFacadeTest;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Fasada i generator danych")
@SelectClasses({StoreFacadeTest.class, DataGeneratorTest.class})
public class FacadeTestSuite {
}
