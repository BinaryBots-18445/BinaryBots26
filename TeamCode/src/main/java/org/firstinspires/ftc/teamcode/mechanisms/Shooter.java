package org.firstinspires.ftc.teamcode.mechanisms;

import static java.lang.Math.abs;

import com.acmerobotics.roadrunner.Vector2d;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

public class Shooter {
    public DcMotorEx topWheel;
    public DcMotorEx bottomWheel;
    Servos servos = new Servos();
    public double turretAngle;
    public double distance;
    double p = 10; //8
    double i = 0;
    double d = 0.3;
    double f = 12.2;//11.62 // Variable for PID overshooting. 32767/maxVelocity(2820) /12.65 normal 13.85
    private double nominalVoltage = 14;
    private double topTargetVelocity = 1415;
    private double bottomTargetVelocity = 1415;
    private double lastSentF = 0;
    private double lastTargetVelocity = 0;
    private final double VoltageTolerance = 0.05;
    private VoltageSensor batterySensor;

    public double topSnapChangeAmount = 30;
    public double bottomSnapChangeAmount = 30;
    public double topP = 50;
    public double bottomP = 50;
    public double topF = 15;
    public double bottomF = 13.4;
    public enum Direction {
        FORWARD,
        BACKWARD,
        STOPPED
    }

    public void init(HardwareMap hwMap){
        batterySensor = hwMap.get(VoltageSensor.class, "Control Hub");

        topWheel = hwMap.get(DcMotorEx.class, "topTurret");
        topWheel.setDirection(DcMotorEx.Direction.REVERSE);
        topWheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        topWheel.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.FLOAT);

        bottomWheel = hwMap.get(DcMotorEx.class, "bottomTurret");
        bottomWheel.setDirection(DcMotorEx.Direction.REVERSE);
        bottomWheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        bottomWheel.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.FLOAT);

        PIDFCoefficients topPidfCoefficients = new PIDFCoefficients(topP,0,0,topF);
        topWheel.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, topPidfCoefficients);
        PIDFCoefficients bottomPidfCoefficients = new PIDFCoefficients(bottomP,0,0,bottomF);
        bottomWheel.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, bottomPidfCoefficients);


    }

  /*  public void setPIDFBasedOnVoltage () {
        double currentVoltage = batterySensor.getVoltage();
        if (currentVoltage < 1) {currentVoltage = nominalVoltage;}

        double compensatedF = f *(nominalVoltage/currentVoltage);

       // motor.setVelocityPIDFCoefficients(p,i,d,compensatedF);

        if (Math.abs(compensatedF - lastSentF) > VoltageTolerance || targetVelocity != lastTargetVelocity) {
            motor.setVelocityPIDFCoefficients(p,i,d, compensatedF);

            lastSentF = compensatedF;
            lastTargetVelocity = targetVelocity;
        }
    } */
    public void stopshooter(){
        topWheel.setVelocity(0);
        bottomWheel.setVelocity(0);
    }

    public void powershooter(DcMotorEx motor) {
        motor.setPower(1);
    }

    public void runshooter(double Velocity, DcMotorEx motor) {
        if (motor == topWheel) {
            topTargetVelocity = Velocity;
           // if ((topWheel.getVelocity() - topTargetVelocity) > topSnapChangeAmount) {
           //     topWheel.setPower(1);
           // } else {
                topWheel.setVelocity(Velocity);
           // }
        } else if (motor == bottomWheel) {
            bottomTargetVelocity = Velocity;
            //if ((bottomWheel.getVelocity() - bottomTargetVelocity) > bottomSnapChangeAmount) {
             //   bottomWheel.setPower(1);
           // } else {
               bottomWheel.setVelocity(Velocity);
           // }
        }
       // setPIDFBasedOnVoltage();
       // motor.setVelocity(Velocity);
       // setPIDFBasedOnVoltage();
       // motor.setVelocity(Velocity);
    }

    // our turret should rotate
    // rotateTurret

    public double findRotation(double targetX, double targetY, double turretX, double turretY) {
        turretAngle = Math.atan((targetX - turretX)/(targetY - turretY));
        return turretAngle;
    }

    public double findDistance(double targetX, double targetY, double turretX, double turretY) {
        distance = Math.sqrt(Math.pow((targetX - turretX), 2) + Math.pow((targetY - turretY), 2));
        return distance;
    }
    public void rotateTurret(double angle) {
    }

    public void changeP(double p, DcMotorEx motor) {
        if (motor == topWheel) {
            topP += p;
            PIDFCoefficients topPidfCoefficients = new PIDFCoefficients(topP,0,0,15);//1485
            topWheel.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, topPidfCoefficients);
        } else {
            bottomP += p;
            PIDFCoefficients bottomPidfCoefficients = new PIDFCoefficients(bottomP,0,0,13.4);//12.8360
            bottomWheel.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, bottomPidfCoefficients);
        }
    }
    /**
     * Calculates the servo position (0.0 to 1.0) needed to aim the turret at a target Vector2d,
     * using the current robot Pose2D.
     *
     * Mapping:
     *   setPosition(0.5) = 0 degrees (facing straight forward)
     *   setPosition(1.0) = +45 degrees (turned left)
     *   setPosition(0.0) = -45 degrees (turned right)
     */
    public double calculateTurretServoPosition(Pose2D robotPose, Vector2d targetVector) {
        double robotX = robotPose.getX(DistanceUnit.INCH);
        double robotY = robotPose.getY(DistanceUnit.INCH);
        double robotHeadingDeg = robotPose.getHeading(AngleUnit.DEGREES);

        double dx = targetVector.x - robotX;
        double dy = targetVector.y - robotY;

        // Calculate absolute field angle to target in degrees
        double fieldAngleDeg = Math.toDegrees(Math.atan2(dy, dx));

        // Calculate relative angle from robot heading to target
        double relativeAngleDeg = fieldAngleDeg - robotHeadingDeg;

        // Normalize relative angle to [-180, 180]
        while (relativeAngleDeg > 180) relativeAngleDeg -= 360;
        while (relativeAngleDeg < -180) relativeAngleDeg += 360;

        // Convert angle to servo position (0.5 = 0 deg, 1.0 = 45 deg)
        double servoPosition = 0.5 + (relativeAngleDeg / 90.0);

        // Clamp to valid servo range [0.0, 1.0]
        return Math.max(0.0, Math.min(1.0, servoPosition));
    }

    /**
     * Rotates the turret servo to face the target Vector2d using the current robot Pose2D.
     */
    public void rotateTurretToTarget(Servo turretRotator, Pose2D robotPose, Vector2d targetVector) {
        if (turretRotator != null) {
            double position = calculateTurretServoPosition(robotPose, targetVector);
            turretRotator.setPosition(position);
        }
    }

}
