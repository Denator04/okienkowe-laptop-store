package suite;

import data.DataGeneratorTest;
import facade.FileOperationsTest;
import facade.StoreFacadeTest;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Fasada + baza danych (H2 w pamięci) i generator danych")
@SelectClasses({StoreFacadeTest.class, FileOperationsTest.class, DataGeneratorTest.class})
public class FacadeTestSuite {
}
