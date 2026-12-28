package suite;

import model.BranchTest;
import model.LaptopTest;
import model.StoreManagerTest;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Model systemu")
@SelectClasses({LaptopTest.class, BranchTest.class, StoreManagerTest.class})
public class ModelTestSuite {
}
