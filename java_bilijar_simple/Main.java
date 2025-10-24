import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.animation.AnimationTimer;
import java.util.ArrayList;
import java.util.List;

public class Main extends Application {
    static class Vec2 {
        double x, y;
        Vec2(double x, double y){ this.x=x; this.y=y; }
        Vec2 add(Vec2 o){ return new Vec2(x+o.x, y+o.y); }
        Vec2 sub(Vec2 o){ return new Vec2(x-o.x, y-o.y); }
        Vec2 mul(double k){ return new Vec2(x*k, y*k); }
        double dot(Vec2 o){ return x*o.x + y*o.y; }
        double len(){ return Math.sqrt(x*x + y*y); }
        Vec2 norm(){ double L=len(); return L>1e-9? new Vec2(x/L,y/L): new Vec2(0,0); }
    }

    static class Ball {
        Vec2 p, v;
        double r, m;
        Color color;
        Ball(double x, double y, double r, Color c){
            this.p=new Vec2(x,y); this.v=new Vec2(0,0);
            this.r=r; this.m=r*r; this.color=c; // masa proporcionalna površini
        }
    }

    private final double W=900, H=500;
    private double dt = 1/60.0;
    private double friction = 0.20; // linearno prigušenje
    private List<Ball> balls = new ArrayList<>();
    private Canvas canvas;
    private Slider sFric, sImpulse;

    @Override public void start(Stage st){
        canvas = new Canvas(W, H);
        sFric = new Slider(0.0, 0.6, friction);
        sImpulse = new Slider(100, 800, 350);
        Button bReset = new Button("Reset");
        Label l1 = new Label("Trenje");
        Label l2 = new Label("Snaga udarca");
        HBox controls = new HBox(10, l1, sFric, l2, sImpulse, bReset);
        BorderPane root = new BorderPane(canvas, null, null, controls, null);
        st.setScene(new Scene(root));
        st.setTitle("2D simulacija bilijara – demo");
        st.show();

        bReset.setOnAction(e->reset());
        canvas.setOnMousePressed(e-> {
            if(!balls.isEmpty()){
                Ball cue = balls.get(0);
                Vec2 dir = new Vec2(cue.p.x - e.getX(), cue.p.y - e.getY()).norm();
                double J = sImpulse.getValue(); // impuls
                cue.v = cue.v.add(dir.mul(J/cue.m));
            }
        });

        reset();

        GraphicsContext g = canvas.getGraphicsContext2D();
        new AnimationTimer(){
            long last = 0;
            @Override public void handle(long now){
                if(last==0){ last=now; return; }
                double elapsed = (now-last)/1e9;
                while(elapsed>dt){ step(dt); elapsed-=dt; }
                last = now;
                draw(g);
            }
        }.start();
    }

    private void reset(){
        balls.clear();
        friction = sFric.getValue();
        balls.add(new Ball(150, 250, 12, Color.WHITE)); // "kju" kugla
        for(int i=0;i<5;i++){
            balls.add(new Ball(400 + i*24, 180 + i*18, 12, Color.RED));
        }
    }

    private void step(double dt){
        friction = sFric.getValue();
        // Integracija + trenje
        for(Ball b: balls){
            b.p = b.p.add(b.v.mul(dt));
            b.v = b.v.mul(1.0 - friction*dt);
        }
        // Sudar sa ivicama stola (pravougaonik sa marginom)
        double margin = 20;
        for(Ball b: balls){
            if(b.p.x - b.r < margin){ b.p.x = margin + b.r; b.v.x = -b.v.x; }
            if(b.p.x + b.r > W - margin){ b.p.x = W - margin - b.r; b.v.x = -b.v.x; }
            if(b.p.y - b.r < margin){ b.p.y = margin + b.r; b.v.y = -b.v.y; }
            if(b.p.y + b.r > H - margin){ b.p.y = H - margin - b.r; b.v.y = -b.v.y; }
        }
        // Parni sudari kugli (impulsni model sa restitucijom)
        double e = 0.95; // skoro elastičan
        for(int i=0;i<balls.size();i++){
            for(int j=i+1;j<balls.size();j++){
                Ball a=balls.get(i), b=balls.get(j);
                Vec2 dp = b.p.sub(a.p);
                double dist = dp.len();
                double pen = a.r + b.r - dist;
                if(pen > 0){
                    Vec2 n = (dist>1e-9? dp.mul(1.0/dist) : new Vec2(1,0));
                    // Korekcija pozicije (pola-pola)
                    double k = 0.5*pen + 0.01;
                    a.p = a.p.add(n.mul(-k));
                    b.p = b.p.add(n.mul(k));
                    // Relativna brzina po normali
                    double rel = (b.v.sub(a.v)).dot(n);
                    if(rel < 0){
                        double j = -(1+e)*rel / (1/a.m + 1/b.m);
                        a.v = a.v.sub(n.mul(j/a.m));
                        b.v = b.v.add(n.mul(j/b.m));
                    }
                }
            }
        }
    }

    private void draw(GraphicsContext g){
        // Sto
        g.setFill(Color.DARKSEAGREEN.darker());
        g.fillRect(0,0,W,H);
        g.setStroke(Color.DARKGREEN);
        g.setLineWidth(20);
        g.strokeRect(10,10,W-20,H-20);

        // Kugle
        for(Ball b: balls){
            g.setFill(b.color);
            g.fillOval(b.p.x-b.r, b.p.y-b.r, b.r*2, b.r*2);
            g.setStroke(Color.BLACK);
            g.setLineWidth(1);
            g.strokeOval(b.p.x-b.r, b.p.y-b.r, b.r*2, b.r*2);
        }

        // Uputstvo
        g.setFill(Color.WHITE);
        g.fillText("Klikni ispred bele kugle za udarac (jačina: klizač). Trenje: klizač. Reset: dugme.", 20, H-25);
    }

    public static void main(String[] args){ launch(args); }
}