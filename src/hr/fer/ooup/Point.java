package hr.fer.ooup;

public class Point {
	 private int x;
	    private int y;

	    public Point(int x, int y) {
	        this.x = x;
	        this.y = y;
	    }

	    public int getX() { return x; }
	    public int getY() { return y; }

	    public Point translate(Point dp) {
	        return new Point(x + dp.x, y + dp.y);
	    }

	    public Point difference(Point p) {
	        return new Point(x - p.x, y - p.y);
	    }
	    
	    public double distanceFrom(Point other) {
	        double dx = this.x - other.x;
	        double dy = this.y - other.y;
	        return Math.sqrt(dx * dx + dy * dy);
	    }
}
