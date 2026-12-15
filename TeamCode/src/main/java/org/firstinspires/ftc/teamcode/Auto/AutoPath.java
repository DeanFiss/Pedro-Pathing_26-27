package org.firstinspires.ftc.teamcode.Auto;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.api.Paths;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Hardware;
import org.firstinspires.ftc.teamcode.SubAssemblies.Intake;
import org.firstinspires.ftc.teamcode.SubAssemblies.Shooter;
import org.firstinspires.ftc.teamcode.SubAssemblies.Turret;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "AutoPath", group = "Autonomous")
public class AutoPath extends LinearOpMode {

    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(0, 0, 0);
    private final Pose path1 = poseFactory.of(20, 0, 0);
    private final Pose point2 = poseFactory.of(20, 20, 0);
    private final Pose point3 = poseFactory.of(0, 20, 0);

    public Command autoRoutine() {
        return sequential(
                follow(follower, path1Path()),
                AutoCommands.Intake,
                follow(follower, path2Path()),
                AutoCommands.Shoot,
                follow(follower, path3Path()),
                AutoCommands.Off
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        new Hardware(hardwareMap); //turns on hardware
        Intake.Init(hardwareMap);
        Intake.reset();
        //Turret.Init();
        AutoCommands.reset(); //
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            Shooter.GetDistance();
            Shooter.DoneShooting();
            Intake.ishasFour();
            Intake.isGamePieceDetected();
            //Turret.GetTurretAngle();



            follower.update();
            Scheduler.execute();
            AutoCommands.updateSubsystems();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());
            telemetry.addData("Has Four?", Intake.hasfour);
            telemetry.addData("Limelight CanSee?", Shooter.CanSee);
            telemetry.addData("Done Shooting?", Shooter.DoneShooting());
            telemetry.addData("Calculated Distance", "%.2f", Shooter.distanceFromLimelightToGoalInches);
            telemetry.addData("FlyWheel Target", "%.4f", AutoCommands.TargetVelocity);
            telemetry.addData("Flywheel's current Velocity", "%.4f", org.firstinspires.ftc.teamcode.Hardware.FlyWheel.getVelocity());


            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
                telemetry.addData("Has Four?", Intake.hasfour);
            }

            telemetry.update();
        }
    }

    public Path path1Path() {
        return Paths.line(start, path1).linear(start, path1);
    }

    public Path path2Path() {
        return Paths.line(path1, point2).linear(path1, point2);
    }

    public Path path3Path() {
        return Paths.line(point2, point3).linear(point2, point3);
    }
}