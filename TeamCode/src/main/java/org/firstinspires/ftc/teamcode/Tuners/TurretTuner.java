package org.firstinspires.ftc.teamcode.Tuners;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Constants.TurretConstants;
import org.firstinspires.ftc.teamcode.Hardware;
import org.firstinspires.ftc.teamcode.SubAssemblies.TurretController;

@TeleOp
public class TurretTuner extends OpMode {

    private Hardware hardware;
    private TurretController turret;

    @Override
    public void init() {
        hardware = new Hardware(hardwareMap);
        turret = new TurretController();
        telemetry.addData("Status", "Initialized. Ready to tune.");
        telemetry.update();
    }

    @Override
    public void start() {
        turret.resetTimer();
    }

    @Override
    public void loop() {
        if (gamepad2.dpad_left) {
            turret.startZeroing(-1);
        } else if (gamepad2.dpad_right) {
            turret.startZeroing(1);
        }

        if (gamepad1.a) {
            turret.setTargetAngle(0.0);
        } else if (gamepad1.b) {
            turret.setTargetAngle(90.0);
        } else if (gamepad1.x) {
            turret.setTargetAngle(-90.0);
        } else if (gamepad1.y) {
            turret.setTargetAngle(150.0);
        } else if (gamepad1.dpad_up) {
            turret.setTargetAngle(turret.getTargetAngle() + 1.0);
        } else if (gamepad1.dpad_down) {
            turret.setTargetAngle(turret.getTargetAngle() - 1.0);
        }

        if (gamepad1.dpadLeftWasReleased()) {
            TurretConstants.kP += 0.0005;
        } else if (gamepad1.dpadRightWasReleased()) {
            TurretConstants.kP = Math.max(0.0, TurretConstants.kP - 0.0005);
        } else if (gamepad1.rightBumperWasReleased()) {
            TurretConstants.kD += 0.0001;
        } else if (gamepad1.leftBumperWasReleased()) {
            TurretConstants.kD = Math.max(0.0, TurretConstants.kD - 0.0001);
        }

        turret.update();

        telemetry.addData("GP1 Targets", "A: 0° | B: +90° | X: -90° | Y: +150° | Up/Down: ±1°");
        telemetry.addData("GP1 Gains", "Dpad L/R: ±kP | Bumpers L/R: ±kD");
        telemetry.addData("GP2 Zero", "Dpad Left/Right -> Magnetic Limit Switch");
        telemetry.addData("Limit Switch", turret.isLimitSwitchTriggered() ? "TRIGGERED" : "OPEN");
        telemetry.addData("Target", "%.1f°", turret.getTargetAngle());
        telemetry.addData("Current", "%.1f°", turret.getCurrentAngle());
        telemetry.addData("Error", "%.1f°", turret.getError());
        telemetry.addData("Power", "%.2f", turret.getLastPower());
        telemetry.addData("kP / kD", "kP: %.4f | kD: %.5f", TurretConstants.kP, TurretConstants.kD);
        telemetry.update();
    }

    @Override
    public void stop() {
        if (turret != null) {
            turret.stop();
        }
    }
}