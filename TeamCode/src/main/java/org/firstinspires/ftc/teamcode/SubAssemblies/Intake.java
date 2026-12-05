package org.firstinspires.ftc.teamcode.SubAssemblies;

import static org.firstinspires.ftc.teamcode.Hardware.coloursensor;

import com.qualcomm.robotcore.hardware.DistanceSensor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.Hardware;
import com.qualcomm.robotcore.util.ElapsedTime;

public class Intake {
    private static Hardware hardware;
    private static final double DETECTION_THRESHOLD_CM = 3.0;
    private static final ElapsedTime detectionTimer = new ElapsedTime();

    private static boolean isTiming = false;
    public static boolean hasfour = false;

    public static void Init(HardwareMap ahwMap) {
        hardware = new Hardware(ahwMap);
    }

    public double getDistanceCm(Telemetry telemetry) {
        if (hardware == null || coloursensor == null) {
            telemetry.addData("Intake Sensor", "Not Initialized");
            return Double.NaN;
        }

        double distanceCm = ((DistanceSensor) coloursensor).getDistance(DistanceUnit.CM);

        telemetry.addData("Distance (cm)", "%.2f", distanceCm);
        telemetry.addData("Piece Detected", isGamePieceDetected());

        return distanceCm;
    }

    public static boolean isGamePieceDetected() {
        if (hardware == null || coloursensor == null) {
            return false;
        }
        double distanceCm = ((DistanceSensor) coloursensor).getDistance(DistanceUnit.CM);
        return !Double.isNaN(distanceCm) && distanceCm < DETECTION_THRESHOLD_CM;
    }

    public static boolean ishasFour() {
        // Once latched true, keep it true for the rest of the cycle
        if (hasfour) {
            return true;
        }

        if (isGamePieceDetected()) {
            if (!isTiming) {
                detectionTimer.reset(); // Start timer when piece first appears
                isTiming = true;
            } else if (detectionTimer.milliseconds() >= 500) {
                hasfour = true; // Latch true after 500ms of continuous presence
            }
        } else {
            // Piece lost before 500ms, reset timing
            isTiming = false;
            detectionTimer.reset();
        }

        return hasfour;
    }

    // Call this at the start of your autonomous routine or when you want to reset the intake state
    public static void reset() {
        hasfour = false;
        isTiming = false;
        detectionTimer.reset();
    }
}
