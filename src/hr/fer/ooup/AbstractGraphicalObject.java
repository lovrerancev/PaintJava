package hr.fer.ooup;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractGraphicalObject implements GraphicalObject{
	protected List<Point> hotPoints;
    protected List<Boolean> hotPointsSelected;
    protected boolean selected;
    private List<GraphicalObjectListener> listeners;

    public AbstractGraphicalObject(List<Point> hotPoints) {
        this.hotPoints = new ArrayList<>(hotPoints);
        this.hotPointsSelected = new ArrayList<>();
        for (int i = 0; i < hotPoints.size(); i++) {
            hotPointsSelected.add(false);
        }
        selected = false;
        listeners = new ArrayList<>();
    }

    @Override
    public boolean isSelected() {
        return selected;
    }

    @Override
    public void setSelected(boolean selected) {
        this.selected = selected;
        notifySelectionChanged();
    }

    @Override
    public int getNumberOfHotPoints() {
        return hotPoints.size();
    }

    @Override
    public Point getHotPoint(int index) {
        return hotPoints.get(index);
    }

    @Override
    public void setHotPoint(int index, Point point) {
        hotPoints.set(index, point);
        notifyChanged();
    }

    @Override
    public boolean isHotPointSelected(int index) {
        return hotPointsSelected.get(index);
    }

    @Override
    public void setHotPointSelected(int index, boolean selected) {
        hotPointsSelected.set(index, selected);
        notifyChanged();
    }

    @Override
    public double getHotPointDistance(int index, Point mousePoint) {
        return GeometryUtil.distanceFromPoint(hotPoints.get(index), mousePoint);
    }

    @Override
    public void translate(Point delta) {
        for (int i = 0; i < hotPoints.size(); i++) {
            Point p = hotPoints.get(i);
            hotPoints.set(i, p.translate(delta));
        }
        notifyChanged();
    }

    @Override
    public void addGraphicalObjectListener(GraphicalObjectListener l) {
        listeners.add(l);
    }

    @Override
    public void removeGraphicalObjectListener(GraphicalObjectListener l) {
        listeners.remove(l);
    }

    protected void notifyChanged() {
        for (GraphicalObjectListener l : listeners) {
            l.graphicalObjectChanged(this);
        }
    }

    protected void notifySelectionChanged() {
        for (GraphicalObjectListener l : listeners) {
            l.graphicalObjectSelectionChanged(this);
        }
    }
}
