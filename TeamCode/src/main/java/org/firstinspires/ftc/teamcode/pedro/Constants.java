package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Constants {
    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("Leftfront");
        c.frontRightName.set("Rightfront");
        c.backLeftName.set("Leftrear");
        c.backRightName.set("Rightrear");
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.frontRightDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backLeftDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backRightDirection.set(DcMotorSimple.Direction.REVERSE);
    });
    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(-0.014671470940582396);
        c.yPodOffset.set(-0.0494747227571142);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });
    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.3702908140723908);
                Controller secondaryTranslationalForward = Controller.proportional(0.13681256144696946);
                Controller primaryTranslationalLateral = Controller.proportional(0.6051703658594254);
                Controller secondaryTranslationalLateral = Controller.proportional(0.22359427973506651);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.011521213748115789));
                c.brake.set(Controller.proportionalFeedforward(0.00979303168589842));

                c.headingFeedback.set(Controller.proportional(5.849748186102304));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.04657516440552415, 0.010996756912952307));

                c.linearBrakeCoefficients.set(Matrix.diag(0.0955927014534637, 0.029815441418308164));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.002175327488615928, 0.0029597518043832744));

                c.maxAchievableForwardVelocity.set(81.45022428230112);
                c.maxAchievableStrafeVelocity.set(58.550501753296054);
                c.naturalForwardDeceleration.set(45.24378723142811);
                c.naturalStrafeDeceleration.set(79.21783060072228);
            }
    );
    public static Follower create(HardwareMap h) {
        return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig)
        );
    }
}