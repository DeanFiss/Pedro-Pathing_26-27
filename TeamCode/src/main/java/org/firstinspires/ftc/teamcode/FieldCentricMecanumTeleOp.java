package org.firstinspires.ftc.teamcode;

import static org.firstinspires.ftc.teamcode.Constants.DriveConstants.MAX_VELOCITY;
import static org.firstinspires.ftc.teamcode.Constants.TurretConstants.TARGET_X;
import static org.firstinspires.ftc.teamcode.Constants.TurretConstants.TARGET_Y;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.SubAssemblies.TurretController;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp
public class FieldCentricMecanumTeleOp extends OpMode {

    private Follower follower;
    private Hardware hardware;
    private TurretController turret;

    private static final double PROJECTILE_SPEED_IN_PER_SEC = 180.0; //hook up to limelight make thrid lookup table for in per sec formula and put here
    private static final double VELOCITY_LEAD_GAIN = 1.0;
    private static final double TURN_FEEDFORWARD_DEG = 8.0;

    private double lastRobotX = 0.0;
    private double lastRobotY = 0.0;
    private double filteredVx = 0.0;
    private double filteredVy = 0.0;
    private final ElapsedTime velocityTimer = new ElapsedTime();

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        hardware = new Hardware(hardwareMap);
        turret = new TurretController();

        Pose startPose = follower.pose();
        lastRobotX = startPose.x();
        lastRobotY = startPose.y();
    }

    @Override
    public void start() {
        turret.resetTimer();
        velocityTimer.reset();
    }

    @Override
    public void loop() {
        double dt = Math.max(velocityTimer.seconds(), 1e-4);
        velocityTimer.reset();

        follower.update();

        if (gamepad1.startWasPressed()) {
            Pose cornerPose = new Pose(7.04234, 6.1811, Math.toRadians(90)); //tune
            //add kill switch that keeps robot at zero if we cant zero the robot
            follower.setPose(cornerPose);
            lastRobotX = cornerPose.x();
            lastRobotY = cornerPose.y();
            filteredVx = 0.0;
            filteredVy = 0.0;
        }

        Pose robotPose = follower.pose();
        double robotX = robotPose.x();
        double robotY = robotPose.y();
        double botHeading = robotPose.heading();

        double rawVx = (robotX - lastRobotX) / dt;
        double rawVy = (robotY - lastRobotY) / dt;
        lastRobotX = robotX;
        lastRobotY = robotY;

        filteredVx = (0.3 * rawVx) + (0.7 * filteredVx);
        filteredVy = (0.3 * rawVy) + (0.7 * filteredVy);

        double y = -gamepad1.left_stick_y;
        double x = gamepad1.left_stick_x;
        double rx = gamepad1.right_stick_x;

        double rotX = x * Math.cos(-botHeading) - y * Math.sin(-botHeading);
        double rotY = x * Math.sin(-botHeading) + y * Math.cos(-botHeading);

        rotX = rotX * 1.1; //strafe compensation
        double denominator = Math.max(Math.abs(rotY) + Math.abs(rotX) + Math.abs(rx), 1);
        double fl = (rotY + rotX + rx) / denominator;
        double bl = (rotY - rotX + rx) / denominator;
        double fr = (rotY - rotX - rx) / denominator;
        double br = (rotY + rotX - rx) / denominator;

        Hardware.FrontLeft.setVelocity(fl * MAX_VELOCITY);
        Hardware.BackLeft.setVelocity(bl * MAX_VELOCITY);
        Hardware.FrontRight.setVelocity(fr * MAX_VELOCITY);
        Hardware.BackRight.setVelocity(br * MAX_VELOCITY);

        double compensatedTargetX = TARGET_X;
        double compensatedTargetY = TARGET_Y;

        if (gamepad2.dpad_left) {
            turret.startZeroing(-1);
        } else if (gamepad2.dpad_right) {
            turret.startZeroing(1);
        } else if (!turret.isZeroing()) {
            double distance = Math.hypot(TARGET_X - robotX, TARGET_Y - robotY);
            double timeOfFlight = distance / PROJECTILE_SPEED_IN_PER_SEC;

            compensatedTargetX = TARGET_X - (filteredVx * timeOfFlight * VELOCITY_LEAD_GAIN);
            compensatedTargetY = TARGET_Y - (filteredVy * timeOfFlight * VELOCITY_LEAD_GAIN);

            double dx = compensatedTargetX - robotX;
            double dy = compensatedTargetY - robotY;
            double fieldAngleToTarget = Math.atan2(dy, dx);

            double relativeAngleDeg = Math.toDegrees(fieldAngleToTarget - botHeading) + (rx * TURN_FEEDFORWARD_DEG);

            turret.setTargetAngle(wrap180(relativeAngleDeg));
        }

        turret.update();

        telemetry.addData("Mode", turret.isZeroing() ? "ZEROING (" + (turret.getZeroingDirection() < 0 ? "LEFT" : "RIGHT") + ")" : "AUTO AIM");
        telemetry.addData("Limit Switch", turret.isLimitSwitchTriggered() ? "TRIGGERED" : "OPEN");
        telemetry.addData("Robot Pose", "(%.1f, %.1f) @ %.1f°", robotX, robotY, Math.toDegrees(botHeading));
        telemetry.addData("Robot Vel", "(%.1f, %.1f) in/s", filteredVx, filteredVy);
        telemetry.addData("Virtual Target", "(%.1f, %.1f)", compensatedTargetX, compensatedTargetY);
        telemetry.addData("Turret Target", "%.1f°", turret.getTargetAngle());
        telemetry.addData("Turret Current", "%.1f°", turret.getCurrentAngle());
        telemetry.addData("Error", "%.1f°", turret.getError());
    }

    @Override
    public void stop() {
        if (turret != null) {
            turret.stop();
        }
    }

    private double wrap180(double angle) {
        angle = (angle + 180.0) % 360.0;
        if (angle < 0) angle += 360.0;
        return angle - 180.0;
    }
}