package org.firstinspires.ftc.teamcode.Auto;

import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.behaviors.InterruptedBehavior;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Constants.IntakeConstants;
import org.firstinspires.ftc.teamcode.Constants.ShooterConstants;
import org.firstinspires.ftc.teamcode.Hardware;
import org.firstinspires.ftc.teamcode.SubAssemblies.Shooter;

public class AutoCommands {
    public static int currentPresetIndex = 0;
    public static double TargetVelocity;
    public static double TargetHoodAngle;
    private static boolean shooterAtSpeed = false;
    private static double safeDistance;
    private static ElapsedTime intakeTimer = new ElapsedTime();
    private static ElapsedTime flowerTimer = new ElapsedTime();
    private static ElapsedTime shootTimer = new ElapsedTime();

    public static Command Idle = Command.build()
            .setExecute(() -> {
                Hardware.FlowerRampLeft.setPosition(IntakeConstants.LEFT_FLOWER_RAMP_SERVO_UP_POS);
                Hardware.FlowerRampRight.setPosition(IntakeConstants.RIGHT_FLOWER_RAMP_SERVO_UP_POS);
                Hardware.IntakeBarLeft.setPosition(IntakeConstants.LEFT_INTAKE_SERVO_UP_POS);
                Hardware.IntakeBarRight.setPosition(IntakeConstants.RIGHT_INTAKE_SERVO_UP_POS);
                Hardware.Gate.setPosition(ShooterConstants.GATE_SERVO_CLOSED);

                Hardware.IntakeLeft.setVelocity(IntakeConstants.INTAKE_IDLE_VELOCITY);
                Hardware.IntakeRight.setVelocity(IntakeConstants.INTAKE_IDLE_VELOCITY);

                double safeDistance = Shooter.CanSee ?
                        Shooter.distanceFromLimelightToGoalInches : 35.0;

                TargetHoodAngle = 0.012 * safeDistance - 0.3;
                TargetVelocity = 8 * safeDistance + 1160;

                Hardware.FlyWheel.setVelocity(TargetVelocity);
                Hardware.Hood.setPosition(TargetHoodAngle);
            })
            .setDone(() -> false)
            .setPriority(-1)
            .setInterruptedBehavior(InterruptedBehavior.SUSPEND)
            .requiring(
                    Hardware.FlowerRampLeft,
                    Hardware.FlowerRampRight,
                    Hardware.IntakeBarLeft,
                    Hardware.IntakeBarRight,
                    Hardware.IntakeLeft,
                    Hardware.IntakeRight,
                    Hardware.FlyWheel,
                    Hardware.Hood,
                    Hardware.Gate
            );

    public static Command Intake = Command.build()
            .setStart(() -> {
                org.firstinspires.ftc.teamcode.SubAssemblies.Intake.reset(); // RESET LATCH
                intakeTimer.reset();
            })
            .setExecute(() -> {
                Hardware.IntakeLeft.setVelocity(IntakeConstants.INTAKE_VELOCITY);
                Hardware.IntakeRight.setVelocity(IntakeConstants.INTAKE_VELOCITY);
                Hardware.IntakeBarLeft.setPosition(IntakeConstants.LEFT_INTAKE_SERVO_DOWN_POS);
                Hardware.IntakeBarRight.setPosition(IntakeConstants.RIGHT_INTAKE_SERVO_DOWN_POS);
            })
            // Require at least 0.2 seconds before checking sensor so it doesn't instantly finish on frame 0
            .setDone(() -> intakeTimer.seconds() >= IntakeConstants.AUTO_INTAKE_TIME ||
                    (intakeTimer.seconds() >= 0.2 && org.firstinspires.ftc.teamcode.SubAssemblies.Intake.ishasFour()))
            .requiring(
                    Hardware.IntakeLeft,
                    Hardware.IntakeRight,
                    Hardware.IntakeBarLeft,
                    Hardware.IntakeBarRight);

    public static Command FlowerIntake = Command.build()
            .setStart(() -> {
                org.firstinspires.ftc.teamcode.SubAssemblies.Intake.reset(); // RESET LATCH
                flowerTimer.reset();
            })
            .setExecute(() -> {
                Hardware.FlowerRampLeft.setPosition(IntakeConstants.LEFT_FLOWER_RAMP_SERVO_DOWN_POS);
                Hardware.FlowerRampRight.setPosition(IntakeConstants.RIGHT_FLOWER_RAMP_SERVO_DOWN_POS);
                Hardware.IntakeBarLeft.setPosition(IntakeConstants.LEFT_INTAKE_SERVO_DOWN_POS);
                Hardware.IntakeBarRight.setPosition(IntakeConstants.RIGHT_INTAKE_SERVO_DOWN_POS);
                Hardware.IntakeLeft.setVelocity(IntakeConstants.INTAKE_VELOCITY);
                Hardware.IntakeRight.setVelocity(IntakeConstants.INTAKE_VELOCITY);
            })
            .setDone(() -> flowerTimer.seconds() >= IntakeConstants.AUTO_FLOWER_INTAKE_TIME ||
                    (flowerTimer.seconds() >= 0.2 && org.firstinspires.ftc.teamcode.SubAssemblies.Intake.ishasFour()))
            .requiring(
                    Hardware.FlowerRampLeft,
                    Hardware.FlowerRampRight,
                    Hardware.IntakeBarLeft,
                    Hardware.IntakeBarRight,
                    Hardware.IntakeLeft,
                    Hardware.IntakeRight);

    public static Command Shoot = Command.build()
            .setStart(() -> {
                shootTimer.reset();
                shooterAtSpeed = false;
            })
            .setExecute(() -> {
                if (org.firstinspires.ftc.teamcode.SubAssemblies.Shooter.CanSee) {
                    safeDistance = org.firstinspires.ftc.teamcode.SubAssemblies.Shooter.distanceFromLimelightToGoalInches;
                } else {
                    safeDistance = 35.0;
                }

                TargetHoodAngle = 0.012 * safeDistance - 0.3;
                TargetVelocity = 8 * safeDistance + 1160;

                Hardware.FlyWheel.setVelocity(TargetVelocity);
                Hardware.Hood.setPosition(TargetHoodAngle);
                Hardware.IntakeRight.setVelocity(IntakeConstants.INTAKE_VELOCITY);
                Hardware.IntakeLeft.setVelocity(IntakeConstants.INTAKE_VELOCITY);

                double currentVel = Hardware.FlyWheel.getVelocity();


                double highThreshold = TargetVelocity * 0.95;
                double lowThreshold = TargetVelocity * 0.85;

                if (!shooterAtSpeed && currentVel >= highThreshold) {
                    shooterAtSpeed = true;
                    shootTimer.reset();
                }

                if (shooterAtSpeed) {
                    if (currentVel >= lowThreshold) {
                        Hardware.Gate.setPosition(ShooterConstants.GATE_SERVO_OPEN);
                    } else {
                        Hardware.Gate.setPosition(ShooterConstants.GATE_SERVO_CLOSED);
                    }
                } else {
                    Hardware.Gate.setPosition(ShooterConstants.GATE_SERVO_CLOSED);
                }
            })
            .setDone(() -> shooterAtSpeed && shootTimer.seconds() >= ShooterConstants.AUTO_SHOOTER_TIME)
            .setEnd(endCondition -> {
                currentPresetIndex += 1;
                Hardware.Gate.setPosition(ShooterConstants.GATE_SERVO_CLOSED);
            })
            .requiring(
                    Hardware.IntakeRight,
                    Hardware.IntakeLeft,
                    Hardware.Gate,
                    Hardware.FlyWheel,
                    Hardware.Hood);

    public static Command SpinFlywheel = Command.build()
            .setExecute(() -> {
                double safeDistance = org.firstinspires.ftc.teamcode.SubAssemblies.Shooter.CanSee ?
                        org.firstinspires.ftc.teamcode.SubAssemblies.Shooter.distanceFromLimelightToGoalInches : 35.0;

                TargetHoodAngle = 0.012 * safeDistance - 0.3;
                TargetVelocity = 8 * safeDistance + 1160;

                Hardware.FlyWheel.setVelocity(TargetVelocity);
                Hardware.Hood.setPosition(TargetHoodAngle);
            })
            .setDone(() -> false)
            .setPriority(-1)
            .setInterruptedBehavior(InterruptedBehavior.SUSPEND)
            .requiring(
                    Hardware.FlyWheel,
                    Hardware.Hood
            );
    public static Command Off = Command.build()
            .setExecute(() -> {
                Hardware.FlowerRampLeft.setPosition(IntakeConstants.LEFT_FLOWER_RAMP_SERVO_UP_POS);
                Hardware.FlowerRampRight.setPosition(IntakeConstants.RIGHT_FLOWER_RAMP_SERVO_UP_POS);
                Hardware.IntakeBarLeft.setPosition(IntakeConstants.LEFT_INTAKE_SERVO_UP_POS);
                Hardware.IntakeBarRight.setPosition(IntakeConstants.RIGHT_INTAKE_SERVO_UP_POS);
                Hardware.Hood.setPosition(ShooterConstants.HOOD_SERVO_MIN_POS);
                Hardware.Gate.setPosition(ShooterConstants.GATE_SERVO_CLOSED);
                Hardware.FlyWheel.setVelocity(0);
                Hardware.IntakeLeft.setVelocity(0);
                Hardware.IntakeRight.setVelocity(0);
            })
            .requiring(
                    Hardware.FlyWheel,
                    Hardware.FlowerRampLeft,
                    Hardware.FlowerRampRight,
                    Hardware.IntakeBarLeft,
                    Hardware.IntakeBarRight,
                    Hardware.IntakeLeft,
                    Hardware.IntakeRight,
                    Hardware.Gate,
                    Hardware.Hood);
}