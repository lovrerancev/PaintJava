package hr.fer.ooup;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class SVGRendererImpl implements Renderer {

    private List<String> lines = new ArrayList<>();
    private String fileName;

    public SVGRendererImpl(String fileName) {
        this.fileName = fileName;
        lines.add("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"no\"?>");
        lines.add("<svg xmlns=\"http://www.w3.org/2000/svg\">");
    }

    @Override
    public void drawLine(Point s, Point e) {
        lines.add(String.format(
            "<line x1=\"%d\" y1=\"%d\" x2=\"%d\" y2=\"%d\" " +
            "style=\"stroke:blue; stroke-width:1\" />",
            s.getX(), s.getY(), e.getX(), e.getY()));
    }

    @Override
    public void fillPolygon(Point[] points) {
        StringBuilder sb = new StringBuilder();
        sb.append("<polygon points=\"");

        for (Point p : points) {
            sb.append(p.getX()).append(",").append(p.getY()).append(" ");
        }

        sb.append("\" style=\"fill:blue; stroke:red; stroke-width:1\" />");
        lines.add(sb.toString());
    }

    public void close() throws IOException {
        lines.add("</svg>");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }
    }

	@Override
	public void drawRectangle(int x, int y, int width, int height) {
		// TODO Auto-generated method stub
		
	}
}
