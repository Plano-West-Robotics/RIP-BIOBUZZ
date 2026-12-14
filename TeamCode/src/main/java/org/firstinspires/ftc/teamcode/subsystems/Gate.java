package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class Gate {
    private final Servo gate;
    public static double GATE_CLOSED_POSITION = 0.15;
    public static double GATE_OPEN_POSITION = 0.7;
    public Gate(HardwareMap hardwareMap) {
        gate = hardwareMap.get(Servo.class, "gate");
        closeGate();
    }

    public void openGate() {
        gate.setPosition(GATE_OPEN_POSITION);
    }
    public void closeGate() {gate.setPosition(GATE_CLOSED_POSITION);}
}
