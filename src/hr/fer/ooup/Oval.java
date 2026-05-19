package hr.fer.ooup;

import java.awt.Polygon;
import java.util.Arrays;
import java.util.List;
import java.util.Stack;

import hr.fer.ooup.GeometryUtil;

public class Oval extends AbstractGraphicalObject{
	public Oval() {
        super(Arrays.asList(new Point(20, 10), new Point(10, 20))); // desni hot-point, donji hot-point
    }

    public Oval(Point rightHotPoint, Point bottomHotPoint) {
        super(Arrays.asList(rightHotPoint, bottomHotPoint));
    }

    @Override
    public double selectionDistance(Point p) {
        Point center = getHotPoint(0);
        Point edge = getHotPoint(1);

        double rx = Math.abs(edge.getX() - center.getX());
        double ry = Math.abs(edge.getY() - center.getY());

        if (rx == 0 || ry == 0) return Double.MAX_VALUE; //dijeljenja s nulom

        double dx = p.getX() - center.getX();
        double dy = p.getY() - center.getY();

        // jednadžba elipse: (x/rx)^2 + (y/ry)^2 <= 1 ako je unutar elipse
        double norm = (dx*dx) / (rx*rx) + (dy*dy) / (ry*ry);

        if (norm <= 1.0) {
            return 0;  // točka je unutar elipse — selektira se
        } else {
            return Double.MAX_VALUE;  // točka je izvan elipse — ne selektira se
        }
    }

    private Point getCenter() {
        // Centar je presjek okomitog pravca kroz donji hot-point i vodoravnog kroz desni hot-point
    	Point p1 = getHotPoint(0);
        Point p2 = getHotPoint(1);
        int centerX = (p1.getX() + p2.getX()) / 2;
        int centerY = (p1.getY() + p2.getY()) / 2;
        return new Point(centerX, centerY);
    }

    @Override
    public Rectangle getBoundingBox() {
        Point center = getCenter();
        int rx = Math.abs(getHotPoint(0).getX() - center.getX());
        int ry = Math.abs(getHotPoint(1).getY() - center.getY());

        int x = center.getX() - rx;
        int y = center.getY() - ry;
        int width = 2 * rx;
        int height = 2 * ry;

        return new Rectangle(x, y, width, height);
    }

    @Override
    public GraphicalObject duplicate() {
        return new Oval(
            new Point(getHotPoint(0).getX(), getHotPoint(0).getY()),
            new Point(getHotPoint(1).getX(), getHotPoint(1).getY())
        );
    }

    @Override
    public String getShapeName() {
        return "Oval";
        
        
    }
    
    
    private Point[] createEllipsePolygonPoints(int x, int y, int width, int height) {
        int points = 100; // broj točaka za aproksimaciju elipse
        Point[] pts = new Point[points];

        double centerX = x + width / 2.0;
        double centerY = y + height / 2.0;
        double rx = width / 2.0;
        double ry = height / 2.0;

        for (int i = 0; i < points; i++) {
            double angle = 2 * Math.PI * i / points;
            int px = (int) Math.round(centerX + rx * Math.cos(angle));
            int py = (int) Math.round(centerY + ry * Math.sin(angle));
            pts[i] = new Point(px, py);
        }

        return pts;
    }
    
    @Override
    public void render(Renderer r) {
        Point p1 = getHotPoint(0);
        Point p2 = getHotPoint(1);
        int x = (int) Math.min(p1.getX(), p2.getX());
        int y = (int) Math.min(p1.getY(), p2.getY());
        int w = (int) Math.abs(p1.getX() - p2.getX());
        int h = (int) Math.abs(p1.getY() - p2.getY());

        Point[] ellipsePolyPoints = createEllipsePolygonPoints(x, y, w, h);
        r.fillPolygon(ellipsePolyPoints);
    }
    
    @Override
    public boolean intersectsLine(Point p1, Point p2) {
        Point hot1 = getHotPoint(0);
        Point hot2 = getHotPoint(1);
        int x = (int) Math.min(hot1.getX(), hot2.getX());
        int y = (int) Math.min(hot1.getY(), hot2.getY());
        int w = (int) Math.abs(hot1.getX() - hot2.getX());
        int h = (int) Math.abs(hot1.getY() - hot2.getY());

        Point[] outline = createEllipsePolygonPoints(x, y, w, h);

        for (int i = 0; i < outline.length; i++) {
            Point a = outline[i];
            Point b = outline[(i + 1) % outline.length]; // zatvori elipsu
            if (GeometryUtil.linesIntersect(p1, p2, a, b)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String getShapeID() {
        return "@OVAL";
    }

    @Override
    public void save(List<String> rows) {
        Point p1 = getHotPoint(0);
        Point p2 = getHotPoint(1);
        rows.add(String.format("%s %d %d %d %d", getShapeID(), p1.getX(), p1.getY(), p2.getX(), p2.getY()));
    }

    @Override
    public void load(Stack<GraphicalObject> stack, String data) {
        String[] parts = data.trim().split(" ");
        int x1 = Integer.parseInt(parts[0]);
        int y1 = Integer.parseInt(parts[1]);
        int x2 = Integer.parseInt(parts[2]);
        int y2 = Integer.parseInt(parts[3]);

        Oval oval = new Oval(new Point(x1, y1), new Point(x2, y2));
        stack.push(oval);
    }


}
