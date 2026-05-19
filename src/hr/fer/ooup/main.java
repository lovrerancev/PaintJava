package hr.fer.ooup;

import java.util.ArrayList;
import java.util.List;

import javax.swing.SwingUtilities;

public class main {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		 SwingUtilities.invokeLater(() -> {
	            List<GraphicalObject> prototypes = new ArrayList<>();
	            prototypes.add(new LineSegment());
	            prototypes.add(new Oval());
	            

	            GUI gui = new GUI(prototypes);
	            gui.setVisible(true);
	        });

	}

}
