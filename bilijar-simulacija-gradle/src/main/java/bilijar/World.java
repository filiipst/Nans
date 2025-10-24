package bilijar;

import javafx.scene.paint.Color;
import java.util.ArrayList;
import java.util.List;

public class World {
    public Table table;
    public List<Ball> balls = new ArrayList<>();
    public Physics physics = new Physics();

    public World(double W, double H){
        table = new Table(W, H, 24);
        reset();
    }

    public void reset(){
        balls.clear();
        // bela
        balls.add(new Ball(170, table.H*0.5, 12, Color.WHITE));
        // piramida crvenih
        double r = 12;
        double sx = 480, sy = table.H*0.5;
        for(int row=0; row<5; row++){
            for(int col=0; col<=row; col++){
                double x = sx + row*(r*2 + 0.5);
                double y = sy + (col - row*0.5)*(r*2 + 0.5);
                balls.add(new Ball(x, y, r, Color.RED));
            }
        }
    }

    public void step(double dt){
        physics.integrate(balls, dt);
        physics.collidePairs(balls);
        physics.collideWithRails(balls, table);
        physics.sinkIntoPockets(balls, table);
    }

    public Ball cueBall(){
        return balls.get(0);
    }
}