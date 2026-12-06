package org.firstinspires.ftc.teamcode.Auto;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Constants.IntakeConstants;
import org.firstinspires.ftc.teamcode.Constants.ShooterConstants;
import org.firstinspires.ftc.teamcode.Hardware;
import org.firstinspires.ftc.teamcode.SubAssemblies.Intake;
import org.firstinspires.ftc.teamcode.SubAssemblies.Shooter;

public class AutoCommands {
    public static int currentPresetIndex = 0;
    public static double TargetVelocity;
    public static double TargetHoodAngle;
    private static boolean shooterAtSpeed = false;
    private static double safeDistance;
    public static boolean isIntaking = false;
    public static boolean isFlowerIntaking = false;
    public static boolean isShooting = false;
    public static boolean isOff = false;

    private static ElapsedTime intakeTimer = new ElapsedTime();
    private static ElapsedTime flowerTimer = new ElapsedTime();
    private static ElapsedTime shootTimer = new ElapsedTime();

    public static void updateSubsystems() {
        if (isOff) {
            Hardware.FlowerRampLeft.setPosition(IntakeConstants.LEFT_FLOWER_RAMP_SERVO_UP_POS);
            Hardware.FlowerRampRight.setPosition(IntakeConstants.RIGHT_FLOWER_RAMP_SERVO_UP_POS);
            Hardware.IntakeBarLeft.setPosition(IntakeConstants.LEFT_INTAKE_SERVO_UP_POS);
            Hardware.IntakeBarRight.setPosition(IntakeConstants.RIGHT_INTAKE_SERVO_UP_POS);
            Hardware.Hood.setPosition(ShooterConstants.HOOD_SERVO_MIN_POS);
            Hardware.Gate.setPosition(ShooterConstants.GATE_SERVO_CLOSED);
            Hardware.FlyWheel.setVelocity(0);
            Hardware.IntakeLeft.setVelocity(0);
            Hardware.IntakeRight.setVelocity(0);
            return;
        }

        if (isIntaking || isFlowerIntaking) {
            Hardware.IntakeBarLeft.setPosition(IntakeConstants.LEFT_INTAKE_SERVO_DOWN_POS);
            Hardware.IntakeBarRight.setPosition(IntakeConstants.RIGHT_INTAKE_SERVO_DOWN_POS);
        } else {
            Hardware.IntakeBarLeft.setPosition(IntakeConstants.LEFT_INTAKE_SERVO_UP_POS);
            Hardware.IntakeBarRight.setPosition(IntakeConstants.RIGHT_INTAKE_SERVO_UP_POS);
        }

        if (isFlowerIntaking) {
            Hardware.FlowerRampLeft.setPosition(IntakeConstants.LEFT_FLOWER_RAMP_SERVO_DOWN_POS);
            Hardware.FlowerRampRight.setPosition(IntakeConstants.RIGHT_FLOWER_RAMP_SERVO_DOWN_POS);
        } else {
            Hardware.FlowerRampLeft.setPosition(IntakeConstants.LEFT_FLOWER_RAMP_SERVO_UP_POS);
            Hardware.FlowerRampRight.setPosition(IntakeConstants.RIGHT_FLOWER_RAMP_SERVO_UP_POS);
        }

        if (isIntaking || isFlowerIntaking || isShooting) {
            Hardware.IntakeLeft.setVelocity(IntakeConstants.INTAKE_VELOCITY);
            Hardware.IntakeRight.setVelocity(IntakeConstants.INTAKE_VELOCITY);
        } else {
            Hardware.IntakeLeft.setVelocity(IntakeConstants.INTAKE_IDLE_VELOCITY);
            Hardware.IntakeRight.setVelocity(IntakeConstants.INTAKE_IDLE_VELOCITY);
        }

        safeDistance = Shooter.CanSee ? Shooter.distanceFromLimelightToGoalInches : 35.0;
        TargetHoodAngle = 0.012 * safeDistance - 0.3;
        TargetVelocity = 8 * safeDistance + 1160;
        Hardware.FlyWheel.setVelocity(TargetVelocity);
        Hardware.Hood.setPosition(TargetHoodAngle);

        if (isShooting) {
            double currentVel = Hardware.FlyWheel.getVelocity();
            double highThreshold = TargetVelocity * 0.95;
            double lowThreshold = TargetVelocity * 0.80;

            if (!shooterAtSpeed && currentVel >= highThreshold) {
                shooterAtSpeed = true;
            }

            if (shooterAtSpeed && currentVel >= lowThreshold) {
                Hardware.Gate.setPosition(ShooterConstants.GATE_SERVO_OPEN);
            } else {
                Hardware.Gate.setPosition(ShooterConstants.GATE_SERVO_CLOSED);
            }
        } else {
            Hardware.Gate.setPosition(ShooterConstants.GATE_SERVO_CLOSED);
        }
    }

    public static Command Intake = Command.build()
            .setStart(() -> {
                org.firstinspires.ftc.teamcode.SubAssemblies.Intake.reset();
                intakeTimer.reset();
                isIntaking = true;
            })
            .setDone(() -> intakeTimer.seconds() >= IntakeConstants.AUTO_INTAKE_TIME ||
                    (intakeTimer.seconds() >= 0.2 && org.firstinspires.ftc.teamcode.SubAssemblies.Intake.ishasFour()))
            .setEnd(interrupted -> isIntaking = false);

    public static Command FlowerIntake = Command.build()
            .setStart(() -> {
                org.firstinspires.ftc.teamcode.SubAssemblies.Intake.reset();
                flowerTimer.reset();
                isFlowerIntaking = true;
            })
            .setDone(() -> flowerTimer.seconds() >= IntakeConstants.AUTO_FLOWER_INTAKE_TIME ||
                    (flowerTimer.seconds() >= 0.2 && org.firstinspires.ftc.teamcode.SubAssemblies.Intake.ishasFour()))
            .setEnd(interrupted -> isFlowerIntaking = false);

    public static Command Shoot = Command.build()
            .setStart(() -> {
                Shooter.reset();
                shooterAtSpeed = false;
                isShooting = true;
            })
            .setDone(() -> Shooter.DoneShooting())
            .setEnd(interrupted -> {
                isShooting = false;
                currentPresetIndex += 1;
            });
    public static void reset() {
        isOff = false;
        isIntaking = false;
        isFlowerIntaking = false;
        isShooting = false;
        shooterAtSpeed = false;
    }

    public static Command Off = Command.build()
            .setStart(() -> isOff = true);
}