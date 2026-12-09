package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.mechanisms.AprilTagWebcam;
import org.firstinspires.ftc.teamcode.mechanisms.BBMecanumDrive;
import org.firstinspires.ftc.teamcode.mechanisms.HardwareControl;
import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.mechanisms.Odometry;
import org.firstinspires.ftc.teamcode.mechanisms.Servos;
import org.firstinspires.ftc.teamcode.mechanisms.Shooter;

@Autonomous (name="Auto", group="Robot")

public class Auto extends LinearOpMode {
    HardwareControl hc;
    Servos servos = new Servos();
    BBMecanumDrive drive = new BBMecanumDrive();
    Intake intake = new Intake();
    AprilTagWebcam aTag = new AprilTagWebcam();
    Shooter shooter = new Shooter();
    DriverOrientedOp driver = new DriverOrientedOp();
    Odometry odometry = new Odometry();

    double TOLERANCE_TICKS_PER_SEC = 10;

    public void runOpMode() {
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
        hc = new HardwareControl(this);
        ElapsedTime runtime = new ElapsedTime();

        shooter.init(hardwareMap);
        intake.init(hardwareMap);
        servos.init(hardwareMap);
        drive.init(hardwareMap, telemetry);
        odometry.init(hardwareMap);

        waitForStart();


        boolean run_once = true;
        runtime.reset();
        while(opModeIsActive()) {

            if(run_once) {
                shooter.runshooter(1390, shooter.topWheel);
                shooter.runshooter(1380, shooter.bottomWheel);
                for (int x = 0; x < 20; x++) {
                    // Check if speed is in the target range
                    while (Math.abs(shooter.bottomWheel.getVelocity() - 1380) > TOLERANCE_TICKS_PER_SEC ||
                            Math.abs(shooter.topWheel.getVelocity() - 1390) > TOLERANCE_TICKS_PER_SEC) {
                        // For debugging purposes
                        telemetry.addData("Top flywheel Velocity", shooter.topWheel.getVelocity());
                        telemetry.addData("Bottom flywheel Velocity", shooter.bottomWheel.getVelocity());
                        telemetry.addData("Time Passed", runtime.seconds());
                        telemetry.addData("Checks", x);
                        telemetry.update();
                        sleep(10); // Wait

                        if (runtime.seconds() > 10) {
                            break;
                        }
                    }

                    sleep(1);
                }

                servos.activateLever(false);
                for (int i = 0; i < 10; i++) {
                    intake.runIntakeForwards(1250);
                    sleep(50);
                    intake.stopIntake();
                    sleep(500);
                    if (runtime.seconds() > 20) {
                        break;
                    }
                }
            }
            intake.stopIntake();
            shooter.stopshooter();


           // hc.fourWheelTurnRobotDegrees(90);
           // hc.mechanumMoveRobotForwardInches(200);
           // hc.mechanumMoveRobotBackwardsInches(48);
            // hc.fourWheelTurnRobotDegrees(-90);

          //  hc.mechanumMoveRobotBackwardsInches(100);
          //  hc.mechanumStrafeLeftInches(-61);

            hc.mechanumMoveRobotForwardInches(10); // changed to fix broken wheel
            hc.mechanumStrafeLeftInches(30);
            hc.mechanumMoveRobotForwardInches(150); //85
            /*hc.mechanumStrafeLeftInches(27); // calibrate
            hc.mechanumMoveRobotForwardInches(20);
            hc.mechanumStrafeLeftInches(-5);*/

            driver.startPosition = odometry.pinpoint.getPosition();
            break;
        }
   }
}
