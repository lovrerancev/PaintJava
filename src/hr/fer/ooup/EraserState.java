package hr.fer.ooup;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class EraserState implements State {

    private Path2D eraserPath;
    private List<Point> points;
    private DocumentModel model;   // Model u kojem su svi grafički objekti
    private DrawingCanvas canvas;  // Referenca na platno za repaint

    public EraserState(DocumentModel model, DrawingCanvas canvas) {
        this.model = model;
        this.canvas = canvas;
        this.points = new ArrayList<>();
        this.eraserPath = new Path2D.Double();
    }

    @Override
    public void mouseDown(Point mousePoint, boolean shiftDown, boolean ctrlDown) {
        points.clear();
        points.add(mousePoint);
        eraserPath.reset();
        eraserPath.moveTo(mousePoint.getX(), mousePoint.getY());
    }

    @Override
    public void mouseDragged(Point mousePoint) {
        points.add(mousePoint);
        eraserPath.lineTo(mousePoint.getX(), mousePoint.getY());
        canvas.repaint();
    }

    @Override
    public void mouseUp(Point mousePoint, boolean shiftDown, boolean ctrlDown) {
        points.add(mousePoint);
        eraserPath.lineTo(mousePoint.getX(), mousePoint.getY());

        Iterator<GraphicalObject> it = model.getObjects().iterator();
        while (it.hasNext()) {
            GraphicalObject go = it.next();

            // Provjeri presjek krivulje brisala i objekta koristeći objektovu metodu intersectsLine
            if (intersects(go, eraserPath)) {
                it.remove();  // briši objekt iz modela
            }
        }

        eraserPath.reset();
        points.clear();
        canvas.repaint();
    }

    @Override
    public void keyPressed(int keyCode) {
        if (keyCode == KeyEvent.VK_ESCAPE) {
            onLeaving();
        }
    }

    @Override
    public void afterDraw(Renderer r, GraphicalObject go) {
        // ne treba ništa
    }

    @Override
    public void afterDraw(Renderer r) {
        if (points.size() < 2) return;

        for (int i = 0; i < points.size() - 1; i++) {
            Point p1 = points.get(i);
            Point p2 = points.get(i + 1);
            r.drawLine(new Point(p1.getX(), p1.getY()), new Point(p2.getX(), p2.getY()));
        }
    }

    @Override
    public void onLeaving() {
        eraserPath.reset();
        points.clear();
        canvas.repaint();
    }

    // Provjera presjeka krivulje brisala s objektom
    private boolean intersects(GraphicalObject go, Path2D path) {
        for (int i = 0; i < points.size() - 1; i++) {
            Point p1 = points.get(i);
            Point p2 = points.get(i + 1);

           
            if (go.intersectsLine(p1, p2)) {
                return true;
            }
        }
        return false;
    }


}
