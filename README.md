Robot Motion Project
Description

This project implements a robot simulation program in Java. The robot moves on an N × N grid and supports commands for initialization, movement, turning, pen control, grid printing, and history replay.

Features

Grid initialization (I n)

Move forward (M n)

Turn right (R)

Turn left (L)

Pen up / Pen down (U / D)

Print current state (C)

Print grid (P)

Replay history (H)

Quit (Q)
Technologies Used

Java 17

Maven

JUnit 5

How to Run

Compile:

mvn clean compile


Run tests:

mvn clean test


Run application:

mvn exec:java
Unit Testing

All core functionalities are verified using JUnit tests.

Example test summary:

Tests run: 7, Failures: 0, Errors: 0, Skipped: 0

Author

Godfred Kuwornu
Concordia University
COEN 6761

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
