package hr.fer.ooup;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Arrays;

public class G2DRendererImpl implements Renderer{
	 private Graphics2D g2d;

    public G2DRendererImpl(Graphics2D g2d) {
        this.g2d = g2d;
    }

    @Override
    public void drawLine(Point s, Point e) {
        g2d.setColor(Color.BLUE);
        g2d.drawLine((int) s.getX(), (int) s.getY(), (int) e.getX(), (int) e.getY());
    }
    @Override
    public void drawRectangle(int x, int y, int width, int height) {
        g2d.drawRect(x, y, width, height);
    }

    @Override
    public void fillPolygon(Point[] points) {
        int[] xPoints = Arrays.stream(points).mapToInt(p -> (int) p.getX()).toArray();
        int[] yPoints = Arrays.stream(points).mapToInt(p -> (int) p.getY()).toArray();
        g2d.setColor(Color.BLUE);
        g2d.fillPolygon(xPoints, yPoints, points.length);
        g2d.setColor(Color.RED);
        g2d.drawPolygon(xPoints, yPoints, points.length);
        g2d.setColor(Color.BLUE);
    }
}
