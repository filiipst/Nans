package bilijar;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class App extends Application {

    private World world;
    private Renderer renderer = new Renderer();
    private boolean paused = false;

    private boolean aiming = false;
    private double aimPower = 0.0; // 0..1000
    private Vec2 aimDir = new Vec2(1,0);
    private Vec2 mouse = new Vec2(0,0);

    @Override public void start(Stage stage){
        world = new World(900, 520);
        Canvas canvas = new Canvas(world.table.W, world.table.H);
        GraphicsContext g = canvas.getGraphicsContext2D();

        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root);
        stage.setTitle("2D simulacija bilijara – JavaFX");
        stage.setScene(scene);
        stage.show();

        scene.setOnKeyPressed(e->{
            if(e.getCode()== KeyCode.ESCAPE) paused = !paused;
            if(e.getCode()== KeyCode.R) world.reset();
            if(e.getCode()== KeyCode.OPEN_BRACKET){ world.physics.friction = Math.max(0, world.physics.friction - 0.02); }
            if(e.getCode()== KeyCode.CLOSE_BRACKET){ world.physics.friction = Math.min(0.6, world.physics.friction + 0.02); }
        });

        canvas.setOnMouseMoved(e->{
            mouse = new Vec2(e.getX(), e.getY());
            Vec2 toMouse = new Vec2(world.cueBall().p.x - mouse.x, world.cueBall().p.y - mouse.y);
            aimDir = toMouse.norm();
        });

        canvas.setOnMousePressed(e->{
            if(e.getButton()== MouseButton.PRIMARY){
                aiming = true;
                aimPower = 0;
            }
        });

        canvas.setOnMouseReleased(e -> {
            if(e.getButton()== MouseButton.PRIMARY && aiming){
                // udarac
                Ball cue = world.cueBall();
        
                double powerScale = 500.0;          
                double p = Math.min(aimPower, 1000);
                Vec2 dv = aimDir.mul(p * powerScale / cue.m);
        
                cue.v = cue.v.add(dv);            // <-- obavezno 'cue', ne 'ue'
                aiming = false;
                aimPower = 0;
            }
        });
        

        new AnimationTimer(){
            long last = 0;
            @Override public void handle(long now){
                if(last==0){ last=now; return; }
                double elapsed = (now-last)/1e9;
                last = now;

                if(aiming){
                    // linearno punjenje snage
                    aimPower = Math.min(1000, aimPower + 600*elapsed);
                }

                if(!paused){
                    double dt = 1.0/240.0;
                    while(elapsed > dt){
                        world.step(dt);
                        elapsed -= dt;
                    }
                }
                renderer.draw(g, world, paused, aimPower, aimDir, aiming);
            }
        }.start();
    }

    public static void main(String[] args){
        launch(args);
    }
}