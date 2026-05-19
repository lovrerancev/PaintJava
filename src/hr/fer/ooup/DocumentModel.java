package hr.fer.ooup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DocumentModel {
	public final static double SELECTION_PROXIMITY = 10;

	private List<GraphicalObject> objects = new ArrayList<>();
	private List<GraphicalObject> roObjects = Collections.unmodifiableList(objects);
	private List<DocumentModelListener> listeners = new ArrayList<>();
	private List<GraphicalObject> selectedObjects = new ArrayList<>();
	private List<GraphicalObject> roSelectedObjects = Collections.unmodifiableList(selectedObjects);

	private final GraphicalObjectListener goListener = new GraphicalObjectListener() {
		@Override
		public void graphicalObjectChanged(GraphicalObject go) {
			updateSelection(go);
			notifyListeners();
		}

		@Override
		public void graphicalObjectSelectionChanged(GraphicalObject go) {
			updateSelection(go);
			notifyListeners();
		}
	};

	public DocumentModel() {
	}

	public void clear() {
		for (GraphicalObject go : objects) {
			go.removeGraphicalObjectListener(goListener);
		}
		objects.clear();
		selectedObjects.clear();
		notifyListeners();
	}

	public void addGraphicalObject(GraphicalObject obj) {
		if (!objects.contains(obj)) {
			objects.add(obj);
			obj.addGraphicalObjectListener(goListener);
			updateSelection(obj);
			notifyListeners();
		}
	}

	public void removeGraphicalObject(GraphicalObject obj) {
		if (objects.remove(obj)) {
			obj.removeGraphicalObjectListener(goListener);
			selectedObjects.remove(obj);
			notifyListeners();
		}
	}

	public List<GraphicalObject> list() {
		return roObjects;
	}

	public void addDocumentModelListener(DocumentModelListener l) {
		listeners.add(l);
	}

	public void removeDocumentModelListener(DocumentModelListener l) {
		listeners.remove(l);
	}

	public void notifyListeners() {
		for (DocumentModelListener l : listeners) {
			l.documentChange();
		}
	}

	public List<GraphicalObject> getSelectedObjects() {
		return roSelectedObjects;
	}

	public void increaseZ(GraphicalObject go) {
		int index = objects.indexOf(go);
		if (index >= 0 && index < objects.size() - 1) {
			Collections.swap(objects, index, index + 1);
			notifyListeners();
		}
	}

	public void decreaseZ(GraphicalObject go) {
		int index = objects.indexOf(go);
		if (index > 0) {
			Collections.swap(objects, index, index - 1);
			notifyListeners();
		}
	}

	public GraphicalObject findSelectedGraphicalObject(Point mousePoint) {
		GraphicalObject result = null;
		double minDist = SELECTION_PROXIMITY;
		for (GraphicalObject go : objects) {
			double dist = go.selectionDistance(mousePoint);
			if (dist <= minDist) {
				minDist = dist;
				result = go;
			}
		}
		return result;
	}

	public int findSelectedHotPoint(GraphicalObject object, Point mousePoint) {
		int selectedIndex = -1;
		double minDist = SELECTION_PROXIMITY;
		for (int i = 0; i < object.getNumberOfHotPoints(); i++) {
			double dist = object.getHotPoint(i).distanceFrom(mousePoint);
			if (dist <= minDist) {
				minDist = dist;
				selectedIndex = i;
			}
		}
		return selectedIndex;
	}

	private void updateSelection(GraphicalObject go) {
		if (go.isSelected() && !selectedObjects.contains(go)) {
			selectedObjects.add(go);
		} else if (!go.isSelected() && selectedObjects.contains(go)) {
			selectedObjects.remove(go);
		}
	}
	public List<GraphicalObject> getObjects() {
	    return this.objects;  

	}
	
	public void clearSelection() {
	    for (GraphicalObject go : new ArrayList<>(selectedObjects)) {
	        go.setSelected(false);  
	    }
	    selectedObjects.clear();
	    notifyListeners();
	}
	
	

}
