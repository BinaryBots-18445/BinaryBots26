package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

public class Intake {
    public DcMotorEx intakeMotor;

    public enum Direction {
        FORWARD,
        BACKWARD,
        STOPPED,
        PULSING
    }

    public void init(HardwareMap hwMap){
        intakeMotor = hwMap.get(DcMotorEx.class, "intakeMotor");
        intakeMotor.setDirection(DcMotorEx.Direction.FORWARD);
        intakeMotor.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        intakeMotor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        PIDFCoefficients topPidfCoefficients = new PIDFCoefficients(5,0,0,15);//1485
        intakeMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, topPidfCoefficients);
    }

    public void runIntakeForwards(double velocity){
        intakeMotor.setVelocity(velocity);
    }

    public void stopIntake(){
        intakeMotor.setPower(0);
    }

    public void runIntakeBackwards(){
        intakeMotor.setPower(-0.8);
    }
}
