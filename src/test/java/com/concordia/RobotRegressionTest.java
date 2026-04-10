package com.concordia;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RobotRegressionTest {

    private PrintStream originalOut;
    private ByteArrayOutputStream outContent;

    @BeforeEach
    void captureStdOut() {
        originalOut = System.out;
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void restoreStdOut() {
        System.setOut(originalOut);
    }

    @Test
    void boundaryMoveNorthShouldStopAtTopEdgeAndMarkPath() {
        RobotController controller = new RobotController(3);

        controller.execute("I 3");
        controller.execute("D");
        controller.execute("M 10");

        Robot robot = controller.getRobot();
        assertEquals(0, robot.getX());
        assertEquals(2, robot.getY());
        assertEquals(Robot.Direction.NORTH, robot.getFacing());
        assertTrue(robot.isPenDown());

        int[][] floor = robot.getFloor();
        assertEquals(1, floor[0][0]);
        assertEquals(1, floor[1][0]);
        assertEquals(1, floor[2][0]);
    }

    @Test
    void boundaryMoveWestFromOriginShouldNotLeaveGrid() {
        RobotController controller = new RobotController(4);

        controller.execute("I 4");
        controller.execute("D");
        controller.execute("L");
        controller.execute("M 2");

        Robot robot = controller.getRobot();
        assertEquals(0, robot.getX());
        assertEquals(0, robot.getY());
        assertEquals(Robot.Direction.WEST, robot.getFacing());
        assertEquals(1, robot.getFloor()[0][0]);
    }

    @Test
    void boundaryMoveEastAndSouthShouldStopAtGridEdges() {
        RobotController controller = new RobotController(3);

        controller.execute("I 3");
        controller.execute("D");
        controller.execute("R");
        controller.execute("M 5");

        Robot robot = controller.getRobot();
        assertEquals(2, robot.getX());
        assertEquals(0, robot.getY());
        assertEquals(Robot.Direction.EAST, robot.getFacing());
        assertTrue(robot.isPenDown());
        assertEquals(1, robot.getFloor()[0][0]);
        assertEquals(1, robot.getFloor()[0][1]);
        assertEquals(1, robot.getFloor()[0][2]);

        controller.execute("R");
        controller.execute("M 5");

        assertEquals(2, robot.getX());
        assertEquals(0, robot.getY());
        assertEquals(Robot.Direction.SOUTH, robot.getFacing());
        assertEquals(1, robot.getFloor()[0][2]);
        assertEquals(1, robot.getFloor()[0][1]);
        assertEquals(1, robot.getFloor()[0][0]);
    }

    @Test
    void commandProcessingSequenceShouldKeepStateConsistent() {
        RobotController controller = new RobotController(5);

        controller.execute("I 5");
        controller.execute("D");
        controller.execute("M 2");
        controller.execute("R");
        controller.execute("M 3");
        controller.execute("U");
        controller.execute("L");
        controller.execute("M 1");

        Robot robot = controller.getRobot();
        assertEquals(3, robot.getX());
        assertEquals(3, robot.getY());
        assertEquals(Robot.Direction.NORTH, robot.getFacing());
        assertFalse(robot.isPenDown());

        int[][] floor = robot.getFloor();
        assertEquals(1, floor[0][0]);
        assertEquals(1, floor[1][0]);
        assertEquals(1, floor[2][0]);
        assertEquals(1, floor[2][1]);
        assertEquals(1, floor[2][2]);
        assertEquals(1, floor[2][3]);
        assertEquals(0, floor[3][3]);
    }

    @Test
    void initializeShouldResetRobotStateAndFloor() {
        RobotController controller = new RobotController(5);

        controller.execute("D");
        controller.execute("M 2");
        controller.execute("R");
        controller.execute("M 1");

        controller.execute("I 2");

        Robot robot = controller.getRobot();
        assertEquals(2, robot.getSize());
        assertEquals(0, robot.getX());
        assertEquals(0, robot.getY());
        assertEquals(Robot.Direction.NORTH, robot.getFacing());
        assertFalse(robot.isPenDown());

        int[][] expected = new int[][] { {0, 0}, {0, 0} };
        assertArrayEquals(expected, robot.getFloor());
    }

    @Test
    void invalidOrBlankCommandsShouldNotChangeRobotState() {
        RobotController controller = new RobotController(3);

        controller.execute("I 3");
        controller.execute("D");

        Robot before = controller.getRobot();
        int beforeX = before.getX();
        int beforeY = before.getY();
        Robot.Direction beforeFacing = before.getFacing();
        boolean beforePen = before.isPenDown();

        controller.execute(null);
        controller.execute("   ");
        controller.execute("Z");

        Robot after = controller.getRobot();
        assertEquals(beforeX, after.getX());
        assertEquals(beforeY, after.getY());
        assertEquals(beforeFacing, after.getFacing());
        assertEquals(beforePen, after.isPenDown());
        assertTrue(outContent.toString().contains("Invalid Command"));
    }

    @Test
    void malformedNumericInputShouldThrowAndPreserveState() {
        RobotController controller = new RobotController(4);

        controller.execute("I 4");
        controller.execute("D");
        controller.execute("M 1");

        Robot robot = controller.getRobot();
        int beforeX = robot.getX();
        int beforeY = robot.getY();
        Robot.Direction beforeFacing = robot.getFacing();
        boolean beforePen = robot.isPenDown();

        assertThrows(NumberFormatException.class, () -> controller.execute("M two"));

        assertEquals(beforeX, robot.getX());
        assertEquals(beforeY, robot.getY());
        assertEquals(beforeFacing, robot.getFacing());
        assertEquals(beforePen, robot.isPenDown());
    }

    @Test
    void lowerCaseCommandsShouldBeProcessedCorrectly() {
        RobotController controller = new RobotController(4);

        controller.execute("i 4");
        controller.execute("d");
        controller.execute("m 2");
        controller.execute("r");
        controller.execute("m 1");

        Robot robot = controller.getRobot();
        assertEquals(1, robot.getX());
        assertEquals(2, robot.getY());
        assertEquals(Robot.Direction.EAST, robot.getFacing());
        assertTrue(robot.isPenDown());
        assertEquals(1, robot.getFloor()[0][0]);
        assertEquals(1, robot.getFloor()[1][0]);
        assertEquals(1, robot.getFloor()[2][0]);
        assertEquals(1, robot.getFloor()[2][1]);
    }

    @Test
    void historyShouldTrackCommandsAndExcludeHistoryAndQuit() {
        RobotController controller = new RobotController(3);

        controller.execute("I 3");
        controller.execute("D");
        controller.execute("M 1");
        controller.execute("H");
        controller.execute("Q");

        List<String> history = controller.getRobot().getHistory();
        assertEquals(6, history.size());
        assertEquals("I 3", history.get(0));
        assertEquals("D", history.get(1));
        assertEquals("M 1", history.get(2));
        assertFalse(history.contains("H"));
        assertFalse(history.contains("Q"));
    }

    @Test
    void replayHistoryShouldReproduceProgrammedEndState() {
        RobotController controller = new RobotController(3);

        controller.execute("I 3");
        controller.execute("D");
        controller.execute("M 1");
        controller.execute("R");
        controller.execute("M 1");

        assertDoesNotThrow(() -> controller.execute("H"));

        Robot robot = controller.getRobot();
        assertEquals(1, robot.getX());
        assertEquals(1, robot.getY());
        assertEquals(Robot.Direction.EAST, robot.getFacing());
        assertTrue(robot.isPenDown());
        assertEquals(1, robot.getFloor()[0][0]);
        assertEquals(1, robot.getFloor()[1][0]);
        assertEquals(1, robot.getFloor()[1][1]);
    }
}
