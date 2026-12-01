import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;

import javax.swing.*;

import org.openstreetmap.gui.jmapviewer.Coordinate;
import org.openstreetmap.gui.jmapviewer.JMapViewer;
import org.openstreetmap.gui.jmapviewer.MapPolygonImpl;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;


public class Driver {
	
	// Declare class data
	static JMapViewer map;
	static JComboBox<Integer> time;
	static JButton play;
	static JCheckBox stops;
	
	static Image raccoonImg;
	static IconMarker raccoon;
	static Timer timer;
	static int index;
	
    public static void main(String[] args) throws FileNotFoundException, IOException {

    	System.setProperty("http.agent", "RaccoonTripAnimation/1.0(student-project)");
    	// Read file and call stop detection
    	TripPoint.readFile("triplog.csv");
    	
    	TripPoint.h1StopDetection(); 
    	
    	
    	// Set up frame, include your name in the title
    	JFrame frame = new JFrame("Project 5 - Micah Alexander");
    	frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    	frame.setSize(800,600);
    	frame.setLayout(new BorderLayout());
        
        // Set up Panel for input selections
        JPanel inputs = new JPanel();
    	
        // Play Button
        play = new JButton("Play");
         
    	
        // CheckBox to enable/disable stops
        stops = new JCheckBox();
    	
        // ComboBox to pick animation time
        Integer[] times = {15,30,60,90};
        time = new JComboBox<>(times);
        
        JLabel timeLabel = new JLabel("Include Stops");
    	
        // Add all to top panel
        inputs.add(time);
        inputs.add(stops);
        inputs.add(timeLabel);
        inputs.add(play);
        
        // Set up mapViewer
    	map = new JMapViewer();
        
        
        // Add listeners for GUI components
    	raccoonImg = new ImageIcon("raccoon.png").getImage();

        play.addActionListener(e ->{
       
        	playAndResetAnimation();
        });

        // Set the map center and zoom level
        
        double centerLat = 35.374046;
        double centerLon = -115.60065;
        

    	map.setDisplayPosition(new Coordinate(centerLat, centerLon), 6);
    	
    	
        frame.add(inputs, BorderLayout.NORTH);
        frame.add(map, BorderLayout.CENTER);
    	frame.setVisible(true);
        
    }
    
    // Animate the trip based on selections from the GUI components

    private static void playAndResetAnimation() {
    	
    	if(timer != null) {
    		timer.stop();
    	}
    	
    	map.removeAllMapMarkers();
    	map.removeAllMapPolygons();
    	
    	
    	    	
    	ArrayList<TripPoint> trip;
    	if(stops.isSelected()) {
    		trip = TripPoint.getTrip();
    	}
    	else {
    		trip = TripPoint.getMovingTrip();
    	}
    
    	TripPoint begin = trip.get(0);
    
    	Coordinate start = new Coordinate(begin.getLat(), begin.getLon());
    
    
    	raccoon =  new IconMarker(start, raccoonImg);
    	map.addMapMarker(raccoon);
    	
    	int seconds = (int) time.getSelectedItem();
    	int delay = (seconds * 1000) / (trip.size() -1);
    	index = 0;
    	
    	timer = new Timer(delay, new ActionListener() {
    		public void actionPerformed(ActionEvent e) {
    			if(++index >= trip.size()) {
    				timer.stop();
    				return;
    			}
    			
    			Coordinate previous = new Coordinate(trip.get(index -1).getLat(), trip.get(index -1).getLon());
    			Coordinate current = new Coordinate(trip.get(index).getLat(), trip.get(index).getLon());
    			
    			MapPolygonImpl path = new MapPolygonImpl(previous, current, previous);
    			path.setColor(Color.RED);
    			path.setBackColor(new Color(0,0,0,0));
    			map.addMapPolygon(path);
    			
    			raccoon.setLat(current.getLat());
    			raccoon.setLon(current.getLon());
    			map.repaint();
    		}
    		
    	});
    	timer.start();
    
    	
    	
}
    
}