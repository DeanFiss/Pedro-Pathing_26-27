package org.firstinspires.ftc.teamcode.Tuners;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Hardware;
@TeleOp
public class GateServoMinMaxPosTuner extends OpMode {

    private double servoPosition;
    Hardware Hardware;

    @Override
    public void init() {
        Hardware = new Hardware(hardwareMap);

    }



    @Override
    public void loop() {
        if (gamepad1.dpad_up) {
            servoPosition += 0.001;
        } if (gamepad1.dpad_down) {
            servoPosition -= 0.001;
        }


        servoPosition = Math.max(0.0, Math.min(1.0, servoPosition));

        Hardware.Gate.setPosition(servoPosition);

        telemetry.addLine("Use DPAD UP and DPAD DOWN to move the gate");
        telemetry.addLine("");
        telemetry.addData("Current Servo Position", "%.4f", servoPosition);
        telemetry.update();
    }
}
