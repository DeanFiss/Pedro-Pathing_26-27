package org.firstinspires.ftc.teamcode.SubAssemblies;

import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.Constants.TurretConstants;
import org.firstinspires.ftc.teamcode.Hardware;

public class TurretController {

    private double filteredServoAngle1 = 0.0;
    private double lastFilteredServoAngle1 = 0.0;
    private int servoTurnCount1 = 0;

    private double filteredServoAngle2 = 0.0;
    private double lastFilteredServoAngle2 = 0.0;
    private int servoTurnCount2 = 0;

    private double zeroOffsetTurretDeg = 0.0;

    private double currentAngle = 0.0;
    private double targetAngle = 0.0;
    private double lastError = 0.0;
    private double integralSum = 0.0;
    private double lastPower = 0.0;

    private int zeroingDirection = 0;
    private boolean lastLimitTriggered = false;

    private final ElapsedTime timer = new ElapsedTime();
    private boolean timerStarted = false;

    public TurretController() {
        filteredServoAngle1 = readRawServoAngle1();
        lastFilteredServoAngle1 = filteredServoAngle1;

        filteredServoAngle2 = readRawServoAngle2();
        lastFilteredServoAngle2 = filteredServoAngle2;

        double avgStartServoDeg = (filteredServoAngle1 + filteredServoAngle2) / 2.0;
        zeroOffsetTurretDeg = (avgStartServoDeg / TurretConstants.GEAR_RATIO) - TurretConstants.LIMIT_SWITCH_ANGLE_DEG;
    }

    public void resetTimer() {
        timer.reset();
        timerStarted = true;
    }

    public void startZeroing(int direction) {
        if (direction != 0) {
            zeroingDirection = direction > 0 ? 1 : -1;
            integralSum = 0.0;
        }
    }

    public void setTargetAngle(double angleDeg) {
        if (zeroingDirection != 0) {
            return;
        }
        targetAngle = Range.clip(angleDeg, TurretConstants.TURRET_MIN_DEG, TurretConstants.TURRET_MAX_DEG);
    }

    public void update() {
        double dt = timerStarted ? timer.seconds() : 0.0;
        timer.reset();
        timerStarted = true;

        double raw1 = readRawServoAngle1();
        filteredServoAngle1 = lowPassAngle(filteredServoAngle1, raw1, TurretConstants.FILTER_ALPHA);
        double unwrapped1 = updateUnwrappedTurretAngle1(filteredServoAngle1, lastFilteredServoAngle1);
        lastFilteredServoAngle1 = filteredServoAngle1;

        double raw2 = readRawServoAngle2();
        filteredServoAngle2 = lowPassAngle(filteredServoAngle2, raw2, TurretConstants.FILTER_ALPHA);
        double unwrapped2 = updateUnwrappedTurretAngle2(filteredServoAngle2, lastFilteredServoAngle2);
        lastFilteredServoAngle2 = filteredServoAngle2;

        double unwrappedTurretDeg = (unwrapped1 + unwrapped2) / 2.0;

        boolean limitTriggered = isLimitSwitchTriggered();
        currentAngle = unwrappedTurretDeg - zeroOffsetTurretDeg;
        double power = 0.0;

        if (zeroingDirection != 0) {
            if (limitTriggered) {
                anchorZero();
                power = 0.0;
            } else {
                power = zeroingDirection * TurretConstants.ZEROING_POWER;
            }
        } else {
            if (limitTriggered && !lastLimitTriggered) {
                anchorZero();
            }

            double clampedTarget = Range.clip(targetAngle, TurretConstants.TURRET_MIN_DEG, TurretConstants.TURRET_MAX_DEG);
            double error = clampedTarget - currentAngle;

            if (Math.abs(error) > TurretConstants.toleranceDeg && dt > 0) {
                integralSum = Range.clip(integralSum + (error * dt), -50.0, 50.0);
                double derivative = (error - lastError) / dt;
                power = (TurretConstants.kP * error) + (TurretConstants.kI * integralSum) + (TurretConstants.kD * derivative);
                power = Range.clip(power, -1.0, 1.0);
            } else {
                integralSum = 0.0;
                power = 0.0;
            }
            lastError = error;
        }

        if (currentAngle >= TurretConstants.TURRET_MAX_DEG && power > 0) {
            power = 0.0;
        } else if (currentAngle <= TurretConstants.TURRET_MIN_DEG && power < 0) {
            power = 0.0;
        }

        lastLimitTriggered = limitTriggered;
        lastPower = power;

        Hardware.crservo1.setPower(-power);
        Hardware.crservo2.setPower(-power);
    }

    public void stop() {
        if (Hardware.crservo1 != null) {
            Hardware.crservo1.setPower(0.0);
        }
        if (Hardware.crservo2 != null) {
            Hardware.crservo2.setPower(0.0);
        }
    }

    private void anchorZero() {
        servoTurnCount1 = 0;
        servoTurnCount2 = 0;
        double avgServoDeg = (filteredServoAngle1 + filteredServoAngle2) / 2.0;
        zeroOffsetTurretDeg = (avgServoDeg / TurretConstants.GEAR_RATIO) - TurretConstants.LIMIT_SWITCH_ANGLE_DEG;
        currentAngle = TurretConstants.LIMIT_SWITCH_ANGLE_DEG;
        targetAngle = TurretConstants.LIMIT_SWITCH_ANGLE_DEG;
        zeroingDirection = 0;
        integralSum = 0.0;
        lastError = 0.0;
    }

    private double readRawServoAngle1() {
        double rawVoltage = Hardware.crsencoder1.getVoltage();
        double clampedVoltage = Range.clip(rawVoltage, TurretConstants.MIN_VOLTAGE, TurretConstants.MAX_VOLTAGE);
        return ((clampedVoltage - TurretConstants.MIN_VOLTAGE) / (TurretConstants.MAX_VOLTAGE - TurretConstants.MIN_VOLTAGE)) * 360.0;
    }

    private double readRawServoAngle2() {
        double rawVoltage = Hardware.crsencoder2.getVoltage();
        double clampedVoltage = Range.clip(rawVoltage, TurretConstants.MIN_VOLTAGE, TurretConstants.MAX_VOLTAGE);
        return ((clampedVoltage - TurretConstants.MIN_VOLTAGE) / (TurretConstants.MAX_VOLTAGE - TurretConstants.MIN_VOLTAGE)) * 360.0;
    }

    private double updateUnwrappedTurretAngle1(double currentServoAngle, double prevServoAngle) {
        double delta = currentServoAngle - prevServoAngle;
        if (delta < -180.0) {
            servoTurnCount1++;
        } else if (delta > 180.0) {
            servoTurnCount1--;
        }
        double totalServoDeg = (servoTurnCount1 * 360.0) + currentServoAngle;
        return totalServoDeg / TurretConstants.GEAR_RATIO;
    }

    private double updateUnwrappedTurretAngle2(double currentServoAngle, double prevServoAngle) {
        double delta = currentServoAngle - prevServoAngle;
        if (delta < -180.0) {
            servoTurnCount2++;
        } else if (delta > 180.0) {
            servoTurnCount2--;
        }
        double totalServoDeg = (servoTurnCount2 * 360.0) + currentServoAngle;
        return totalServoDeg / TurretConstants.GEAR_RATIO;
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

    private double lowPassAngle(double prev, double next, double alpha) {
        double diff = shortestAngleError(next, prev);
        return wrap360(prev + alpha * diff);
    }

    public double getCurrentAngle() { return currentAngle; }
    public double getTargetAngle() { return targetAngle; }
    public double getError() { return targetAngle - currentAngle; }
    public double getLastPower() { return lastPower; }
    public boolean isZeroing() { return zeroingDirection != 0; }
    public int getZeroingDirection() { return zeroingDirection; }
    public boolean isLimitSwitchTriggered() { return Hardware.limitSwitch.isPressed(); }
}