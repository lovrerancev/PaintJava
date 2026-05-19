package hr.fer.ooup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Stack;

public class CompositeShape implements GraphicalObject {

    private List<GraphicalObject> children = new ArrayList<>();
    private boolean selected = false;
    private List<GraphicalObjectListener> listeners = new ArrayList<>();

    public CompositeShape(List<GraphicalObject> children) {
        this.children.addAll(children);
    }

    public CompositeShape() {
        this.children = new ArrayList<>();
    }
    @Override
    public void render(Renderer r) {
        for (GraphicalObject child : children) {
            child.render(r);
        }
    }

    @Override
    public Rectangle getBoundingBox() {
        Rectangle box = null;
        for (GraphicalObject child : children) {
            Rectangle childBox = child.getBoundingBox();
            if (box == null) box = childBox;
            else box = box.union(childBox);
        }
        return box;
    }


    @Override
    public double selectionDistance(Point mousePoint) {
        return getBoundingBox().selectionDistance(mousePoint);
    }

    

    @Override
    public void translate(Point delta) {
        for (GraphicalObject child : children) {
            child.translate(delta);
        }
        notifyListenersChanged();
    }

    @Override
    public boolean isSelected() {
        return selected;
    }

    @Override
    public void setSelected(boolean selected) {
        this.selected = selected;
        for (GraphicalObject child : children) {
            child.setSelected(selected);
        }
        notifyListenersSelectionChanged();
    }

    @Override
    public int getNumberOfHotPoints() {
        return 0; // nema hot pointova
    }

    @Override
    public Point getHotPoint(int index) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setHotPoint(int index, Point point) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isHotPointSelected(int index) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setHotPointSelected(int index, boolean selected) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getHotPointDistance(int index, Point mousePoint) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addGraphicalObjectListener(GraphicalObjectListener l) {
        listeners.add(l);
    }

    @Override
    public void removeGraphicalObjectListener(GraphicalObjectListener l) {
        listeners.remove(l);
    }

    private void notifyListenersChanged() {
        for (GraphicalObjectListener l : listeners) {
            l.graphicalObjectChanged(this);
        }
    }

    private void notifyListenersSelectionChanged() {
        for (GraphicalObjectListener l : listeners) {
            l.graphicalObjectSelectionChanged(this);
        }
    }

    public List<GraphicalObject> getChildren() {
        return children;
    }

	@Override
	public String getShapeName() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public GraphicalObject duplicate() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean intersectsLine(Point p1, Point p2) {
		// TODO Auto-generated method stub
		return false;
	}
	
	@Override
	public String getShapeID() {
	    return "@COMP";
	}

	@Override
	public void save(List<String> rows) {
	    for (GraphicalObject go : children) {
	        go.save(rows);
	    }
	    rows.add(String.format("%s %d", getShapeID(), children.size()));
	}
	
	@Override
	public void load(Stack<GraphicalObject> stack, String data) {
	    int count = Integer.parseInt(data.trim());

	    List<GraphicalObject> children = new ArrayList<>();
	    for (int i = 0; i < count; i++) {
	        children.add(stack.pop());
	    }
	    Collections.reverse(children);  // da ostanu u izvornom redoslijedu

	    CompositeShape comp = new CompositeShape(children);
	    stack.push(comp);
	}


}
