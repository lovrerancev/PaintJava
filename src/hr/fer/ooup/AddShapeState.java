package hr.fer.ooup;

public class AddShapeState implements State {
    private DocumentModel model;
    private GraphicalObject prototype;

    private Point startPoint = null;
    private Point currentPoint = null;  // trenutna pozicija miša tijekom draganja

    private GraphicalObject newObject = null;

    public AddShapeState(DocumentModel model, GraphicalObject prototype) {
        this.model = model;
        this.prototype = prototype;
    }

    @Override
    public void mouseDown(Point mousePoint, boolean shiftDown, boolean ctrlDown) {
        startPoint = mousePoint;
        currentPoint = mousePoint;

        newObject = prototype.duplicate();

        // Postavi početne hot-pointove na početnu točku, ako objekt ima 2 hot-pointa
        if (newObject.getNumberOfHotPoints() > 0)
            newObject.setHotPoint(0, startPoint);
        if (newObject.getNumberOfHotPoints() > 1)
            newObject.setHotPoint(1, startPoint);
    }

    @Override
    public void mouseDragged(Point mousePoint) {
        currentPoint = mousePoint;

        if (newObject != null && newObject.getNumberOfHotPoints() > 1) {
            newObject.setHotPoint(1, currentPoint);
        }

        model.notifyListeners();  // repaint
    }

    @Override
    public void mouseUp(Point mousePoint, boolean shiftDown, boolean ctrlDown) {
        currentPoint = mousePoint;

        if (newObject != null && newObject.getNumberOfHotPoints() > 1) {
            newObject.setHotPoint(1, currentPoint);
        }

        model.addGraphicalObject(newObject);

        newObject = null;
        startPoint = null;
        currentPoint = null;

        model.notifyListeners();  // repaint
    }

    private Rectangle calculateBoundingBox(Point p1, Point p2) {
        int x = Math.min(p1.getX(), p2.getX());
        int y = Math.min(p1.getY(), p2.getY());
        int width = Math.abs(p1.getX() - p2.getX());
        int height = Math.abs(p1.getY() - p2.getY());
        return new Rectangle(x, y, width, height);
    }

    @Override
    public void afterDraw(Renderer r) {
        if (startPoint != null && currentPoint != null) {
            Rectangle bb = calculateBoundingBox(startPoint, currentPoint);
            //.setColor(java.awt.Color.RED);
            r.drawRectangle(bb.getX(), bb.getY(), bb.getWidth(), bb.getHeight());
        }
    }

    @Override
    public void afterDraw(Renderer r, GraphicalObject go) {}

    @Override
    public void keyPressed(int keyCode) {}

    @Override
    public void onLeaving() {
        // Očisti privremene varijable ako korisnik odustane
        newObject = null;
        startPoint = null;
        currentPoint = null;
        model.notifyListeners();
    }
}


