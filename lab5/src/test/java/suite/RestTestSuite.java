package suite;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;
import rest.RestApiIntegrationTest;
import rest.controller.BranchControllerTest;
import rest.controller.LaptopControllerTest;
import rest.controller.RatingControllerTest;
import rest.controller.StoreManagerControllerTest;
import rest.service.StoreServiceTest;

@Suite
@SuiteDisplayName("REST API: kontrolery (MockMvc), serwis i test integracyjny")
@SelectClasses({LaptopControllerTest.class, BranchControllerTest.class, StoreManagerControllerTest.class,
        RatingControllerTest.class, StoreServiceTest.class, RestApiIntegrationTest.class})
public class RestTestSuite {
}
