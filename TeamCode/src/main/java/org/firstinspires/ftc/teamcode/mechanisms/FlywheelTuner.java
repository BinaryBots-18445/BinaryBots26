package org.firstinspires.ftc.teamcode.mechanisms;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@Config
@TeleOp(name = "Flywheel PIDF Tuner", group = "Tuning")
public class FlywheelTuner extends LinearOpMode {

    // Live-editable variables in FTC Dashboard (Right Sidebar -> FlywheelTuner)
    public static double TARGET_MOTOR_RPM = 1380.0; // 1380 RPM = 644 ticks/sec

    public static double P_LOWER = 0.0;
    public static double F_LOWER = 11.7;

    public static double P_TOP = 0.0;
    public static double F_TOP = 11.7;

    public static double TOLERANCE_TICKS_PER_SEC = 20.0;

    // Bare REV HD Hex Motor = 28 ticks per revolution
    private static final double TICKS_PER_REV = 28.0;

    @Override
    public void runOpMode() {
        // Send telemetry to both the Driver Station and FTC Dashboard Graph
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        DcMotorEx lowerFlywheel = hardwareMap.get(DcMotorEx.class, "lowerFlywheel");
        DcMotorEx topFlywheel = hardwareMap.get(DcMotorEx.class, "topFlywheel");

        // Reverse one motor here if needed so both spin the game piece forward
        // topFlywheel.setDirection(DcMotorSimple.Direction.REVERSE);

        lowerFlywheel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        topFlywheel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        lowerFlywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        topFlywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        boolean lowerEnabled = false;
        boolean topEnabled = false;

        boolean lastA = false;
        boolean lastB = false;
        boolean lastX = false;

        telemetry.addLine("Ready! Controls:");
        telemetry.addLine("A = Toggle Lower Wheel | B = Toggle Top Wheel | X = Toggle Both");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            // Gamepad toggles (press once to turn on/off)
            if (gamepad1.a && !lastA) {
                lowerEnabled = !lowerEnabled;
            }
            if (gamepad1.b && !lastB) {
                topEnabled = !topEnabled;
            }
            if (gamepad1.x && !lastX) {
                boolean newState = !(lowerEnabled && topEnabled);
                lowerEnabled = newState;
                topEnabled = newState;
            }
            lastA = gamepad1.a;
            lastB = gamepad1.b;
            lastX = gamepad1.x;

            // Continuously apply live Dashboard PIDF edits
            lowerFlywheel.setVelocityPIDFCoefficients(P_LOWER, 0.0, 0.0, F_LOWER);
            topFlywheel.setVelocityPIDFCoefficients(P_TOP, 0.0, 0.0, F_TOP);

            double targetTicksPerSec = (TARGET_MOTOR_RPM / 60.0) * TICKS_PER_REV;

            // Run enabled wheels at target velocity, coast disabled wheels
            if (lowerEnabled) {
                lowerFlywheel.setVelocity(targetTicksPerSec);
            } else {
                lowerFlywheel.setPower(0.0);
            }

            if (topEnabled) {
                topFlywheel.setVelocity(targetTicksPerSec);
            } else {
                topFlywheel.setPower(0.0);
            }

            double lowerVel = lowerFlywheel.getVelocity();
            double topVel = topFlywheel.getVelocity();

            boolean readyToFire = lowerEnabled && topEnabled &&
                    Math.abs(lowerVel - targetTicksPerSec) < TOLERANCE_TICKS_PER_SEC &&
                    Math.abs(topVel - targetTicksPerSec) < TOLERANCE_TICKS_PER_SEC;

            // Telemetry values automatically appear as selectable lines in FTC Dashboard Graph
            telemetry.addData("Target Velocity (ticks/s)", targetTicksPerSec);
            telemetry.addData("Lower Velocity (ticks/s)", lowerVel);
            telemetry.addData("Top Velocity (ticks/s)", topVel);
            telemetry.addData("Lower Enabled (A)", lowerEnabled);
            telemetry.addData("Top Enabled (B)", topEnabled);
            telemetry.addData("Ready To Fire", readyToFire);
            telemetry.update();
        }
    }
}