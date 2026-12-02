package frc.robot;

import static edu.wpi.first.units.Units.MetersPerSecond;
import static edu.wpi.first.units.Units.RadiansPerSecond;
import static edu.wpi.first.units.Units.RotationsPerSecond;

import java.util.function.BooleanSupplier;

import com.ctre.phoenix6.swerve.SwerveRequest;
import com.pathplanner.lib.auto.AutoBuilder;
import com.pathplanner.lib.auto.NamedCommands;
import com.pathplanner.lib.commands.PathPlannerAuto;
import com.playingwithfusion.TimeOfFlight;

import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.util.MsvcRuntimeException;
import edu.wpi.first.wpilibj.GenericHID;
import edu.wpi.first.wpilibj.XboxController;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import edu.wpi.first.wpilibj2.command.button.RobotModeTriggers;
import edu.wpi.first.wpilibj.smartdashboard.SendableChooser;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.Command.InterruptionBehavior;
import frc.robot.commands.*;
import frc.robot.generated.TunerConstants;
import frc.robot.subsystems.*;
import frc.robot.Constants.*;
import static edu.wpi.first.units.Units.*;

import com.ctre.phoenix6.swerve.SwerveModule.DriveRequestType;
import com.ctre.phoenix6.swerve.SwerveRequest;

import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;

import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj.smartdashboard.SendableChooser;

import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.button.RobotModeTriggers;
import edu.wpi.first.wpilibj2.command.sysid.SysIdRoutine.Direction;

import com.pathplanner.lib.auto.AutoBuilder;
//import com.pathplanner.lib.auto.NamedCommands;

import frc.robot.generated.TunerConstants;
import frc.robot.subsystems.CommandSwerveDrivetrain;
/**
 * This class is where the bulk of the robot should be declared. Since
 * Command-based is a
 * "declarative" paradigm, very little robot logic should actually be handled in
 * the {@link Robot}
 * periodic methods (other than the scheduler calls). Instead, the structure of
 * the robot (including
 * subsystems, commands, and button mappings) should be declared here.
 */
public class RobotContainer {
    /* Controllers */
    private final CommandXboxController driverController = new CommandXboxController(0);
    private double MaxSpeed = 1.0 * TunerConstants.kSpeedAt12Volts.in(MetersPerSecond); // kSpeedAt12Volts desired top speed
    private double MaxAngularRate = RotationsPerSecond.of(0.75).in(RadiansPerSecond); // 3/4 of a rotation per second max angular velocity

    /* Subsystems */
    private final CommandSwerveDrivetrain mSwerve = TunerConstants.createDrivetrain();
    private boolean frontSelected = true;

    private final SwerveRequest.FieldCentric driveCenter = new SwerveRequest.FieldCentric()
            .withDeadband(MaxSpeed * 0.1).withRotationalDeadband(MaxAngularRate * 0.1) // Add a 10% deadband
            .withDriveRequestType(DriveRequestType.Velocity);
    private final SwerveRequest.FieldCentric driveFL = new SwerveRequest.FieldCentric().withDeadband(MaxSpeed * 0.1).withRotationalDeadband(MaxAngularRate * 0.1).withDriveRequestType(DriveRequestType.Velocity).withCenterOfRotation(new Translation2d(TunerConstants.FrontLeft.LocationX, TunerConstants.FrontLeft.LocationY));
    private final SwerveRequest.FieldCentric driveFR = new SwerveRequest.FieldCentric().withDeadband(MaxSpeed * 0.1).withRotationalDeadband(MaxAngularRate * 0.1).withDriveRequestType(DriveRequestType.Velocity).withCenterOfRotation(new Translation2d(TunerConstants.FrontRight.LocationX, TunerConstants.FrontRight.LocationY));
    private final SwerveRequest.FieldCentric driveBL = new SwerveRequest.FieldCentric().withDeadband(MaxSpeed * 0.1).withRotationalDeadband(MaxAngularRate * 0.1).withDriveRequestType(DriveRequestType.Velocity).withCenterOfRotation(new Translation2d(TunerConstants.BackLeft.LocationX, TunerConstants.BackLeft.LocationY));
    private final SwerveRequest.FieldCentric driveBR = new SwerveRequest.FieldCentric().withDeadband(MaxSpeed * 0.1).withRotationalDeadband(MaxAngularRate * 0.1).withDriveRequestType(DriveRequestType.Velocity).withCenterOfRotation(new Translation2d(TunerConstants.BackRight.LocationX, TunerConstants.BackRight.LocationY));
    /**
     * The container for the robot. Contains subsystems, OI devices, and commands.
     */
    public RobotContainer() {
        configureButtonBindings();
    }

    /**
     * Use this method to define your button->command mappings. Buttons can be
     * created by
     * instantiating a {@link GenericHID} or one of its subclasses ({@link
     * edu.wpi.first.wpilibj.Joystick} or {@link XboxController}), and then passing
     * it to a {@link
     * edu.wpi.first.wpil
     * ibj2.command.button.JoystickButton}.
     */
    private void configureButtonBindings() {
        configureSwerveBindings();
    } 

    private void configureSwerveBindings(){
        mSwerve.setDefaultCommand(
            mSwerve.applyRequest(() ->
                driveCenter.withVelocityX(-driverController.getLeftY() * MaxSpeed) // Drive forward with negative Y (forward)
                        .withVelocityY(-driverController.getLeftX() * MaxSpeed) // Drive left with negative X (left)
                        .withRotationalRate(-driverController.getRightX() * MaxAngularRate) // Drive counterclockwise with negative X (left)
                )
            );
        
        driverController.leftTrigger(0.5)
            .and(driverController.rightTrigger(0.5).negate())
            .whileTrue(mSwerve.applyRequest(() ->
                (frontSelected ? driveFL : driveBL)
                    .withVelocityX(-driverController.getLeftY() * MaxSpeed)
                    .withVelocityY(-driverController.getLeftX() * MaxSpeed)
                    .withRotationalRate(-driverController.getRightX() * MaxAngularRate)
            ));

        driverController.rightTrigger(0.5)
            .and(driverController.leftTrigger(0.5).negate())
            .whileTrue(mSwerve.applyRequest(() ->
                (frontSelected ? driveFR : driveBR)
                    .withVelocityX(-driverController.getLeftY() * MaxSpeed)
                    .withVelocityY(-driverController.getLeftX() * MaxSpeed)
                    .withRotationalRate(-driverController.getRightX() * MaxAngularRate)
            ));

        driverController.leftBumper().onTrue(
            Commands.runOnce(() -> frontSelected = !frontSelected)
        );
        
        RobotModeTriggers.disabled().whileTrue(mSwerve.applyRequest(() -> new SwerveRequest.Idle()).ignoringDisable(true));
        
        driverController.back().and(driverController.y()).whileTrue(mSwerve.sysIdDynamic(Direction.kForward));
        driverController.back().and(driverController.x()).whileTrue(mSwerve.sysIdDynamic(Direction.kReverse));
        driverController.start().and(driverController.y()).whileTrue(mSwerve.sysIdQuasistatic(Direction.kForward));
        driverController.start().and(driverController.x()).whileTrue(mSwerve.sysIdQuasistatic(Direction.kReverse));

        driverController.rightBumper().onTrue(mSwerve.runOnce(mSwerve::seedFieldCentric));

    }


    public Command getAutonomousCommand() {
        return new Command() {};
        
    }
}
