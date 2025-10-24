package bilijar;

import java.util.List;

public class Physics {
    public double restitution = 0.95; // skoro elastičan sudar
    public double friction = 0.15;    // linearni damping

    public void integrate(List<Ball> balls, double dt){
        for(Ball b: balls){
            if(b.sunk) continue;
            b.p = b.p.add(b.v.mul(dt));
            b.v = b.v.mul(1.0 - friction*dt);
            if(b.v.len() < 0.01) b.v = new Vec2(0,0);
        }
    }

    public void collideWithRails(List<Ball> balls, Table t){
        double m = t.margin;
        for(Ball b: balls){
            if(b.sunk) continue;
            if(b.p.x - b.r < m){ b.p.x = m + b.r; b.v = new Vec2(-b.v.x, b.v.y); }
            if(b.p.x + b.r > t.W - m){ b.p.x = t.W - m - b.r; b.v = new Vec2(-b.v.x, b.v.y); }
            if(b.p.y - b.r < m){ b.p.y = m + b.r; b.v = new Vec2(b.v.x, -b.v.y); }
            if(b.p.y + b.r > t.H - m){ b.p.y = t.H - m - b.r; b.v = new Vec2(b.v.x, -b.v.y); }
        }
    }

    public void sinkIntoPockets(List<Ball> balls, Table t){
        for(Ball b: balls){
            if(b.sunk) continue;
            for(Pocket p: t.pockets){
                double d2 = b.p.sub(p.c).len2();
                double rr = (b.r*0.8 + p.r)*(b.r*0.8 + p.r);
                if(d2 < rr){
                    b.sunk = true;
                    b.v = new Vec2(0,0);
                    break;
                }
            }
        }
    }

    public void collidePairs(List<Ball> balls){
        final double slop = 0.01;
        for(int i=0;i<balls.size();i++){
            Ball a = balls.get(i);
            if(a.sunk) continue;
            for(int j=i+1;j<balls.size();j++){
                Ball b = balls.get(j);
                if(b.sunk) continue;

                Vec2 dp = b.p.sub(a.p);
                double dist = dp.len();
                double pen = a.r + b.r - dist;
                if(pen > 0){
                    Vec2 n = (dist>1e-9? dp.mul(1.0/dist) : new Vec2(1,0));
                    // poziciona korekcija pola-pola
                    double k = 0.5*(pen + slop);
                    a.p = a.p.add(n.mul(-k));
                    b.p = b.p.add(n.mul(k));

                    // relativna brzina po normali
                    Vec2 rv = b.v.sub(a.v);
                    double rel = rv.dot(n);
                    if(rel < 0){
                        double impulse = -(1.0 + restitution) * rel / (1.0/a.m + 1.0/b.m);
                        a.v = a.v.sub(n.mul(impulse / a.m));
                        b.v = b.v.add(n.mul(impulse / b.m));


                    }
                }
            }
        }
    }
}