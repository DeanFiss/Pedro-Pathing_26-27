package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp
public class AprilTagID extends OpMode {

    private Limelight3A limelight;

    private int myAprilTagIdCode = -1;

    @Override
    public void init() {

        // Initialize Limelight
        limelight = hardwareMap.get(
                Limelight3A.class, "limelight"
        );

        telemetry.addLine("Limelight Initialized");
        telemetry.update();
    }

    @Override
    public void start() {

        // Start Limelight
        limelight.start();
    }

    @Override
    public void loop() {

        // Get latest camera result
        LLResult result = limelight.getLatestResult();

        if (result != null && result.isValid()) {

            // Read detected AprilTags
            for (LLResultTypes.FiducialResult tag :
                    result.getFiducialResults()) {

                myAprilTagIdCode = tag.getFiducialId();

                telemetry.addData(
                        "AprilTag ID",
                        myAprilTagIdCode
                );
            }

        } else {

            myAprilTagIdCode = -1;
            telemetry.addLine("No AprilTag Detected");
        }

        telemetry.update();
    }

    @Override
    public void stop() {
        limelight.stop();
    }
}