package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;

@TeleOp(name="Drive", group="Competition")

public class BasicDrive extends LinearOpMode {
    private DcMotor FLMotor = null;
    private DcMotor FRMotor = null;
    private DcMotor BLMotor = null;
    private DcMotor BRMotor = null;
    private DcMotor Intake  = null;
    private DcMotor Feeder  = null;
    private DcMotor LShooter= null;
    private DcMotor RShooter= null;
    
    private Servo   Safety  = null;
    private Servo   Actuator= null;
    private Servo   Arm     = null;
    
    private NormalizedColorSensor Color = null;
    
    private Drivetrain drivetrain;
    
    private boolean Wide = true;
    
    @Override
    public void runOpMode() {
        FLMotor = hardwareMap.get(DcMotor.class, "frontLeft");
        FRMotor = hardwareMap.get(DcMotor.class, "frontRight");
        BLMotor = hardwareMap.get(DcMotor.class, "backLeft");
        BRMotor = hardwareMap.get(DcMotor.class, "backRight");
        Intake  = hardwareMap.get(DcMotor.class, "intake");
        Feeder  = hardwareMap.get(DcMotor.class, "feeder");
        LShooter= hardwareMap.get(DcMotor.class, "leftShooter");
        RShooter= hardwareMap.get(DcMotor.class, "rightShooter");
        Actuator= hardwareMap.get(Servo.class, "actuator");
        Safety  = hardwareMap.get(Servo.class, "safety");
        Arm     = hardwareMap.get(Servo.class, "arm");
        
        FLMotor.setDirection(DcMotor.Direction.FORWARD);
        FRMotor.setDirection(DcMotor.Direction.REVERSE);
        BLMotor.setDirection(DcMotor.Direction.FORWARD);
        BRMotor.setDirection(DcMotor.Direction.REVERSE);
        Intake.setDirection(DcMotor.Direction.REVERSE);
        Feeder.setDirection(DcMotor.Direction.REVERSE);
        LShooter.setDirection(DcMotor.Direction.FORWARD);
        RShooter.setDirection(DcMotor.Direction.REVERSE);
        
        FLMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        FRMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        BLMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        BRMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        Intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        Feeder.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        
        drivetrain = new Drivetrain(FLMotor, FRMotor, BLMotor, BRMotor);
        telemetry.addData("Status", "Initialized");
        telemetry.update();
        
        waitForStart();
        
        while (opModeIsActive()) {
        drivetrain.drive(-gamepad1.left_stick_y, gamepad1.right_stick_x, -gamepad1.left_stick_x);
        /*NormalizedRGBA colors = Color.getNormalizedColors();
        int colorInt = colors.toColor();
        float hue = JavaUtil.colorToSaturation(colorInt);
        float value = JavaUtil.colorToValue(colorInt); */
        //next block unfinished logic
            /*if (gamepad1.left_stick_x < 0 && gamepad1.right_trigger == 0 && gamepad1.left_trigger == 0) {
                Intake.setPower(-0.2);
            } */
            if (gamepad1.right_trigger >= 0.1) {
                Intake.setPower(gamepad1.right_trigger/0.8);
            } else if (gamepad1.left_trigger >= 0.1) {
                Intake.setPower(-gamepad1.left_trigger/0.8);
            } else {
                Intake.setPower(0.0);
            }
            /*
            if (Wide) {
                if (Color == YELLOW) {
                    Pollen();
                }
            } else if (!Wide) {
                if (Color == RED || Color == BLUE) {
                    Nectar();
                }
            } */
            if (gamepad2.y && Wide) {
                Pollen();
            }
            if (gamepad2.b && !Wide) {
                Nectar();
            }
            if (gamepad2.a && Wide) {
                Shooters(1);
            } else if (gamepad2.a && !Wide) {
                Shooters(2);
            }
            if (gamepad2.x) {
                Shooters(0);
            }
            if (gamepad2.right_trigger > 0.0) {
                Feeder.setPower(gamepad2.right_trigger/1.0);
            } else if (gamepad2.left_trigger > 0.0) {
                Feeder.setPower(-gamepad2.left_trigger/1.0);
            } else {
                Feeder.setPower(0.0);
            }
            if (gamepad1.right_bumper && Arm.getPosition()==(0.59)) {
                Arm.setPosition(0.13);
            } else if (gamepad1.right_bumper && Arm.getPosition()==(0.13)) {
                Arm.setPosition(0.59);
            }
              
            if (gamepad2.right_bumper) {
                Safety.setPosition(0.0);
            } else if (gamepad2.left_bumper) {
                Safety.setPosition(0.35);
            }
            if (gamepad2.left_stick_button) {
                Shooters(3);
            }
            telemetry.addData("Actuator Servo position", Actuator.getPosition());
            telemetry.update();
        }
        
    }
    public void ActuatorPos() {
        Actuator.setPosition(Actuator.getPosition()+0.1);
    }
    public void Nectar() {
        Actuator.setPosition(0.16);
        Wide = true;
    }
    public void Pollen() {
        Actuator.setPosition(0.45);
        Wide = false;
    }
    public void Shooters(int mode) {
        if (mode == 1) {
            LShooter.setPower(0.3);
            RShooter.setPower(0.3);
        } else if (mode == 0) {
            LShooter.setPower(0.0);
            RShooter.setPower(0.0);
        } else if (mode == 2) {
            LShooter.setPower(0.29);
            RShooter.setPower(0.29);
        } else if (mode == 3) {
            LShooter.setPower(-0.25);
            RShooter.setPower(-0.25);
        }
    }
}