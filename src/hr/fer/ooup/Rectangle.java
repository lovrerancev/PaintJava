package hr.fer.ooup;

public class Rectangle {
	private int x, y, width, height;

    public Rectangle(int x, int y, int width, int height) {
        this.x = x; this.y = y; this.width = width; this.height = height;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    
    private Rectangle calculateBoundingBox(Point p1, Point p2) {
        int x = Math.min(p1.getX(), p2.getX());
        int y = Math.min(p1.getY(), p2.getY());
        int width = Math.abs(p1.getX() - p2.getX());
        int height = Math.abs(p1.getY() - p2.getY());
        return new Rectangle(x, y, width, height);
    }
    
    public boolean intersectsLine(Point p1, Point p2) {
        // Prvo provjeri da li su obje točke unutar pravokutnika
        if (contains(p1) && contains(p2)) return true;

        // Definiraj 4 kuta pravokutnika
        Point topLeft = new Point(x, y);
        Point topRight = new Point(x + width, y);
        Point bottomLeft = new Point(x, y + height);
        Point bottomRight = new Point(x + width, y + height);

        // Provjeri presjek linije s 4 stranice pravokutnika
        if (linesIntersect(p1, p2, topLeft, topRight)) return true;
        if (linesIntersect(p1, p2, topRight, bottomRight)) return true;
        if (linesIntersect(p1, p2, bottomRight, bottomLeft)) return true;
        if (linesIntersect(p1, p2, bottomLeft, topLeft)) return true;

        return false;
    }

    // Provjera sadrži li pravokutnik točku
    public boolean contains(Point p) {
        return p.getX() >= x && p.getX() <= x + width &&
               p.getY() >= y && p.getY() <= y + height;
    }

    // Metoda za provjeru presjeka dviju linija (p1-p2 i p3-p4)
    private boolean linesIntersect(Point p1, Point p2, Point p3, Point p4) {
        int d1 = direction(p3, p4, p1);
        int d2 = direction(p3, p4, p2);
        int d3 = direction(p1, p2, p3);
        int d4 = direction(p1, p2, p4);

        if (((d1 > 0 && d2 < 0) || (d1 < 0 && d2 > 0)) &&
            ((d3 > 0 && d4 < 0) || (d3 < 0 && d4 > 0))) {
            return true;
        }

        // Provjera ako su točke kolinearne i leže na segmentima
        if (d1 == 0 && onSegment(p3, p4, p1)) return true;
        if (d2 == 0 && onSegment(p3, p4, p2)) return true;
        if (d3 == 0 && onSegment(p1, p2, p3)) return true;
        if (d4 == 0 && onSegment(p1, p2, p4)) return true;

        return false;
    }

    // Pomoćna metoda: orijentacija trojke točaka (p, q, r)
    private int direction(Point p, Point q, Point r) {
        return (q.getX() - p.getX()) * (r.getY() - p.getY()) - (q.getY() - p.getY()) * (r.getX() - p.getX());
    }

    // Provjera nalazi li se točka r na segmentu p-q
    private boolean onSegment(Point p, Point q, Point r) {
        return r.getX() >= Math.min(p.getX(), q.getX()) &&
               r.getX() <= Math.max(p.getX(), q.getX()) &&
               r.getY() >= Math.min(p.getY(), q.getY()) &&
               r.getY() <= Math.max(p.getY(), q.getY());
    }
    
    public double selectionDistance(Point p) {
        int rx = getX();
        int ry = getY();
        int rw = getWidth();
        int rh = getHeight();
        
        int px = p.getX();
        int py = p.getY();
        
        int dx = 0;
        if (px < rx) dx = rx - px;
        else if (px > rx + rw) dx = px - (rx + rw);

        int dy = 0;
        if (py < ry) dy = ry - py;
        else if (py > ry + rh) dy = py - (ry + rh);

        return Math.hypot(dx, dy);
    }
    
    public Rectangle union(Rectangle other) {
        int x1 = Math.min(this.getX(), other.getX());
        int y1 = Math.min(this.getY(), other.getY());
        int x2 = Math.max(this.getX() + this.getWidth(), other.getX() + other.getWidth());
        int y2 = Math.max(this.getY() + this.getHeight(), other.getY() + other.getHeight());

        return new Rectangle(x1, y1, x2 - x1, y2 - y1);
    }

}
