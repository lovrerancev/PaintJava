package hr.fer.ooup;

import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

public class SelectShapeState implements State {
    private DocumentModel model;
    private GraphicalObject selectedHotPointObject = null;
    private int selectedHotPointIndex = -1;
    private Point lastMousePoint = null;

    public SelectShapeState(DocumentModel model) {
        this.model = model;
    }

    @Override
    public void mouseDown(Point mousePoint, boolean shiftDown, boolean ctrlDown) {
        lastMousePoint = mousePoint;

        
        for (GraphicalObject obj : model.list()) {
            if (!obj.isSelected()) continue;
            int n = obj.getNumberOfHotPoints();
            for (int i = 0; i < n; i++) {
                Point hp = obj.getHotPoint(i);
                if (hp.distanceFrom(mousePoint) <= 10) {
                    selectedHotPointObject = obj;
                    selectedHotPointIndex = i;
                    return;
                }
            }
        }

        // Inače selekcija objekata
        GraphicalObject go = model.findSelectedGraphicalObject(mousePoint);
        if (go == null) {
            if (!ctrlDown) model.clearSelection();
        } else {
            if (ctrlDown) {
                go.setSelected(!go.isSelected());
            } else {
                model.clearSelection();
                go.setSelected(true);
            }
        }
    }

    @Override
    public void mouseDragged(Point mousePoint) {
        if (selectedHotPointObject != null && selectedHotPointIndex != -1) {
            selectedHotPointObject.setHotPoint(selectedHotPointIndex, mousePoint);
        } else if (lastMousePoint != null) {
            int dx = mousePoint.getX() - lastMousePoint.getX();
            int dy = mousePoint.getY() - lastMousePoint.getY();
            Point delta = new Point(dx, dy);
            for (GraphicalObject obj : model.list()) {
                if (obj.isSelected()) {
                    obj.translate(delta);
                }
            }
            lastMousePoint = mousePoint;
        }
    }

    @Override
    public void mouseUp(Point mousePoint, boolean shiftDown, boolean ctrlDown) {
        selectedHotPointObject = null;
        selectedHotPointIndex = -1;
        lastMousePoint = null;
    }

    @Override
    public void keyPressed(int keyCode) {
        List<GraphicalObject> selected = model.getSelectedObjects();

        switch (keyCode) {
            case KeyEvent.VK_UP:
                selected.forEach(obj -> obj.translate(new Point(0, -1)));
                break;
            case KeyEvent.VK_DOWN:
                selected.forEach(obj -> obj.translate(new Point(0, 1)));
                break;
            case KeyEvent.VK_LEFT:
                selected.forEach(obj -> obj.translate(new Point(-1, 0)));
                break;
            case KeyEvent.VK_RIGHT:
                selected.forEach(obj -> obj.translate(new Point(1, 0)));
                break;
            case KeyEvent.VK_PLUS:
            case KeyEvent.VK_EQUALS:
                selected.forEach(model::increaseZ);
                break;
            case KeyEvent.VK_MINUS:
                selected.forEach(model::decreaseZ);
                break;
            case KeyEvent.VK_G:
            	groupSelected();
                break;

            case KeyEvent.VK_U:
            	  ungroupSelected();
            	    break;
            
        }
    }

    @Override
    public void afterDraw(Renderer r, GraphicalObject go) {
        if (go.isSelected()) {
            Rectangle box = go.getBoundingBox();
            r.drawRectangle(box.getX(), box.getY(), box.getWidth(), box.getHeight());
        }
    }

    @Override
    public void afterDraw(Renderer r) {
        List<GraphicalObject> selected = model.getSelectedObjects();
        if (selected.size() == 1) {
            GraphicalObject go = selected.get(0);
            int n = go.getNumberOfHotPoints();
            for (int i = 0; i < n; i++) {
                Point hp = go.getHotPoint(i);
                r.drawRectangle(hp.getX() - 3, hp.getY() - 3, 6, 6);
            }
        }
    }

    @Override
    public void onLeaving() {
        model.clearSelection();
    }
    
    private void groupSelected() {
    	List<GraphicalObject> selected = new ArrayList<>(model.getSelectedObjects());


        if (selected.size() < 2) return;

        for (GraphicalObject obj : selected) {
            model.removeGraphicalObject(obj);
        }

        CompositeShape composite = new CompositeShape(new ArrayList<>(selected));
        composite.setSelected(true);
        model.addGraphicalObject(composite);
    }
    
    private void ungroupSelected() {
        List<GraphicalObject> selected = model.getSelectedObjects();

        if (selected.size() == 1 && selected.get(0) instanceof CompositeShape) {
            CompositeShape composite = (CompositeShape) selected.get(0);
            model.removeGraphicalObject(composite);
            for (GraphicalObject child : composite.getChildren()) {
                model.addGraphicalObject(child);
                child.setSelected(true);
            }
        }
    }

}
