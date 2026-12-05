package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class Servos {
public Servo pollenCollector;
public Servo storageLever;
public Servo turretRotator;

double leverOff = 0.6;
double leverOn = 0.47;
double position = 0;

public void init(HardwareMap hwMap){
    pollenCollector = hwMap.get(Servo.class, "pollenCollector");
    storageLever = hwMap.get(Servo.class, "storageLever");
    turretRotator = hwMap.get(Servo.class, "turretRotator");
    pollenCollector.setDirection(Servo.Direction.REVERSE);
}

public void changePostion(Servo servo, boolean math){ // testing
    if (math){
        position += 0.1;
        //servo.setPower(1);
    } else {
        position -= 0.1;
        //servo.setPower(-1);
    }
    //Clamp position between 0.0 and 1.0 (valid FTC servo range)
    position = Math.max(0.0, Math.min(1.0, position));
    servo.setPosition(position);
}
public void activatePollenCollector(boolean power) { // change
    if (power) {
        pollenCollector.setPosition(0);
    } else {
        pollenCollector.setPosition(0.98);
    }
}
public void activateLever(boolean power) {
    if (power) {
        storageLever.setPosition(leverOn);
    } else {
        storageLever.setPosition(leverOff);
    }
}
}

