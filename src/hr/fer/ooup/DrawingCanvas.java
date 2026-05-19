package hr.fer.ooup;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;

import javax.swing.JPanel;

public class DrawingCanvas extends JPanel{
	private DocumentModel model;
    private State currentState;

    public DrawingCanvas(DocumentModel model) {
        this.model = model;
        this.model.addDocumentModelListener(this::repaint);


        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (currentState != null)
                    currentState.mouseDown(new Point(e.getX(), e.getY()), e.isShiftDown(), e.isControlDown());
//                System.out.println("pritisnut");
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (currentState != null)
                    currentState.mouseUp(new Point(e.getX(), e.getY()), e.isShiftDown(), e.isControlDown());
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (currentState != null)
                    currentState.mouseDragged(new Point(e.getX(), e.getY()));
//                System.out.println(e.getX() +" "+  e.getY());
            }
        });
    }

    public void setCurrentState(State currentState) {
        this.currentState = currentState;
    }

    @Override
    protected void paintComponent(java.awt.Graphics g) {
        super.paintComponent(g);
        G2DRendererImpl r = new G2DRendererImpl((Graphics2D) g);

        for (GraphicalObject go : model.list()) {
            go.render(r);
            if (currentState != null)
                currentState.afterDraw(r, go);
        }

        if (currentState != null)
            currentState.afterDraw(r);
    }

	public DocumentModel getModel() {
		// TODO Auto-generated method stub
		return model;
	}
}
