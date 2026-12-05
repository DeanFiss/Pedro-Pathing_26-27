package org.firstinspires.ftc.teamcode.Auto;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.behaviors.InterruptedBehavior;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Constants.IntakeConstants;
import org.firstinspires.ftc.teamcode.Constants.ShooterConstants;
import org.firstinspires.ftc.teamcode.Hardware;

public class AutoCommands {
    public static int currentPresetIndex = 0;
    public static double TargetVelocity;
    public static double TargetHoodAngle;
    private static ElapsedTime intakeTimer = new ElapsedTime();
    private static ElapsedTime flowerTimer = new ElapsedTime();
    private static ElapsedTime shootTimer = new ElapsedTime();

    public static Command Idle = Command.build()
            .setExecute(() -> {
                org.firstinspires.ftc.teamcode.Hardware.FlowerRampLeft.setPosition(IntakeConstants.LEFT_FLOWER_RAMP_SERVO_UP_POS);
                org.firstinspires.ftc.teamcode.Hardware.FlowerRampRight.setPosition(IntakeConstants.RIGHT_FLOWER_RAMP_SERVO_UP_POS);
                org.firstinspires.ftc.teamcode.Hardware.IntakeBarLeft.setPosition(IntakeConstants.LEFT_INTAKE_SERVO_UP_POS);
                org.firstinspires.ftc.teamcode.Hardware.IntakeBarRight.setPosition(IntakeConstants.RIGHT_INTAKE_SERVO_UP_POS);
                org.firstinspires.ftc.teamcode.Hardware.IntakeLeft.setVelocity(IntakeConstants.INTAKE_IDLE_VELOCITY);
                org.firstinspires.ftc.teamcode.Hardware.IntakeRight.setVelocity(IntakeConstants.INTAKE_IDLE_VELOCITY);
                TargetHoodAngle = 0.012 * org.firstinspires.ftc.teamcode.SubAssemblies.Shooter.distanceFromLimelightToGoalInches - 0.3;
                TargetVelocity = 8 * org.firstinspires.ftc.teamcode.SubAssemblies.Shooter.distanceFromLimelightToGoalInches + 1160;
                org.firstinspires.ftc.teamcode.Hardware.FlyWheel.setVelocity(TargetVelocity);
                org.firstinspires.ftc.teamcode.Hardware.Hood.setPosition(TargetHoodAngle);
                Hardware.Gate.setPosition(ShooterConstants.GATE_SERVO_CLOSED);
            })
            .setDone(() -> false)
            .setPriority(-1)
            .setInterruptedBehavior(InterruptedBehavior.SUSPEND)
            .requiring(
                    org.firstinspires.ftc.teamcode.Hardware.FlowerRampLeft,
                    org.firstinspires.ftc.teamcode.Hardware.FlowerRampRight,
                    org.firstinspires.ftc.teamcode.Hardware.IntakeBarLeft,
                    org.firstinspires.ftc.teamcode.Hardware.IntakeBarRight,
                    org.firstinspires.ftc.teamcode.Hardware.IntakeLeft,
                    org.firstinspires.ftc.teamcode.Hardware.IntakeRight,
                    org.firstinspires.ftc.teamcode.Hardware.FlyWheel,
                    org.firstinspires.ftc.teamcode.Hardware.Hood,
                    org.firstinspires.ftc.teamcode.Hardware.Gate);

    public static Command Intake = Command.build()
            .setStart(() -> {
                intakeTimer.reset();
            })
            .setExecute(() -> {
                org.firstinspires.ftc.teamcode.Hardware.IntakeLeft.setVelocity(IntakeConstants.INTAKE_VELOCITY);
                org.firstinspires.ftc.teamcode.Hardware.IntakeRight.setVelocity(IntakeConstants.INTAKE_VELOCITY);
                org.firstinspires.ftc.teamcode.Hardware.IntakeBarLeft.setPosition(IntakeConstants.LEFT_INTAKE_SERVO_DOWN_POS);
                org.firstinspires.ftc.teamcode.Hardware.IntakeBarRight.setPosition(IntakeConstants.RIGHT_INTAKE_SERVO_DOWN_POS);
            })
            .setDone(() -> intakeTimer.seconds() >= IntakeConstants.AUTO_INTAKE_TIME || org.firstinspires.ftc.teamcode.SubAssemblies.Intake.ishasFour())
            .requiring(
                    org.firstinspires.ftc.teamcode.Hardware.IntakeLeft,
                    org.firstinspires.ftc.teamcode.Hardware.IntakeRight,
                    org.firstinspires.ftc.teamcode.Hardware.IntakeBarLeft,
                    org.firstinspires.ftc.teamcode.Hardware.IntakeBarRight);

    public static Command FlowerIntake = Command.build()
            .setStart(() -> {
                flowerTimer.reset();
            })
            .setExecute(() -> {
                org.firstinspires.ftc.teamcode.Hardware.FlowerRampLeft.setPosition(IntakeConstants.LEFT_FLOWER_RAMP_SERVO_DOWN_POS);
                org.firstinspires.ftc.teamcode.Hardware.FlowerRampRight.setPosition(IntakeConstants.RIGHT_FLOWER_RAMP_SERVO_DOWN_POS);
                org.firstinspires.ftc.teamcode.Hardware.IntakeBarLeft.setPosition(IntakeConstants.LEFT_INTAKE_SERVO_DOWN_POS);
                org.firstinspires.ftc.teamcode.Hardware.IntakeBarRight.setPosition(IntakeConstants.RIGHT_INTAKE_SERVO_DOWN_POS);
                org.firstinspires.ftc.teamcode.Hardware.IntakeLeft.setVelocity(IntakeConstants.INTAKE_VELOCITY);
                org.firstinspires.ftc.teamcode.Hardware.IntakeRight.setVelocity(IntakeConstants.INTAKE_VELOCITY);
            })
            .setDone(() -> flowerTimer.seconds() >= IntakeConstants.AUTO_FLOWER_INTAKE_TIME || org.firstinspires.ftc.teamcode.SubAssemblies.Intake.ishasFour())
            .requiring(
                    org.firstinspires.ftc.teamcode.Hardware.FlowerRampLeft,
                    org.firstinspires.ftc.teamcode.Hardware.FlowerRampRight,
                    org.firstinspires.ftc.teamcode.Hardware.IntakeBarLeft,
                    org.firstinspires.ftc.teamcode.Hardware.IntakeBarRight,
                    org.firstinspires.ftc.teamcode.Hardware.IntakeLeft,
                    org.firstinspires.ftc.teamcode.Hardware.IntakeRight);

    public static Command Shoot = Command.build()
            .setStart(() -> {
                shootTimer.reset();
            })
            .setExecute(() -> {
                TargetHoodAngle = 0.012 * org.firstinspires.ftc.teamcode.SubAssemblies.Shooter.distanceFromLimelightToGoalInches - 0.3;
                TargetVelocity = 8 * org.firstinspires.ftc.teamcode.SubAssemblies.Shooter.distanceFromLimelightToGoalInches + 1160;
                org.firstinspires.ftc.teamcode.Hardware.FlyWheel.setVelocity(TargetVelocity);
                org.firstinspires.ftc.teamcode.Hardware.Hood.setPosition(TargetHoodAngle);
                org.firstinspires.ftc.teamcode.Hardware.IntakeRight.setVelocity(IntakeConstants.INTAKE_VELOCITY);
                org.firstinspires.ftc.teamcode.Hardware.IntakeLeft.setVelocity(IntakeConstants.INTAKE_VELOCITY);
                org.firstinspires.ftc.teamcode.Hardware.Gate.setPosition(ShooterConstants.GATE_SERVO_OPEN);
            })
            .setDone(() -> shootTimer.seconds() >= ShooterConstants.AUTO_SHOOTER_TIME)
            .setEnd(endCondition -> {
                currentPresetIndex += 1;
                org.firstinspires.ftc.teamcode.Hardware.Gate.setPosition(ShooterConstants.GATE_SERVO_CLOSED);
            })
            .requiring(
                    org.firstinspires.ftc.teamcode.Hardware.IntakeRight,
                    org.firstinspires.ftc.teamcode.Hardware.IntakeLeft,
                    org.firstinspires.ftc.teamcode.Hardware.Gate,
                    org.firstinspires.ftc.teamcode.Hardware.FlyWheel,
                    org.firstinspires.ftc.teamcode.SubAssemblies.Shooter.distanceFromLimelightToGoalInches);

    public static Command Off = Command.build()
            .setExecute(() -> {
                org.firstinspires.ftc.teamcode.Hardware.FlowerRampLeft.setPosition(IntakeConstants.LEFT_FLOWER_RAMP_SERVO_UP_POS);
                org.firstinspires.ftc.teamcode.Hardware.FlowerRampRight.setPosition(IntakeConstants.RIGHT_FLOWER_RAMP_SERVO_UP_POS);
                org.firstinspires.ftc.teamcode.Hardware.IntakeBarLeft.setPosition(IntakeConstants.LEFT_INTAKE_SERVO_UP_POS);
                org.firstinspires.ftc.teamcode.Hardware.IntakeBarRight.setPosition(IntakeConstants.RIGHT_INTAKE_SERVO_UP_POS);
                Hardware.Hood.setPosition(ShooterConstants.HOOD_SERVO_MIN_POS);
                Hardware.Gate.setPosition(ShooterConstants.GATE_SERVO_CLOSED);
                org.firstinspires.ftc.teamcode.Hardware.FlyWheel.setVelocity(0);
                org.firstinspires.ftc.teamcode.Hardware.IntakeLeft.setVelocity(0);
                org.firstinspires.ftc.teamcode.Hardware.IntakeRight.setVelocity(0);
            })
            .requiring(
                    org.firstinspires.ftc.teamcode.Hardware.FlyWheel,
                    org.firstinspires.ftc.teamcode.Hardware.FlowerRampLeft,
                    org.firstinspires.ftc.teamcode.Hardware.FlowerRampRight,
                    org.firstinspires.ftc.teamcode.Hardware.IntakeBarLeft,
                    org.firstinspires.ftc.teamcode.Hardware.IntakeBarRight,
                    org.firstinspires.ftc.teamcode.Hardware.IntakeLeft,
                    org.firstinspires.ftc.teamcode.Hardware.IntakeRight,
                    Hardware.Gate,
                    Hardware.Hood);
}