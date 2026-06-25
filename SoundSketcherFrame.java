package assign12;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JToggleButton;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * This class creates a new frame for the sound sketcher program, including all GUI components
 * and their functionality
 * 
 * @author Satchit Bhate -- CS 1420
 * @version 11/11/2025
 */
public class SoundSketcherFrame extends JFrame implements ActionListener, ChangeListener{
	/**
	 * REQUIRED STATIC UID
	 */
	private static final long serialVersionUID = 1L;
	
	
	private static final int TEMPO = 300;
	private static final int DURATION = 16;
	
	private Song song;
	TrackPanel[] trackPanels = new TrackPanel[10];
	private JToggleButton playButton;
	private JToggleButton loopButton;
	private JSlider tempoSlider;
	private JSpinner durationSpinner;
	private JMenuItem saveItem;
	private JMenuItem loadItem;
	/**
	 * This constructor creates the main frame, including all GUI components and adds
	 * necessary components to be ActionListeners and ChangeListeners as needed.
	 */
	public SoundSketcherFrame() {
		song = new Song(TEMPO,DURATION);
		setPreferredSize(new Dimension(1200, 800));
		setTitle("Sound Sketcher");
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		
		//MAIN CONTENT PANE
		getContentPane().setLayout(new BorderLayout());
		
		//TOP PANE SECTION
		JPanel topPanel = new JPanel();
		topPanel.setLayout(new FlowLayout());
		topPanel.setBackground(Color.LIGHT_GRAY);
		
		playButton = new JToggleButton("PLAY");
		playButton.setPreferredSize(new Dimension(200,50));
		playButton.addActionListener(this);
		topPanel.add(playButton);
		
		loopButton = new JToggleButton("ENABLE LOOPING");
		loopButton.setPreferredSize(new Dimension(200,50));
		loopButton.addActionListener(this);
		topPanel.add(loopButton);
		
		getContentPane().add(topPanel,BorderLayout.PAGE_START);
		
		//RIGHT PANE SECTION
		JPanel rightPanel = new JPanel();
		rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
		
		JLabel tempoSliderLabel = new JLabel("TEMPO");
		tempoSliderLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
		rightPanel.add(tempoSliderLabel);
		
		tempoSlider = new JSlider(20, 600, 20);
		tempoSlider.setMajorTickSpacing(60);
		tempoSlider.setMinorTickSpacing(20);
		tempoSlider.setPaintTicks(true);
		tempoSlider.createStandardLabels(10);
		tempoSlider.setPaintLabels(true);
		tempoSlider.setOrientation(JSlider.VERTICAL);
		tempoSlider.setBackground(Color.LIGHT_GRAY);
		tempoSlider.setAlignmentX(Component.CENTER_ALIGNMENT);
		tempoSlider.addChangeListener(this);
		rightPanel.add(tempoSlider);
		
		JLabel spinnerLabel = new JLabel("DURATION");
		spinnerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
		rightPanel.add(spinnerLabel);
		
		durationSpinner = new JSpinner(new SpinnerNumberModel(DURATION, 4, 1024, 4));
		durationSpinner.setAlignmentX(Component.CENTER_ALIGNMENT);
		durationSpinner.addChangeListener(this);
		
		rightPanel.add(durationSpinner);
		rightPanel.setBackground(Color.LIGHT_GRAY);
		
		getContentPane().add(rightPanel,BorderLayout.LINE_END);
	
		//CENTER PANE SECTION
		JTabbedPane trackTabs = new JTabbedPane();
		for(int i = 0; i < 10; i++) {
			TrackPanel track = new TrackPanel(i, song.getSongLength(), song.getTrack(0), song.getSynthesizer());
			trackPanels[i] = track;
			trackTabs.addTab("Track " + (i+1), track);
		}
		
		getContentPane().add(trackTabs,BorderLayout.CENTER);
		
		//MENU FOR FILE SAVING/LOADING
		saveItem = new JMenuItem("save");
		loadItem = new JMenuItem("load");
		saveItem.addActionListener(this);
		loadItem.addActionListener(this);
		
		JMenuBar menuBar = new JMenuBar();
		JMenu loadMenu = new JMenu("Load file");
		JMenu saveMenu = new JMenu("Save file");
		saveMenu.add(saveItem);
		loadMenu.add(loadItem);
		menuBar.add(saveMenu);
		menuBar.add(loadMenu);
		setJMenuBar(menuBar);
		
		pack();
	}
	
	/**
	 * This method adds functionality to the slider and spinner GUI components
	 */
	@Override
	public void stateChanged(ChangeEvent e) {
		song.setTempo(tempoSlider.getValue());
		int spinnerValue = (int)durationSpinner.getValue();
		song.setSongLength(spinnerValue);
		for(int i = 0; i < trackPanels.length; i++) {
			trackPanels[i].setSongLength(spinnerValue);
		}
	}
	
	/**
	 * This method adds functionality to the JToggleButtons and MenuItems
	 */
	@Override
	public void actionPerformed(ActionEvent e) {
		if(playButton.isSelected()) {
			song.play();
			playButton.setText("PAUSE");
			return;
		}
		
		if(!playButton.isSelected()) {
			song.stop();
			playButton.setText("PLAY");
		}
		
		if(e.getSource() == saveItem) {
			JFileChooser chooser = new JFileChooser();
			chooser.setFileFilter(new FileNameExtensionFilter("Song files", "song"));
			chooser.showSaveDialog(getContentPane());
			SongFiles.writeFile(chooser.getSelectedFile(), song);
			return;
		}
		
		if(loadItem.isEnabled()) {
			JFileChooser chooser = new JFileChooser();
			chooser.setFileFilter(new FileNameExtensionFilter("Song files", "song"));
			chooser.showOpenDialog(getContentPane());
			SongFiles.readFile(chooser.getSelectedFile(), song);
			repaint();
			return;
		}
		
		if(loopButton.isSelected()) {
			song.enableLoop(true);
			loopButton.setText("DISABLE LOOP");
			return;
		}
		
		if(!loopButton.isSelected()) {
			song.enableLoop(false);
			loopButton.setText("ENABLE LOOP");
			return;
		}
		
	}

}
