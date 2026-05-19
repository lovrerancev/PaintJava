package hr.fer.ooup;

import java.awt.Polygon;
import java.awt.geom.Line2D;
import java.awt.*;

public class GeometryUtil {
	public static double distanceFromPoint(Point point1, Point point2) {
		// izračunaj euklidsku udaljenost između dvije točke ...
		int dx = point1.getX() - point2.getX();
        int dy = point1.getY() - point2.getY();
        return Math.sqrt(dx * dx + dy * dy);
	} 
	
	public static double distanceFromLineSegment(Point s, Point e, Point p) {
		// Izračunaj koliko je točka P udaljena od linijskog segmenta određenog
		// početnom točkom S i završnom točkom E. Uočite: ako je točka P iznad/ispod
		// tog segmenta, ova udaljenost je udaljenost okomice spuštene iz P na S-E.
		// Ako je točka P "prije" točke S ili "iza" točke E, udaljenost odgovara
		// udaljenosti od P do početne/konačne točke segmenta.
        double lineLength = distanceFromPoint(s, e);
        if (lineLength == 0) return distanceFromPoint(s, p);

        // Vektori
        double dx = e.getX() - s.getX();
        double dy = e.getY() - s.getY();

        // Projekcija p na liniju
        double t = ((p.getX() - s.getX()) * dx + (p.getY() - s.getY()) * dy) / (lineLength * lineLength);

        if (t < 0) return distanceFromPoint(s, p);
        else if (t > 1) return distanceFromPoint(e, p);

        // Najbliža točka na segmentu
        double projX = s.getX() + t * dx;
        double projY = s.getY() + t * dy;

        double distX = p.getX() - projX;
        double distY = p.getY() - projY;

        return Math.sqrt(distX * distX + distY * distY);
    }
	
	public static boolean linesIntersect(Point p1, Point p2, Point q1, Point q2) {
	    double o1 = orientation(p1, p2, q1);
	    double o2 = orientation(p1, p2, q2);
	    double o3 = orientation(q1, q2, p1);
	    double o4 = orientation(q1, q2, p2);

	    return (o1 != o2) && (o3 != o4);
	}

	public static int orientation(Point a, Point b, Point c) {
	    double val = (b.getY() - a.getY()) * (c.getX() - b.getX()) -
	                 (b.getX() - a.getX()) * (c.getY() - b.getY());

	    if (val == 0.0) return 0; // kolinearno
	    return (val > 0.0) ? 1 : 2; // smjer
	}


}
