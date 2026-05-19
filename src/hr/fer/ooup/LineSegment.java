package hr.fer.ooup;

import java.util.Arrays;
import java.util.List;
import java.util.Stack;

public class LineSegment extends AbstractGraphicalObject{
	public LineSegment() {
        super(Arrays.asList(new Point(0, 0), new Point(10, 0)));
    }

    public LineSegment(Point start, Point end) {
        super(Arrays.asList(start, end));
    }

    @Override
    public double selectionDistance(Point mousePoint) {
        return GeometryUtil.distanceFromLineSegment(getHotPoint(0), getHotPoint(1), mousePoint);
    }

    @Override
    public Rectangle getBoundingBox() {
        int x1 = getHotPoint(0).getX();
        int y1 = getHotPoint(0).getY();
        int x2 = getHotPoint(1).getX();
        int y2 = getHotPoint(1).getY();

        int x = Math.min(x1, x2);
        int y = Math.min(y1, y2);
        int width = Math.abs(x2 - x1);
        int height = Math.abs(y2 - y1);

        return new Rectangle(x, y, width, height);
    }

    @Override
    public GraphicalObject duplicate() {
        // Napravi kopiju bez kopiranja promatrača
        return new LineSegment(new Point(getHotPoint(0).getX(), getHotPoint(0).getY()),
                               new Point(getHotPoint(1).getX(), getHotPoint(1).getY()));
    }

    @Override
    public String getShapeName() {
        return "Linija";
    }
    @Override
    public void render(Renderer r) {
        r.drawLine(getHotPoint(0), getHotPoint(1));
    }
    
    @Override
    public boolean intersectsLine(Point p1, Point p2) {
        // Provjeri presjek dvije linije: linija brisala i segment linije
        Point hp0 = getHotPoint(0);
        Point hp1 = getHotPoint(1);
        return linesIntersect(p1, p2, hp0, hp1);
    }

    // Metoda za provjeru presjeka dvije linije
    private boolean linesIntersect(Point a1, Point a2, Point b1, Point b2) {
        
        double denom = (b2.getY() - b1.getY()) * (a2.getX() - a1.getX()) - (b2.getX() - b1.getX()) * (a2.getY() - a1.getY());
        if (denom == 0) return false; // paralelno

        double ua = ((b2.getX() - b1.getX()) * (a1.getY() - b1.getY()) - (b2.getY() - b1.getY()) * (a1.getX() - b1.getX())) / denom;
        double ub = ((a2.getX() - a1.getX()) * (a1.getY() - b1.getY()) - (a2.getY() - a1.getY()) * (a1.getX() - b1.getX())) / denom;

        return ua >= 0 && ua <= 1 && ub >= 0 && ub <= 1;
    }
    @Override
    public String getShapeID() {
        return "@LINE";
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

        LineSegment line = new LineSegment(new Point(x1, y1), new Point(x2, y2));
        stack.push(line);
    }


}
