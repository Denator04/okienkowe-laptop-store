package suite;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;
import ui.GenericTableModelTest;
import ui.InputParserTest;
import ui.StorePanelTest;
import ui.AdminPanelTest;
import ui.ClientPanelTest;

@Suite
@SuiteDisplayName("Warstwa UI (bez wyświetlania okien)")
@SelectClasses({GenericTableModelTest.class, InputParserTest.class, StorePanelTest.class,
        AdminPanelTest.class, ClientPanelTest.class})
public class UiTestSuite {
}
