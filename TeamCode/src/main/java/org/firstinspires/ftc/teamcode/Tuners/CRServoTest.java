package org.firstinspires.ftc.teamcode.Tuners;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

@TeleOp(name = "CRServo Position Test")
public class CRServoTest extends OpMode {

    private CRServo parallaxServo;
    private AnalogInput feedbackAnalog;

    // Calibrated voltage range from your 10k + 10uF RC filter
    private final double minVoltage = 0.01;
    private final double maxVoltage = 0.45;

    // PID & Control Constants (tune these on your robot)
    private double kP = 0.002;      // Proportional gain (power per degree of error)
    private double kI = 0.0;        // Integral gain (keep 0 unless steady-state error persists)
    private double kD = 0.0005;     // Derivative gain (damping to prevent overshoot)
    private final double toleranceDeg = 2.5; // Deadband to stop jitter near target

    private double zeroOffset = 0.0;
    private double targetAngle = 90.0;
    private double filteredAngle = 0.0;

    private double integralSum = 0.0;
    private double lastError = 0.0;
    private boolean lastXState = false;

    private final ElapsedTime timer = new ElapsedTime();

    @Override
    public void init() {
        parallaxServo = hardwareMap.get(CRServo.class, "crservo");
        feedbackAnalog = hardwareMap.get(AnalogInput.class, "crsencoder");

        // Initialize filtered angle to current reading so it doesn't jump at start
        filteredAngle = readRawAngle();

        telemetry.addData("Status", "Initialized. Ready to start.");
        telemetry.update();
    }

    @Override
    public void start() {
        timer.reset();
    }

    @Override
    public void loop() {
        double dt = timer.seconds();
        timer.reset();

        // 1. Read and lightly smooth the RC-filtered analog signal
        double currentRawAngle = readRawAngle();
        filteredAngle = lowPassAngle(filteredAngle, currentRawAngle, 0.35);

        // 2. Press X to set current position as 0°
        if (gamepad1.x && !lastXState) {
            zeroOffset = filteredAngle;
            targetAngle = 0.0;
            integralSum = 0.0;
        }
        lastXState = gamepad1.x;

        // 3. Apply zero offset (0° to 360°)
        double currentAngle = wrap360(filteredAngle - zeroOffset);

        // 4. Target presets & fine adjustment on gamepad1
        if (gamepad1.a) {
            targetAngle = 0.0;
        } else if (gamepad1.b) {
            targetAngle = 90.0;
        } else if (gamepad1.y) {
            targetAngle = 180.0;
        } else if (gamepad1.dpad_up) {
            targetAngle = wrap360(targetAngle + 1.0);
        } else if (gamepad1.dpad_down) {
            targetAngle = wrap360(targetAngle - 1.0);
        } else if (gamepad1.dpadLeftWasReleased()) {
            kP += 0.001;
        } else if (gamepad1.dpadRightWasReleased()) {
            kP -= 0.001;
        }

        // 5. Shortest-path angular error (-180° to +180°)
        double error = shortestAngleError(targetAngle, currentAngle);

        // 6. PID Calculation
        double power = 0.0;
        if (Math.abs(error) > toleranceDeg && dt > 0) {
            integralSum += error * dt;
            // Prevent integral windup
            integralSum = Range.clip(integralSum, -50.0, 50.0);

            double derivative = (error - lastError) / dt;
            power = (kP * error) + (kI * integralSum) + (kD * derivative);

            // Clamp output to valid CRServo range [-1.0, 1.0]
            power = Range.clip(power, -1.0, 1.0);
        } else {
            // Inside deadband: hold still and reset integral
            integralSum = 0.0;
            power = 0.0;
        }
        lastError = error;

        // Note: If the servo spins AWAY from the target instead of toward it,
        // negate power here: parallaxServo.setPower(-power);
        parallaxServo.setPower(-power);

        // 7. Telemetry
        telemetry.addData("Controls", "A: 0° | B: 90° | Y: 180° | D-Pad: ±1° | X: Zero");
        telemetry.addData("Target", "%.1f°", targetAngle);
        telemetry.addData("Current", "%.1f°", currentAngle);
        telemetry.addData("Error", "%.1f°", error);
        telemetry.addData("Power", "%.2f", power);
        telemetry.addData("KP", "%.4f", kP);
        telemetry.update();
    }

    private double readRawAngle() {
        double rawVoltage = feedbackAnalog.getVoltage();
        double clampedVoltage = Range.clip(rawVoltage, minVoltage, maxVoltage);
        return ((clampedVoltage - minVoltage) / (maxVoltage - minVoltage)) * 360.0;
    }

    private double wrap360(double angle) {
        angle %= 360.0;
        if (angle < 0) angle += 360.0;
        return angle;
    }

    private double shortestAngleError(double target, double current) {
        double error = (target - current) % 360.0;
        if (error > 180.0) error -= 360.0;
        if (error < -180.0) error += 360.0;
        return error;
    }

    // Wrap-safe exponential smoothing for angles across the 0°/360° boundary
    private double lowPassAngle(double prev, double next, double alpha) {
        double diff = shortestAngleError(next, prev);
        return wrap360(prev + alpha * diff);
    }
}
