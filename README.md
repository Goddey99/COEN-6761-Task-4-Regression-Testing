Task 4 - Regression Testing

This task focuses on the development team's response to QA findings by creating and executing regression tests for recently updated Robot Simulator behavior.

Task Goal

Verify that recent fixes do not introduce regressions in:

- Boundary validation
- Invalid input handling
- Command processing

Regression Test Scope

The regression suite validates:

- Existing functionality remains correct after fixes
- Edge cases and previously fragile scenarios
- State-based behavior (position, direction, pen state, floor markings)
- Boundary and invalid input validation

Implementation

A dedicated JUnit 5 regression test class was added:

- src/test/java/com/concordia/RobotRegressionTest.java

How to Run Task 4 Tests

Run only regression tests:

mvn -Dtest=RobotRegressionTest test

Run full project tests:

mvn clean test

Test and Coverage Outcome

- Regression suite: 10 tests, 0 failures, 0 errors
- Full suite: 30 tests, 0 failures, 0 errors
- JaCoCo instruction coverage: 100%
- JaCoCo line coverage: 100%
- JaCoCo branch coverage: 98% (1 branch not covered in Robot)

Conclusion

Task 4 requirements are satisfied by adding regression tests, running them against the introduced changes, and reporting test and coverage metrics.
