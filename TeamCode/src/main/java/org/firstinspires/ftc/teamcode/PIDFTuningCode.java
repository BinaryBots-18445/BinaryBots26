package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

@TeleOp
public class PIDFTuningCode extends OpMode {
    public DcMotorEx topWheel;
    public DcMotorEx bottomWheel;
    public double velocity = 1415;
    double F = 0;
    double P = 0;

    double BF = 0;
    double BP = 0;
    double[] stepSizes = {10.0, 1.0, 0.1, 0.01, 0.001};
    double[] velocityIncreases = {100, 25, 10, 5, 1};
    int stepIndex = 1;
    int velocityIndex = 1;

    boolean chosenMotor = true;
    boolean on = false;

    @Override
    public void init() {
        topWheel = hardwareMap.get(DcMotorEx.class, "topTurret");
        topWheel.setDirection(DcMotorEx.Direction.REVERSE);
        topWheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        topWheel.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.FLOAT);

        bottomWheel = hardwareMap.get(DcMotorEx.class, "bottomTurret");
        bottomWheel.setDirection(DcMotorEx.Direction.REVERSE);
        bottomWheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        bottomWheel.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.FLOAT);

        PIDFCoefficients pidfCoefficients = new  PIDFCoefficients(P, 0, 0, F);
        PIDFCoefficients bottomPidfCoefficients = new  PIDFCoefficients(BP, 0, 0, BF);
        topWheel.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);
        bottomWheel.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, bottomPidfCoefficients);
        telemetry.addLine("Init Complete");
    }
    @Override
    public void loop() {
        if (gamepad1.rightBumperWasPressed()) {
            velocityIndex = (velocityIndex+1) % velocityIncreases.length;
        }
        if (gamepad1.leftBumperWasPressed()) {
            stepIndex = (stepIndex+1) % stepSizes.length;
        }
        if (gamepad1.xWasPressed()) {
            chosenMotor = !chosenMotor;
        }
        if (gamepad1.aWasPressed()) {
            velocity -= velocityIncreases[velocityIndex];
        }
        if (gamepad1.yWasPressed()) {
            velocity += velocityIncreases[velocityIndex];
        }
        if (gamepad1.dpadLeftWasPressed()) {
            if (chosenMotor) {
                F += stepSizes[stepIndex];
            } else {
                BF += stepSizes[stepIndex];
            }
        }
        if (gamepad1.dpadUpWasPressed()) {
            if (chosenMotor) {
                P += stepSizes[stepIndex];
            } else {
                BP += stepSizes[stepIndex];
            }
        }
        if (gamepad1.dpadRightWasPressed()) {
            if (chosenMotor) {
                F -= stepSizes[stepIndex];
            } else {
                BF -= stepSizes[stepIndex];
            }
        }
        if (gamepad1.dpadDownWasPressed()) {
            if (chosenMotor) {
                P -= stepSizes[stepIndex];
            } else {
                BP -= stepSizes[stepIndex];
            }
        }

        if (gamepad1.bWasPressed()) {
            on = !on;
        }

        if (chosenMotor) {
            PIDFCoefficients pidfCoefficients = new PIDFCoefficients(P,0,0,F);
            topWheel.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);
            if (on) {
                topWheel.setVelocity(velocity);
            } else {
                topWheel.setVelocity(0);
            }
            double curVelocity = topWheel.getVelocity();
            double error = velocity - curVelocity;

            telemetry.addData("Target Velocity","%.4f (A/Y)",  velocity);
            telemetry.addData("Current Velocity", curVelocity);
            telemetry.addData("Error", "%.2f", error);
            telemetry.addData("Tuning P","%.4f (D-Pad U/D)", P);
            telemetry.addData("Tuning F","%.4f (D-Pad L/R)", F);

        } else {
            PIDFCoefficients pidfCoefficients = new PIDFCoefficients(BP,0,0,BF);
            bottomWheel.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);

            if (on) {
                bottomWheel.setVelocity(velocity);
            } else {
                bottomWheel.setVelocity(0);
            }

            double curVelocity = bottomWheel.getVelocity();
            double error = velocity - curVelocity;

            telemetry.addData("Target Velocity", velocity);
            telemetry.addData("Current Velocity", "%.4f (A/Y)", curVelocity);
            telemetry.addData("Error", "%.2f", error);
            telemetry.addData("Tuning P","%.4f (D-Pad U/D)", BP);
            telemetry.addData("Tuning F","%.4f (D-Pad L/R)", BF);
        }

        telemetry.addData("Chosen Motor (True = Top, False = Bottom)", chosenMotor);
        telemetry.addData("Motor Active:", on);
        telemetry.addData("Step Size", "%.4f (Left Bumper)", stepSizes[stepIndex]);
        telemetry.addData("Velocity Step Size", "%.4f (Right Bumper)", velocityIncreases[velocityIndex]);
    }
}
