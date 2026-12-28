package suite;

import io.BinaryStorageTest;
import io.CsvMapperTest;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Pliki: CSV (refleksja) i serializacja")
@SelectClasses({CsvMapperTest.class, BinaryStorageTest.class})
public class IoTestSuite {
}
