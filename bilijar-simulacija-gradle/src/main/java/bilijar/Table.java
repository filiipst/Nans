package bilijar;

import javafx.scene.paint.Color;

public class Table {
    public double W, H;
    public double margin;
    public Color felt = Color.DARKSEAGREEN.darker();
    public Color rail = Color.DARKGREEN;

    public Pocket[] pockets;

    public Table(double W, double H, double margin){
        this.W=W; this.H=H; this.margin=margin;
        double m = margin;
        double pr = 18; // poluprečnik rupe
        // 6 džepova: 4 ugla + 2 na sredini
        pockets = new Pocket[]{
            new Pocket(m, m, pr),
            new Pocket(W-m, m, pr),
            new Pocket(m, H-m, pr),
            new Pocket(W-m, H-m, pr),
            new Pocket(W/2, m, pr*0.9),
            new Pocket(W/2, H-m, pr*0.9)
        };
    }
}