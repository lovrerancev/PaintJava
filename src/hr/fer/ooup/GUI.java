package hr.fer.ooup;

import java.awt.BorderLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

public class GUI extends JFrame{
	private State currentState;
    private DrawingCanvas canvas;

    public GUI(List<GraphicalObject> prototypes) {
        setTitle("Crtanje");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(800, 600);

        DocumentModel model = new DocumentModel();
        canvas = new DrawingCanvas(model);

        currentState = new IdleState();
        canvas.setCurrentState(currentState);

        // Key listener za ESC i prosljeđivanje događaja
        canvas.addKeyListener((KeyListener) new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    currentState.onLeaving();
                    currentState = new IdleState();
                    canvas.setCurrentState(currentState);
                }
                currentState.keyPressed(e.getKeyCode());
            }
        });

        // Osiguraj da canvas može primati fokus za tipkovnicu
        canvas.setFocusable(true);
        canvas.requestFocusInWindow();

        JPanel toolBar = new JPanel();
        for (GraphicalObject proto : prototypes) {
            JButton btn = new JButton(proto.getShapeName());
            btn.addActionListener(e -> {
                currentState.onLeaving();  // Očisti prethodno stanje ako treba
                currentState = new AddShapeState(canvas.getModel(), proto);  // Postavi novo stanje
                canvas.setCurrentState(currentState);
                canvas.requestFocusInWindow();  // Vrati fokus za tipkovnicu ako koristiš tipke
            });
            toolBar.add(btn);
        }
        JButton selectBtn = new JButton("Selektiraj");
        selectBtn.addActionListener(e -> {
            currentState.onLeaving();
            currentState = new SelectShapeState(canvas.getModel());
            canvas.setCurrentState(currentState);
            canvas.requestFocusInWindow();
        });
        toolBar.add(selectBtn);
        
        JButton eraserBtn = new JButton("Eraser");
        eraserBtn.addActionListener(e -> {
            currentState.onLeaving();
            currentState = new EraserState(canvas.getModel(), canvas);
            canvas.setCurrentState(currentState);
            canvas.requestFocusInWindow();
        });
        toolBar.add(eraserBtn);
        JButton exportButton = new JButton("SVG Export");
        exportButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Export to SVG");

            int userSelection = fileChooser.showSaveDialog(this);

            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File fileToSave = fileChooser.getSelectedFile();
                String fileName = fileToSave.getAbsolutePath();

                if (!fileName.toLowerCase().endsWith(".svg")) {
                    fileName += ".svg";
                }

                try {
                    SVGRendererImpl renderer = new SVGRendererImpl(fileName);
                    for (GraphicalObject obj : model.list()) {
                        obj.render(renderer);
                    }
                    renderer.close();
                    JOptionPane.showMessageDialog(this, "SVG export successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                } catch (IOException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Error exporting SVG: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        toolBar.add(exportButton);
        
        JButton saveButton = new JButton("Pohrani");
        saveButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Pohrani crtež");

            int choice = fileChooser.showSaveDialog(this);
            if (choice == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                if (!file.getName().toLowerCase().endsWith(".txt")) {
                    file = new File(file.getAbsolutePath() + ".txt");
                }

                List<String> lines = new ArrayList<>();
                for (GraphicalObject obj : canvas.getModel().list()) {
                    obj.save(lines);
                }

                try {
                    Files.write(file.toPath(), lines);
                    JOptionPane.showMessageDialog(this, "Uspješno pohranjeno!", "Pohrana", JOptionPane.INFORMATION_MESSAGE);
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, "Greška pri pohrani: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        toolBar.add(saveButton);
        
        JButton loadButton = new JButton("Učitaj");
        loadButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Učitaj crtež");

            int choice = fileChooser.showOpenDialog(this);
            if (choice == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();

                try {
                    List<String> lines = Files.readAllLines(file.toPath());

                    // Priprema mape identifikatora na prototipe
                    Map<String, GraphicalObject> prototypeMap = new HashMap<>();
                    prototypeMap.put("@LINE", new LineSegment());
                    prototypeMap.put("@OVAL", new Oval());
                    prototypeMap.put("@COMP", new CompositeShape());

                    Stack<GraphicalObject> stack = new Stack<>();

                    for (String line : lines) {
                        int spaceIndex = line.indexOf(" ");
                        String id = (spaceIndex == -1) ? line : line.substring(0, spaceIndex);
                        String data = (spaceIndex == -1) ? "" : line.substring(spaceIndex + 1);

                        GraphicalObject prototype = prototypeMap.get(id);
                        if (prototype != null) {
                            prototype.load(stack, data);
                        } else {
                            JOptionPane.showMessageDialog(this, "Nepoznat identifikator: " + id, "Greška", JOptionPane.ERROR_MESSAGE);
                        }
                    }

                    // Dodavanje u model
                   
                    model.clear();  
                    while (!stack.isEmpty()) {
                        model.addGraphicalObject(stack.remove(0));
                    }

                    JOptionPane.showMessageDialog(this, "Učitavanje uspješno!", "Učitano", JOptionPane.INFORMATION_MESSAGE);

                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, "Greška pri učitavanju: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        toolBar.add(loadButton);




        getContentPane().add(toolBar, BorderLayout.PAGE_START);
        getContentPane().add(canvas, BorderLayout.CENTER);

        // Dodaj testne objekte
//        LineSegment ls = new LineSegment();
//        ls.setHotPoint(0, new Point(100, 100));
//        ls.setHotPoint(1, new Point(300, 150));
//        model.addGraphicalObject(ls);
//
//        Oval oval = new Oval();
//        oval.setHotPoint(0, new Point(200, 200));
//        oval.setHotPoint(1, new Point(400, 300));
//        model.addGraphicalObject(oval);
        
        
        
        
    }
    
    

    
    
}
