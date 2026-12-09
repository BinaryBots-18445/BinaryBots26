package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.acmerobotics.roadrunner.Vector2d;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.mechanisms.AprilTagWebcam;
import org.firstinspires.ftc.teamcode.mechanisms.BBMecanumDrive;
import org.firstinspires.ftc.teamcode.mechanisms.Hopper;
import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.mechanisms.Servos;
import org.firstinspires.ftc.teamcode.mechanisms.Shooter;

/*
 * This is the driver oriented op mode for BB 2026 season using mecanum drive.
 */
@Config
@TeleOp
public class DriverOrientedOp extends OpMode {

    BBMecanumDrive drive = new BBMecanumDrive();
    Intake intake = new Intake();
    AprilTagWebcam aTag = new AprilTagWebcam();
    //Hopper hopper = new Hopper();
    Shooter shooter = new Shooter();
    Servos servos = new Servos();
    GoBildaPinpointDriver pinpoint;

    enum Alliance { // which alliance we are on
        RED, BLUE
    }

    // Default to RED so it's never null if drivers forget to press a button

    private Alliance alliance = Alliance.RED;


    // Drivetrain variables
    double forward;
    double strafe;
    double rotate;

    boolean slowMode = false;

    Pose2D pose;
    double x;
    double y;
    double heading;

    Vector2d target;
    Vector2d blueHiveUp = new Vector2d(24, 24);
    Vector2d blueHiveDown = new Vector2d(24, -24);
    Vector2d redHiveUp = new Vector2d(-24, -24);
    Vector2d redHiveDown = new Vector2d(-24, 24);

    // Intake variables
    boolean intakeForward = false;
    boolean intakeBackward = false;
    Intake.Direction intakeDirection = Intake.Direction.STOPPED;
    private boolean prevIntakeForward = false;
    private boolean prevIntakeBackward = false;

    public static double intakeVelocity = 1250;
    ElapsedTime pulseTimer = new com.qualcomm.robotcore.util.ElapsedTime();
    private boolean pulseState = false;
    public static double intakeOffTime = 500;
    public static double intakeOnTime = 50;

    // Hopper variables
    boolean hopperForward = false;
    boolean hopperBackward = false;
    Hopper.Direction hopperDirection = Hopper.Direction.STOPPED;
    private boolean prevHopperForward = false;
    private boolean prevHopperBackward = false;

    // Shooter variables
    boolean shooterForward = false;
    boolean shooterBackward = false;
    public static double topShooterPower = 1390;
    public static double bottomShooterPower = 1390;
    boolean shooterStart = false;
    Shooter.Direction shooterDirection = Shooter.Direction.STOPPED;
    private boolean prevShooterForward = false;
    private boolean prevShooterBackward = false;
    boolean topPowerIncreased = false;
    boolean bottomPowerIncreased = false;
    boolean topPowerDecreased = false;
    boolean bottomPowerDecreased = false;
    boolean increaseTopPower = false;
    boolean increaseBottomPower = false;
    boolean decreaseTopPower = false;
    boolean decreaseBottomPower = false;
    // Slow mode Variables
    boolean enableSlowMode = false;
    boolean slowModeEnabled = false;
    double speedMult = 1;
    public static double Slow = 0.5;

    //Servo Variables
    boolean increasePosition;
    boolean raise;
    boolean fall;
    boolean raised = false;
    boolean fell = false;

    //Odometry Variables
    public Pose2D startPosition = new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES,0.0);

    @Override
    public void init() {
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

       drive.init(hardwareMap, this.telemetry);
       intake.init(hardwareMap);
       //hopper.init(hardwareMap);
       servos.init(hardwareMap);
       shooter.init(hardwareMap); //added shooter init

       // aTag.init(hardwareMap, this.telemetry);
        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "Pinpoint");
        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        pinpoint.setOffsets(3.5,8, DistanceUnit.INCH) // 15 length, 17 width
        ; // configure offsets
        pinpoint.resetPosAndIMU();
        pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES,0.0));
        pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD, GoBildaPinpointDriver.EncoderDirection.FORWARD);


        telemetry.addData("Initialization", "Init complete");
        telemetry.update();
    }

    @Override
    public void init_loop() {
        if (gamepad1.b) {
            alliance = Alliance.RED;
            target = redHiveDown; // add hive tracking based on alliance
        } else if (gamepad1.x) {
            alliance = Alliance.BLUE;
            target = blueHiveDown;
        }

        telemetry.addData("Selected Alliance", alliance);
        telemetry.addLine("Press B for RED | Press X for BLUE");
    }

    @Override
    public void loop() {
        // update odometry and set data
        pinpoint.update();

        pose = pinpoint.getPosition();
        x = pose.getX(DistanceUnit.INCH);
        y = pose.getY(DistanceUnit.INCH);
        heading = pose.getHeading(AngleUnit.DEGREES);

        // Drivetrain inputs
        //CHECK: If robot is not moving correctly, check the stick inputs and scalar values
        //CHECK: all names in hardware map
        forward = gamepad1.left_stick_y * -1 * speedMult; // inverted y input
        strafe = gamepad1.left_stick_x * speedMult;
        rotate = gamepad1.right_stick_x * speedMult;
        enableSlowMode = gamepad1.a; // Enable slow mode (50% speed)

        // Gamepad2 inputs
        intakeForward = gamepad2.left_bumper;
        intakeBackward = gamepad2.left_trigger_pressed;

        shooterForward = gamepad2.right_bumper; // toggle FORWARD -> PULSE -> STOP
        shooterBackward = gamepad2.right_trigger_pressed; // toggle BACKWARDS -> STOP

        increaseTopPower = gamepad2.dpad_up;
        increaseBottomPower = gamepad2.dpad_right;
        decreaseTopPower = gamepad2.dpad_down;
        decreaseBottomPower = gamepad2.dpad_left;

        increasePosition = gamepad2.y; // Opens the blocker and allows the turret to fire
        raise = gamepad2.x; // Raises the pollen mechanism
        fall = gamepad2.b; // Drops the pollen mechanism

        //DRIVING
        if (enableSlowMode && ! slowModeEnabled) {
            slowMode = !slowMode; //toggle
            if (slowMode) {
                speedMult = Slow;
            } else {
                speedMult = 1;
            }
        }
        slowModeEnabled = enableSlowMode;

        drive.drive(forward, strafe, rotate);

        // INTAKE CONTROLS
        if (intakeForward && !prevIntakeForward) {
            if (intakeDirection == Intake.Direction.PULSING) { // if pulsing stop
                intake.stopIntake();
                intakeDirection = Intake.Direction.STOPPED;
            } else if (intakeDirection == Intake.Direction.STOPPED) { // if stopped start
                intakeDirection = Intake.Direction.FORWARD;
                intake.runIntakeForwards(intakeVelocity);
            } else if (intakeDirection == Intake.Direction.FORWARD) { // if running pulse
                intakeDirection = Intake.Direction.PULSING;
                pulseTimer.reset();
                pulseState = true;
                intake.runIntakeForwards(intakeVelocity);
            }
        } else if (intakeBackward && !prevIntakeBackward) {
            if (intakeDirection == Intake.Direction.BACKWARD) {
                intake.stopIntake();
                intakeDirection = Intake.Direction.STOPPED;
            } else {
                intake.runIntakeBackwards();
                intakeDirection = Intake.Direction.BACKWARD;
            }
        }
        prevIntakeForward = intakeForward;
        prevIntakeBackward = intakeBackward;

        // Non-blocking pulse handler
        if (intakeDirection == Intake.Direction.PULSING) {
            if (pulseState && pulseTimer.milliseconds() >= intakeOnTime) {
                intake.stopIntake();
                pulseState = false;
                pulseTimer.reset();
            } else if (!pulseState && pulseTimer.milliseconds() >= intakeOffTime) {
                intake.runIntakeForwards(intakeVelocity);
                pulseState = true;
                pulseTimer.reset();
            }
        }
        if (intakeDirection == Intake.Direction.STOPPED) {
            intake.stopIntake();
        }

        // SHOOTER CONTROLS
        if (increaseTopPower && !topPowerIncreased) {
            topShooterPower += 25;
        }
        if (decreaseTopPower && !topPowerDecreased) {
            topShooterPower -= 25;
        }
        if (increaseBottomPower && !bottomPowerIncreased) {
            bottomShooterPower += 25;
        }
        if (decreaseBottomPower && !bottomPowerDecreased) {
            bottomShooterPower -= 25;
        }
        topPowerIncreased = increaseTopPower;
        topPowerDecreased = decreaseTopPower;
        bottomPowerIncreased = increaseBottomPower;
        bottomPowerDecreased = decreaseBottomPower;

        if (shooterForward && !prevShooterForward) {
            if (shooterDirection == Shooter.Direction.FORWARD) {
                shooter.stopshooter();
                shooterDirection = Shooter.Direction.STOPPED;
            } else {
                shooter.runshooter(topShooterPower, shooter.topWheel);
                shooter.runshooter(bottomShooterPower, shooter.bottomWheel);
                shooterDirection = Shooter.Direction.FORWARD;
            }
        } else if (shooterBackward && !prevShooterBackward) {
            if (shooterDirection == Shooter.Direction.BACKWARD) {
                shooter.stopshooter();
                shooterDirection = Shooter.Direction.STOPPED;
            } else {
                shooter.runshooter(-topShooterPower, shooter.topWheel);
                shooter.runshooter(-bottomShooterPower, shooter.bottomWheel);
                shooterDirection = Shooter.Direction.BACKWARD;
            }
        }
        prevShooterForward = shooterForward;
        prevShooterBackward = shooterBackward;

        // Continuously update motor velocities in real-time if shooter is running
        if (shooterDirection == Shooter.Direction.FORWARD) {
            shooter.runshooter(topShooterPower, shooter.topWheel);
            shooter.runshooter(bottomShooterPower, shooter.bottomWheel);
        } else if (shooterDirection == Shooter.Direction.BACKWARD) {
            shooter.runshooter(-topShooterPower, shooter.topWheel);
            shooter.runshooter(-bottomShooterPower, shooter.bottomWheel);
        }

        //SERVOS
       /* redundant and should be changed with new flower collectors
        if (gamepad2.x && !xPressedLast) {
            pusher.changePostion();
        }
        xPressedLast = gamepad2.x;*/

        servos.activateLever(!increasePosition); // turns lever on if button pressed

        if (raise && !raised) {
            servos.activatePollenCollector(true);
        }
        if (fall && !fell) {
            servos.activatePollenCollector(false);
        }

        fell = fall;
        raised = raise;

       /* if (gamepad1.dpadUpWasPressed()) {
            shooter.changeP(1, shooter.topWheel);
        }
        if (gamepad1.dpadLeftWasPressed()) {
            shooter.changeP(1, shooter.bottomWheel);
        }
        if (gamepad1.dpadDownWasPressed()) {
            shooter.changeP(-1, shooter.topWheel);
        }
        if (gamepad1.dpadRightWasPressed()) {
            shooter.changeP(-1, shooter.bottomWheel);
        }*/

        // HOPPER CONTROLS (Toggle with debouncing)
      /*  if (hopperForward && !prevHopperForward) {
            if (hopperDirection == Hopper.Direction.FORWARD) {
                hopper.stophopper();
                hopperDirection = Hopper.Direction.STOPPED;
            } else {
                hopper.runhopperForwards();
                hopperDirection = Hopper.Direction.FORWARD;
            }
        } else if (hopperBackward && !prevHopperBackward) {
            if (hopperDirection == Hopper.Direction.BACKWARD) {
                hopper.stophopper();
                hopperDirection = Hopper.Direction.STOPPED;
            } else {
                hopper.runhopperBackwards();
                hopperDirection = Hopper.Direction.BACKWARD;
            }
        }
        prevHopperForward = hopperForward;
        prevHopperBackward = hopperBackward;*/

        telemetry.addData("Intake State", intakeDirection);
        telemetry.addData("Shooter State", shooterDirection);
        telemetry.addData("Hopper State", hopperDirection);
        telemetry.addData("SlowMode", speedMult);
        telemetry.addLine("-------");

        telemetry.addData("Top Shooter Power", topShooterPower);
        telemetry.addData("Bottom Shooter Power", bottomShooterPower);

        telemetry.addData("Top Shooter Velocity", shooter.topWheel.getVelocity());
        telemetry.addData("Bottom Shooter Velocity", shooter.bottomWheel.getVelocity());

        telemetry.addLine("-------");


        //telemetry.addData("Robot X", x);
        //telemetry.addData("Robot Y", y);
        //telemetry.addData("Rotation", heading);
       // telemetry.addData("ServoPosition", servos.pollenCollector.getPosition());
        telemetry.update();
    }
}