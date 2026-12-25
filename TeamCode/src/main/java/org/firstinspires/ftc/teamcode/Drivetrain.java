package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;


public class Drivetrain {
    private DcMotor FLMotor;
    private DcMotor FRMotor;
    private DcMotor BLMotor;
    private DcMotor BRMotor;
    
    public Drivetrain(DcMotor FLMotor, DcMotor FRMotor, DcMotor BLMotor, DcMotor BRMotor) {
        this.FLMotor  = FLMotor;
        this.FRMotor = FRMotor;
        this.BLMotor   = BLMotor;
        this.BRMotor  = BRMotor;
    }
    public void drive(double drive, double turn, double strafe) {
        strafe  = strafe*0.8;
        turn    = turn*0.8;
        drive   = drive*0.8;
        
        double FLPower = drive - turn - strafe;
        double FRPower = drive + turn + strafe;
        double BLPower = drive - turn + strafe;
        double BRPower = drive + turn - strafe;
        
        double max = Math.max(Math.max(Math.abs(FLPower), Math.abs(FRPower)), Math.max(Math.abs(BLPower), Math.abs(BRPower)));
        
        if (max > 1.0) {
            FLPower = FLPower / max;
            FRPower = FRPower / max;
            BLPower = BLPower / max;
            BRPower = BRPower / max;
        }
        FLMotor.setPower(FLPower);
        FRMotor.setPower(FRPower);
        BLMotor.setPower(BLPower);
        BRMotor.setPower(BRPower);
        
    }
}
