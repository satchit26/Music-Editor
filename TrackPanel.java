package assign12;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Vector;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;


/**
 * This class creates the panel that occupies the Center spot of the BorderLayout in 
 * SoundSketcherFrame. This class contains all necessary GUI components for the tracks as
 * well as their functionality.
 * 
 * @author Satchit Bhate -- CS 1420
 * @version 11/11/2025
 */
public class TrackPanel extends JPanel implements ActionListener{

	private int trackNumber;
	private SimpleSynthesizer synth;
	private TrackEditor trackEditor;
	private JComboBox<String> instruments;
	private JToggleButton placeNote;
	private JToggleButton muteButton;
	private JToggleButton placeVolume;
	private JToggleButton copyPaste;
	private JButton clearButton;
	private TrackEditor.Mode mode;
	
	/**
	 * This constructor creates the panel that will occupy SoundSketcherFrame. It creates
	 * all GUI components and makes them an ActionListeners whenever required.
	 * 
	 * @param trackNumber represents the trackNumber of this tab.
	 * @param songLength represents the song length of this track.
	 * @param events represents an ArrayList of AudioEvent objects.
	 * @param synth represents the synth of this track.
	 */
	public TrackPanel(int trackNumber, int songLength, ArrayList<AudioEvent> events, SimpleSynthesizer synth) {
		this.trackNumber = trackNumber;
		this.synth = synth;
		
		setLayout(new BorderLayout());
		
		//GUI COMPONENTS
		JPanel trackControls = new JPanel();
		
		//COMBOBOX
		JLabel instrumentsLabel = new JLabel("Instruments: ");
		trackControls.add(instrumentsLabel);
		
		instruments = new JComboBox<String>(new Vector<String>(synth.getInstrumentNames()));
		instruments.addActionListener(this);
		trackControls.add(instruments);
		
		//TOGGLE BUTTON
		muteButton = new JToggleButton("MUTE TRACK ");
		muteButton.addActionListener(this);
		trackControls.add(muteButton);
		
		//BUTTON GROUP
		placeNote = new JToggleButton("ADD NOTES ");
		placeVolume = new JToggleButton("ADD VOLUME ");
		copyPaste = new JToggleButton("COPY");
		placeNote.addActionListener(this);
		placeVolume.addActionListener(this);
		copyPaste.addActionListener(this);
		ButtonGroup trackButtons = new ButtonGroup();
		trackButtons.add(placeNote);
		trackButtons.add(placeVolume);
		trackButtons.add(copyPaste);
		trackControls.add(placeNote);
		trackControls.add(placeVolume);
		trackControls.add(copyPaste);
		
		//CLEAR BUTTON
	    clearButton = new JButton("CLEAR");
	    clearButton.setAlignmentX(Component.RIGHT_ALIGNMENT);
	    clearButton.addActionListener(this);
		trackControls.add(clearButton);
		
		add(trackControls,BorderLayout.PAGE_START);
		//MAIN TRACK
		this.trackEditor = new TrackEditor(trackNumber, songLength, events, synth);
		add(this.trackEditor,BorderLayout.CENTER);
	}
	
	/**
	 * This method sets the instrument of this track according to the given int value
	 * 
	 * @param num represents the int representation of the instrument that will be used
	 */
	public void setInstrument(int num) {
		synth.setInstrument(trackNumber, num);
		instruments.setSelectedIndex(num);
	}
	
	/**
	 * This method sets the song length of the track to the given duration
	 * 
	 * @param duration represents the new duration of the song that the track will have
	 */
	public void setSongLength(int duration) {
		trackEditor.setSongLength(duration);
	}
	
	public TrackEditor.Mode getMode(){
		return mode;
	}
	/**
	 * This method contains the functionality for required GUI components.
	 */
	@Override
	public void actionPerformed(ActionEvent e) {
		if(muteButton.isSelected()) {
			synth.setMute(trackNumber, true);
			muteButton.setText("UNMUTE TRACK");
		}
		if(!muteButton.isSelected()) {
			synth.setMute(trackNumber, false);
			muteButton.setText("MUTE TRACK");
		}
		if(e.getSource() == clearButton) {
			trackEditor.clearTrack();
			trackEditor.repaint();
			return;
		}
		if(placeNote.isSelected()) {
			trackEditor.setMode(TrackEditor.Mode.NOTE);
			return;
		}
		if(placeVolume.isSelected()) {
			trackEditor.setMode(TrackEditor.Mode.VOLUME);
			return;
		}
		if(copyPaste.isSelected()) {
			trackEditor.setMode(TrackEditor.Mode.COPY);
			return;
		}
		synth.setInstrument(trackNumber, instruments.getSelectedIndex());
	}
}
