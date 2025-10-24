package bilijar;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class Renderer {

    public void draw(GraphicsContext g, World w, boolean paused, double aimPower, Vec2 aimDir, boolean aiming){
        // sto
        g.setFill(w.table.felt);
        g.fillRect(0,0,w.table.W,w.table.H);
        g.setStroke(w.table.rail);
        g.setLineWidth(24);
        g.strokeRect(12,12,w.table.W-24,w.table.H-24);

        // rupe
        g.setFill(Color.BLACK);
        for(Pocket p: w.table.pockets){
            g.fillOval(p.c.x - p.r, p.c.y - p.r, p.r*2, p.r*2);
        }

        // kugle
        for(Ball b: w.balls){
            if(b.sunk) continue;
            g.setFill(b.color);
            g.fillOval(b.p.x - b.r, b.p.y - b.r, b.r*2, b.r*2);
            g.setStroke(Color.BLACK);
            g.setLineWidth(1);
            g.strokeOval(b.p.x - b.r, b.p.y - b.r, b.r*2, b.r*2);
        }

        // nišan i snaga
        if(aiming){
            Ball cue = w.cueBall();
            Vec2 end = cue.p.add(aimDir.mul(40 + aimPower*0.8));
            g.setStroke(Color.WHITE);
            g.setLineWidth(2);
            g.strokeLine(cue.p.x, cue.p.y, end.x, end.y);
        }

        // HUD
        g.setFill(Color.WHITE);
        g.setFont(Font.font(14));
        g.fillText(String.format("Snaga: %.0f   Trenje: %.2f   Pauza: %s   [R] reset  [ESC] pauza  [ [ / ] ] trenje",
                aimPower, w.physics.friction, paused? "DA":"NE"), 16, w.table.H - 16);
    }
}