package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

@Autonomous(name="Auto_2026_2027", group="Robot")
public class Auto_shoot extends OpMode {

    //---Declare OpMode members.---//
    private DcMotor motorFR = null;
    private DcMotor motorFL = null;
    private DcMotor motorBR = null;
    private DcMotor motorBL = null;

    //private DcMotor intakeMotor;
    //private DcMotor launcherMotor;

    IMU imu;
    private double yaw;
    private ElapsedTime runtime;

    double robotPinpointXError_prev;
    double robotPinpointYError_prev;
    double robotYawError_prev ;

    double robotXDestination;
    double robotYDestination;
    double robotYawDesired;
    long endTime;

    double robotXPosition;
    double robotYPosition;

    double robotPinpointXError_current;
    double robotPinpointYError_current;
    double robotYawError_current;

    double robotTotalError;

    double robotTotalInput;

    double drive_Input;
    double strafe_Input;
    double turn_Input;

    double k_p = 0.05;

    double k_i = 0;

    double k_d = 0;

    boolean robotAtDestination = false;

    GoBildaPinpointDriver pinpoint;

    @Override
    public void init()
    {
        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");

        motorFR = hardwareMap.get(DcMotor.class, "motorFR");
        motorFL = hardwareMap.get(DcMotor.class, "motorFL");
        motorBR = hardwareMap.get(DcMotor.class, "motorBR");
        motorBL = hardwareMap.get(DcMotor.class, "motorBL");
        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
        //intakeMotor = hardwareMap.get(DcMotor.class, "intakeMotor");
        //launcherMotor = hardwareMap.get(DcMotor.class, "launcherMotor");
        imu = hardwareMap.get(IMU.class, "imu");

        configurePinpoint();


        pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0));

        motorFR.setDirection(DcMotor.Direction.FORWARD);
        motorFL.setDirection(DcMotor.Direction.REVERSE);
        motorBL.setDirection(DcMotor.Direction.REVERSE);
        motorBR.setDirection(DcMotor.Direction.FORWARD);

        telemetry.addLine("Initialization Completed");
    }

    @Override
    public void loop()
    {
        pinpoint.update();
        Pose2D currentPose = pinpoint.getPosition();

        errorCalculator(currentPose);

     //   auto_drivebase(drive_Input, strafe_Input, turn_Input);

        // telemetry
        telemetry.addData("X coordinate (IN)", currentPose.getX(DistanceUnit.INCH));
        telemetry.addData("Y coordinate (IN)", currentPose.getY(DistanceUnit.INCH));
        telemetry.addData("Heading angle (DEGREES)", currentPose.getHeading(AngleUnit.DEGREES));

        // where robot going
        // destination 1
        robotXDestination = 29.09;
        robotYDestination = -66.53;
        robotYawDesired = 0;


        if (robotTotalError > 1)
        {
            telemetry.addLine("Driving");
            auto_drivebase(drive_Input, strafe_Input, turn_Input);
        }
        else
        {
            telemetry.addLine("Stopping all motion");
            stopAllMotion();
        }

        pinpoint.update();

        robotAtDestination = robotTotalError < 1;

        errorCalculator(currentPose);

        stopAllMotion();
//
//        // destination 2
//        robotXDestination = 11.23;
//        robotYDestination = -68.01;
//        robotYawDesired = 0;
//
//        // destination 3
//        robotXDestination = 41.75;
//        robotYDestination = -67.12;
//        robotYawDesired = 0;
//
//        try {
//            Thread.sleep(1000);
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        }

    }

    public double PID_calculator(double currentError, double previousError){
        double integral = 0;
        double derivative = 0;

        return Range.clip(k_p * currentError + k_i * integral + k_d * derivative,-1, 1);
    }

    public void stopAllMotion(){
        motorFR.setPower(0);
        motorFL.setPower(0);
        motorBR.setPower(0);
        motorBL.setPower(0);
        //intakeMotor.setPower(0);
        //launcherMotor.setPower(0);
    }


    public void configurePinpoint(){

        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);

        pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD,
                GoBildaPinpointDriver.EncoderDirection.FORWARD);

        pinpoint.setOffsets( 2.5, 2.5, DistanceUnit.INCH);

        pinpoint.resetPosAndIMU();
    }

    public void auto_drivebase(double drive, double strafe, double Turn){

        double theta = Math.atan2(drive, strafe);
        double r = Math.hypot(strafe, drive);

        theta = AngleUnit.normalizeDegrees(theta - yaw);

        double drive_Mod = r * Math.sin(Math.toRadians(theta));
        double strafe_Mod = r * Math.cos(Math.toRadians(theta));
        motorBL.setPower (drive_Mod + Turn - strafe_Mod);
        motorBR.setPower (drive_Mod - Turn + strafe_Mod);
        motorFL.setPower (drive_Mod + Turn + strafe_Mod);
        motorFR.setPower (drive_Mod - Turn - strafe_Mod);

        // Telemetry
        telemetry.addData("X Error", drive);
        telemetry.addData("Y Error", strafe);

    }
    public void errorCalculator(Pose2D currentPose){

        robotXPosition = -currentPose.getX(DistanceUnit.CM);
        robotYPosition = currentPose.getY(DistanceUnit.CM);
        yaw = - currentPose.getHeading(AngleUnit.DEGREES);

        // Getin da error
        robotPinpointXError_current = robotXDestination - robotXPosition;
        robotPinpointYError_current = robotYDestination - robotYPosition;
        robotYawError_current = AngleUnit.normalizeDegrees(robotYawDesired - currentPose.getHeading(AngleUnit.DEGREES));

        robotTotalError = robotPinpointXError_current + robotPinpointYError_current + robotYawError_current;

        drive_Input = PID_calculator(robotPinpointXError_current, 0);
        strafe_Input = -PID_calculator(robotYPosition, 0);
        turn_Input = -PID_calculator(robotYawDesired, 0);

    }

}



//NRuke