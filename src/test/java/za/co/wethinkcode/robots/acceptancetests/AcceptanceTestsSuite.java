package za.co.wethinkcode.robots.acceptancetests;


import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses({
        LaunchRobotTestsWorld1x1.class,
        LaunchRobotTestsWorld2x2.class,
        LookAroundTests1x1.class,
        LookAroundTests2x2.class,
        MoveForwardTestsWorld1x1.class,
        MoveForwardTestWorld2x2.class,
        StateRobotTests.class

})
public class AcceptanceTestsSuite {
}

