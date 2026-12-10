package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

@Autonomous(name = "OdometryTest", group = "Robot")
public class Odometry extends LinearOpMode {
    BBMecanumDrive drive = new BBMecanumDrive();
    public GoBildaPinpointDriver pinpoint;

    private double robotXSize = 14;
    private double robotYSize = 16;

    public void init(HardwareMap hwMap){
        pinpoint = hwMap.get(GoBildaPinpointDriver.class, "Pinpoint");
        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        pinpoint.setOffsets(3.5, 8, DistanceUnit.INCH);
        pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0.0));
        pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD, GoBildaPinpointDriver.EncoderDirection.FORWARD);
        pinpoint.resetPosAndIMU();
    }

    @Override
    public void runOpMode() {
        drive.init(hardwareMap, telemetry);
        init(hardwareMap);

        pinpoint.resetPosAndIMU();
        pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, -12, -89 , AngleUnit.DEGREES, 0.0));

        telemetry.addData("Status", "Initialized. Ready for Start.");
        telemetry.update();

        waitForStart();

        if (opModeIsActive()) {
            for (int i = 0; i < 4; i++) {
                if (!opModeIsActive()) break;

                // Move forward 2 feet (24 inches) with tolerance double-checking
             //   driveForwardInches(24.0, 0.4, 0.5);

              //  sleep(250); // Brief pause between movements

                // Turn 90 degrees
              //  turnDegrees(90.0, 0.3, 1.0);

              //  sleep(250);

                goToPose(new Pose2D(DistanceUnit.INCH, (-96 + robotXSize/2), (-96 + robotYSize/2), AngleUnit.DEGREES, pinpoint.getHeading(AngleUnit.DEGREES)), 0.3, 1,1); //moves to garden
                sleep(250);
                goToPose(new Pose2D(DistanceUnit.INCH, -48, 0, AngleUnit.DEGREES, pinpoint.getHeading(AngleUnit.DEGREES)), 0.3, 1,1);
                sleep(250);
                goToPose(new Pose2D(DistanceUnit.INCH, (-96 + robotXSize/2), (96 - robotYSize/2), AngleUnit.DEGREES, pinpoint.getHeading(AngleUnit.DEGREES)), 0.3, 1,1);
                sleep(250);
                goToPose(new Pose2D(DistanceUnit.INCH, 0, 48, AngleUnit.DEGREES, pinpoint.getHeading(AngleUnit.DEGREES)), 0.3, 1,1);
                sleep(250);
                goToPose(new Pose2D(DistanceUnit.INCH, (96 - robotXSize/2), (96 - robotYSize/2), AngleUnit.DEGREES, pinpoint.getHeading(AngleUnit.DEGREES)), 0.3, 1,1);
                sleep(250);
                goToPose(new Pose2D(DistanceUnit.INCH, 48, 0, AngleUnit.DEGREES, pinpoint.getHeading(AngleUnit.DEGREES)), 0.3, 1,1);
                sleep(250);
                goToPose(new Pose2D(DistanceUnit.INCH, (96 - robotXSize/2), (-96 + robotYSize/2), AngleUnit.DEGREES, pinpoint.getHeading(AngleUnit.DEGREES)), 0.3, 1,1);
            }

            // Example of using goToPose: Go to (X=0, Y=0, Heading=0) with 0.5 inch tolerance
            goToPose(new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0), 0.4);

            drive.stopDrive();
            telemetry.addData("Status", "Square and Return to Pose Completed!");
            telemetry.update();
        }
    }

    /**
     * Drives the robot forward by targetInches using goBILDA Pinpoint odometry.
     * Automatically double-checks and corrects if overshot or undershot based on toleranceInches.
     */
    public void driveForwardInches(double targetInches, double power, double toleranceInches) {
        pinpoint.update();
        Pose2D startPose = pinpoint.getPosition();
        double startX = startPose.getX(DistanceUnit.INCH);
        double startY = startPose.getY(DistanceUnit.INCH);

        while (opModeIsActive()) {
            pinpoint.update();
            Pose2D currentPose = pinpoint.getPosition();
            double currentX = currentPose.getX(DistanceUnit.INCH);
            double currentY = currentPose.getY(DistanceUnit.INCH);

            double distanceTraveled = Math.hypot(currentX - startX, currentY - startY);
            if (targetInches < 0) {
                distanceTraveled = -distanceTraveled;
            }

            double error = targetInches - distanceTraveled;

            telemetry.addData("Moving Forward", "Dist: %.2f / Target: %.2f (Err: %.2f in)", distanceTraveled, targetInches, error);
            telemetry.update();

            // Stop if within tolerance
            if (Math.abs(error) <= toleranceInches) {
                break;
            }

            // Correction power: reverses direction if overshot (error < 0)
            double correctionPower = Math.signum(error) * Math.min(Math.abs(power), Math.max(0.12, Math.abs(error) * 0.1));
            drive.drive(correctionPower, 0, 0);
        }

        drive.stopDrive();
    }

    public void driveForwardInches(double targetInches, double power) {
        driveForwardInches(targetInches, power, 0.5); // Default 0.5 inch tolerance
    }

    /**
     * Strafes sideways by targetInches using goBILDA Pinpoint odometry (positive = right, negative = left).
     * Automatically double-checks and corrects if overshot or undershot based on toleranceInches.
     */
    public void strafeInches(double targetInches, double power, double toleranceInches) {
        pinpoint.update();
        Pose2D startPose = pinpoint.getPosition();
        double startX = startPose.getX(DistanceUnit.INCH);
        double startY = startPose.getY(DistanceUnit.INCH);

        while (opModeIsActive()) {
            pinpoint.update();
            Pose2D currentPose = pinpoint.getPosition();
            double currentX = currentPose.getX(DistanceUnit.INCH);
            double currentY = currentPose.getY(DistanceUnit.INCH);

            double distanceTraveled = Math.hypot(currentX - startX, currentY - startY);
            if (targetInches < 0) {
                distanceTraveled = -distanceTraveled;
            }

            double error = targetInches - distanceTraveled;

            telemetry.addData("Strafing", "Dist: %.2f / Target: %.2f (Err: %.2f in)", distanceTraveled, targetInches, error);
            telemetry.update();

            // Stop if within tolerance
            if (Math.abs(error) <= toleranceInches) {
                break;
            }

            // Correction power: reverses strafe direction if overshot (error < 0)
            double correctionPower = Math.signum(error) * Math.min(Math.abs(power), Math.max(0.12, Math.abs(error) * 0.1));
            drive.drive(0, correctionPower, 0);
        }

        drive.stopDrive();
    }

    public void strafeInches(double targetInches, double power) {
        strafeInches(targetInches, power, 0.5); // Default 0.5 inch tolerance
    }

    /**
     * Turns the robot by targetDegrees using goBILDA Pinpoint odometry.
     * Double-checks and corrects if overshot or undershot based on toleranceDegrees.
     */
    public void turnDegrees(double targetDegrees, double power, double toleranceDegrees) {
        pinpoint.update();
        double startHeading = pinpoint.getPosition().getHeading(AngleUnit.DEGREES);
        double targetHeading = startHeading + targetDegrees;

        while (opModeIsActive()) {
            pinpoint.update();
            double currentHeading = pinpoint.getPosition().getHeading(AngleUnit.DEGREES);

            double headingError = targetHeading - currentHeading;
            while (headingError > 180) headingError -= 360;
            while (headingError < -180) headingError += 360;

            telemetry.addData("Turning", "Current: %.2f / Target: %.2f (Err: %.2f deg)", currentHeading, targetHeading, headingError);
            telemetry.update();

            if (Math.abs(headingError) <= toleranceDegrees) {
                break;
            }

            double correctionPower = Math.signum(headingError) * Math.min(Math.abs(power), Math.max(0.1, Math.abs(headingError) * 0.02));
            drive.drive(0, 0, correctionPower);
        }

        drive.stopDrive();
    }

    public void turnDegrees(double targetDegrees, double power) {
        turnDegrees(targetDegrees, power, 1.0); // Default 1.0 degree tolerance
    }

    /**
     * Drives, strafes, and turns the robot directly to a specific target Pose2D (X inches, Y inches, Heading degrees).
     * Continuously corrects if overshot or undershot until within position and heading tolerances.
     */
    public void goToPose(Pose2D targetPose, double maxPower, double posToleranceInches, double headingToleranceDegrees) {
        double targetX = targetPose.getX(DistanceUnit.INCH);
        double targetY = targetPose.getY(DistanceUnit.INCH);
        double targetHeading = targetPose.getHeading(AngleUnit.DEGREES);

        while (opModeIsActive()) {
            pinpoint.update();
            Pose2D currentPose = pinpoint.getPosition();
            double currentX = currentPose.getX(DistanceUnit.INCH);
            double currentY = currentPose.getY(DistanceUnit.INCH);
            double currentHeading = currentPose.getHeading(AngleUnit.DEGREES);

            double xError = targetX - currentX;
            double yError = targetY - currentY;
            double distanceError = Math.hypot(xError, yError);

            double headingError = targetHeading - currentHeading;
            while (headingError > 180) headingError -= 360;
            while (headingError < -180) headingError += 360;

            telemetry.addData("GoToPose Target", "X:%.1f Y:%.1f H:%.1f", targetX, targetY, targetHeading);
            telemetry.addData("Current Pose", "X:%.1f Y:%.1f H:%.1f", currentX, currentY, currentHeading);
            telemetry.addData("Errors", "PosErr: %.2f in, HeadErr: %.2f deg", distanceError, headingError);
            telemetry.update();

            if (distanceError <= posToleranceInches && Math.abs(headingError) <= headingToleranceDegrees) {
                break; // Target reached within tolerances
            }

            // Calculate drive, strafe, and rotation correction powers proportionally
            double forwardPower = Math.min(maxPower, Math.max(-maxPower, xError * 0.08));
            double strafePower = Math.min(maxPower, Math.max(-maxPower, yError * 0.08));
            double rotatePower = Math.min(0.5, Math.max(-0.5, headingError * 0.02));

            // Enforce minimum power threshold so motor overcomes friction when close
            if (distanceError > posToleranceInches) {
                if (Math.abs(forwardPower) < 0.12 && Math.abs(xError) > 0.1) forwardPower = Math.signum(xError) * 0.12;
                if (Math.abs(strafePower) < 0.12 && Math.abs(yError) > 0.1) strafePower = Math.signum(yError) * 0.12;
            }
            if (Math.abs(headingError) > headingToleranceDegrees) {
                if (Math.abs(rotatePower) < 0.1) rotatePower = Math.signum(headingError) * 0.1;
            }

            drive.drive(forwardPower, strafePower, rotatePower);
        }

        drive.stopDrive();
    }

    public void goToPose(Pose2D targetPose, double maxPower) {
        goToPose(targetPose, maxPower, 0.5, 1.0); // Default 0.5 inch position tolerance, 1.0 deg heading tolerance
    }
}
