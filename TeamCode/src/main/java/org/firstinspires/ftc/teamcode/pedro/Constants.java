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

// STAGE 2 imports (uncomment when you paste in the ForesightConfig):

public class Constants {

    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("motorFL");
        c.frontRightName.set("motorFR");
        c.backLeftName.set("motorBL");
        c.backRightName.set("motorBR");
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
    });

    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(3.2596375378622335);
        c.yPodOffset.set(-7.332688034468296);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });

    // ---- STEP 3: FORESIGHT (path-following gains) ------------------------
    // Leave this out until you have run the Foresight Tuner. Then paste the
    // tuner's "public static ForesightConfig foresightConfig = ..." block here.
    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.307128690986394);
                Controller secondaryTranslationalForward = Controller.proportional(0.11347584468970577);
                Controller primaryTranslationalLateral = Controller.proportional(0.38499409188658557);
                Controller secondaryTranslationalLateral = Controller.proportional(0.14224502972049552);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.015403954246988975));
                c.brake.set(Controller.proportionalFeedforward(0.013093361109940629));

                c.headingFeedback.set(Controller.proportional(1.4260298060970489));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.06828531346588596, 0.0071248378631012495));

                c.linearBrakeCoefficients.set(Matrix.diag(0.0770662875832636, 0.029809653297676063));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.003139684088873299, 0.004190780690481377));

                c.maxAchievableForwardVelocity.set(65.71545563015762);
                c.maxAchievableStrafeVelocity.set(57.46494521270505);
                c.naturalForwardDeceleration.set(21.33223317193497);
                c.naturalStrafeDeceleration.set(33.965264075104116);
            }
    );
    // ---- Follower factory used by your autos -----------------------------
    // STAGE 1: returns null, so don't run an auto yet.
    // STAGE 2: delete "return null;" and uncomment the line below it.
    public static Follower create(HardwareMap h) {
//        return null;
         return new Follower(new PinpointLocalizer(h, localizerConfig),
                 new Mecanum(h, drivetrainConfig), new Foresight(foresightConfig));
    }
}
