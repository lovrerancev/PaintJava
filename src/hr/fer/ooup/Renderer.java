package hr.fer.ooup;

public interface Renderer {
	void drawLine(Point s, Point e);
	void fillPolygon(Point[] points);
	public void drawRectangle(int x, int y, int width, int height);
}
