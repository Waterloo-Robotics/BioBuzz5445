package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcontroller.external.samples.SensorGoBildaPinpoint;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

@Autonomous(name = "Auto_2026_2027", group = "Robot")

public class Auto_2026_2027 extends OpMode {

    //---Declare OpMode members.---//
    private DcMotor leftDrive;
    private DcMotor rightDrive;
    private DcMotor motorFR = null;
    private DcMotor motorFL = null;
    private DcMotor motorBR = null;
    private DcMotor motorBL = null;
    private DcMotor intakeMotor;
    private DcMotor lancherMotor;
    GoBildaPinpointDriver pinpoint;



    public void init() {
        motorFR = hardwareMap.get(DcMotor.class, "motorFR");
        motorFL = hardwareMap.get(DcMotor.class, "motorFL");
        motorBR = hardwareMap.get(DcMotor.class, "motorBR");
        motorBL = hardwareMap.get(DcMotor.class, "motorBL");
        //intakeMotor = hardwareMap.get(DcMotor.class, "intakeMotor");
        //intakeMotor = hardwareMap.get(DcMotor.class, "intakeMotor");
        //lancherMotor = hardwareMap.get(DcMotor.class, "lancherMotor");
        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");

        motorFR.setDirection(DcMotor.Direction.FORWARD);
        motorFL.setDirection(DcMotor.Direction.REVERSE);
        motorBR.setDirection(DcMotor.Direction.FORWARD);
        motorBL.setDirection(DcMotor.Direction.REVERSE);

        telemetry.addData("Status", "Initialized");
        telemetry.addLine("set coordinates to (0,0)");

        pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0));


    }

    public void loop() {
        try {
            driveBase();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        telemetry.addLine("");

        pinpoint.update();
        Pose2D pose2D = pinpoint.getPosition();

        telemetry.addData("X coordinate (IN)", pose2D.getX(DistanceUnit.INCH));
        telemetry.addData("Y coordinate (IN)", pose2D.getY(DistanceUnit.INCH));
        telemetry.addData(("Heading angle (DEGREES)"), pose2D.getHeading(AngleUnit.DEGREES));


    }

    private void driveBase() throws InterruptedException {

        double driveForward = 1;
        double driveSide = 0;
        double driveTurn = 0;

        if (driveForward < )

        motorBL.setPower((driveForward + driveTurn) - driveSide);
        motorBR.setPower((driveForward - driveTurn) + driveSide);
        motorFL.setPower((driveForward + driveTurn) + driveSide);
        motorFR.setPower((driveForward - driveTurn) - driveSide);

        Thread.sleep(1000);

        driveForward = 0;

        motorBL.setPower((driveForward + driveTurn) - driveSide);
        motorBR.setPower((driveForward - driveTurn) + driveSide);
        motorFL.setPower((driveForward + driveTurn) + driveSide);
        motorFR.setPower((driveForward - driveTurn) - driveSide);

        Thread.sleep(10000);

    }


    public void configurePinpoint(){

     pinpoint.setOffsets(-27.7, 37.2, DistanceUnit.MM);


    }
}