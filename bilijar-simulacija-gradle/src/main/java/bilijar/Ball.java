package bilijar;

import javafx.scene.paint.Color;

public class Ball {
    public Vec2 p, v;
    public double r, m;
    public Color color;
    public boolean sunk = false;

    public Ball(double x, double y, double r, Color color){
        this.p=new Vec2(x,y);
        this.v=new Vec2(0,0);
        this.r=r;
        this.m=r*r; // masa proporcionalna površini (dovoljno za 2D demo)
        this.color = color;
    }
}