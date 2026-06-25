package assign12;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.util.ArrayList;
import java.util.Collections;

import javax.swing.JPanel;

/**
 * A TrackEditor is the interactive GUI component for drawing a sequence of
 * note events or volume changes in a track.
 * 
 * @author CS 1420 course staff and Satchit Bhate
 * @version 11/19/2025
 */
public class TrackEditor extends JPanel implements MouseListener, MouseMotionListener{
	
	public static enum Mode{NOTE, VOLUME, COPY};
	private Mode mode;
	
	private int trackNumber;
	private SimpleSynthesizer synth;
	private ArrayList<AudioEvent> events;     // The AudioEvents for this track
	private ArrayList<NoteEvent> notesToCopy; // Stores notes during a copy operation
	
	private int columns, rows; // The number of columns and rows in the grid
	private boolean drawing;   // Set to true during drawing operations
	private int currentRow, currentColumn; // Used by drawing operations
	private int noteDuration;  // The duration of a note being drawn
	
	// For defining an area of the grid to copy
	private int copyFromRow, copyFromColumn; // Top and left of area
	private int copyToRow, copyToColumn;     // Bottom and right of area
	
	// This pitch range matches a piano. You can change these values if desired.
	private static final int lowestPitch = 21;
	private static final int highestPitch = 108;
	
	/**
	 * Create a new TrackEditor with the default configuration.
	 * 
	 * @param trackNumber assigned to this track in the midi system
	 * @param synthesizer for making sounds
	 * @param sequencer for sequencing note events
	 */
	public TrackEditor(int trackNumber, int songLength, ArrayList<AudioEvent> events, SimpleSynthesizer synth) {
		columns = songLength;
		rows = highestPitch - lowestPitch + 1;
		
		this.trackNumber = trackNumber;
		this.synth = synth;
		this.events = events;
		notesToCopy = new ArrayList<NoteEvent>();
		drawing = false;
		this.mode = Mode.NOTE;
		
		setBackground(Color.WHITE);
		
		 addMouseListener(this);
		 addMouseMotionListener(this);
	}
	
	/**
	 * Removes all events from the track.
	 */
	public void clearTrack() {
		events.clear();
		repaint();
	}
	
	/**
	 * Set the song duration in ticks.
	 * 
	 * @param songLength in ticks
	 */
	public void setSongLength(int songLength) {
		columns = songLength;
		if (columns < 1)
			columns = 1;
		repaint();
	}
	
	/**
	 * Set the editor to the specified mode.
	 * 
	 * @param mode - either Mode.NOTE, Mode.VOLUME, or Mode.COPY
	 */
	public void setMode(Mode mode) {
		this.mode = mode;
		// Set volume back to default in case it was changed in volume mode
		synth.setVolume(trackNumber, 100);
	}
	
	/**
	 * This method is called by the system when a component needs to be painted.
	 * Which can be at one of three times: --when the component first appears --when
	 * the size of the component changes (including resizing by the user) --when
	 * repaint() is called
	 * 
	 * Partially overrides the paintComponent method of JPanel.
	 * 
	 * @param g -- graphics context onto which we can draw
	 */
	public void paintComponent(Graphics g) {
		super.paintComponent(g);
		
		int previousVolume = 100; // the volume begins with value 100 by default
		int previousTime = 0; // the beginning of the song
		g.setColor(new Color(250, 190, 240));
		for(AudioEvent event : events) {
			if(event instanceof VolumeEvent) {
				VolumeEvent volume = (VolumeEvent)event;
				
				g.fillRect(colToPixel(previousTime),rowToPixel(volumeToRow(previousVolume)),colToPixel(volume.getTime()) - colToPixel(previousTime),getHeight() - rowToPixel(volumeToRow(previousVolume)));
				
				previousVolume = volume.getValue();
				previousTime = volume.getTime();
			}
		}
		
		g.fillRect(colToPixel(previousTime),rowToPixel(volumeToRow(previousVolume)),getWidth() - colToPixel(previousTime),getHeight() - rowToPixel(volumeToRow(previousVolume)));
		
		
		
		g.setColor(Color.BLACK);
		for(int row = 0; row < rows; row++) {
			g.drawLine(0, rowToPixel(row), getWidth(),  rowToPixel(row));
			if(row % 12 == 0) {
				g.fillRect(0, rowToPixel(row), getWidth(), 2);
			}
		}
		for(int col = 0; col < columns; col++) {
			g.drawLine(colToPixel(col), 0, colToPixel(col), getHeight());
			if(col % 4 == 0) {
				g.fillRect(colToPixel(col), 0, 2, getHeight());
			}
		}
		
		// Draw preview only if something is currently being drawn by the mouse
		if(drawing) {
			if(mode == Mode.VOLUME) {
				
				g.setColor(new Color(250, 190, 240));
				g.fillRect(colToPixel(currentColumn), rowToPixel(currentRow), colToPixel(1), getHeight() - rowToPixel(currentRow));
			}
			else if(mode == Mode.NOTE && noteDuration > 0){
				
				g.setColor(new Color(99, 175, 237));
				g.fillRect(colToPixel(currentColumn),rowToPixel(currentRow),colToPixel(noteDuration),rowToPixel(currentRow+1) - rowToPixel(currentRow));
			}
			else if(mode == Mode.COPY) {
	
				g.setColor(new Color(75,240,80,100));
				g.fillRect(colToPixel(copyFromColumn),rowToPixel(copyFromRow), colToPixel(copyToColumn) - colToPixel(copyFromColumn), rowToPixel(copyToRow) - rowToPixel(copyFromRow));
			}
		}
		
		// Draw note events
		for(AudioEvent event : events) {
			if(event instanceof NoteEvent) {
				NoteEvent note = (NoteEvent)event;
				
				g.setColor(new Color(99, 175, 237));
				g.fillRect(colToPixel(note.getTime()),rowToPixel(pitchToRow(note.getPitch())),colToPixel(note.getDuration()),rowToPixel(1));
			}
		}
		
	} // end of paintComponent
	
	/**
	 * This method handles the functionality of the track when the mouse is dragged.
	 */
	@Override
	public void mouseDragged(MouseEvent e) {
		
		if(drawing) {
			int row = pixelToRow(e.getY());
			int col = pixelToCol(e.getX());
			if(this.mode == Mode.NOTE) {
				noteDuration = col - currentColumn;
				if(row != currentRow) {
					synth.noteOff(trackNumber, rowToPitch(currentRow));
					synth.noteOn(trackNumber, rowToPitch(row));
				}
				currentRow = row;
			}
			if(this.mode == Mode.VOLUME) {
				if(row != currentRow) {
					synth.setVolume(trackNumber, rowToVolume(row));
					synth.noteOn(trackNumber, 60);
				}
				currentRow = row;
			}
			if(this.mode == Mode.COPY) {
				copyToRow = row;
				copyToColumn = col;
			}
		}
		repaint();
	}
	
	/**
	 * This method handles the functionality of the track when the mouse is clicked.
	 */
	@Override
	public void mouseClicked(MouseEvent e) {
		NoteEvent note2 = new NoteEvent(pixelToCol(e.getX()), trackNumber, 1, rowToPitch(pixelToRow(e.getY())));
		if(e.getButton() != MouseEvent.BUTTON1) {
			if(mode == Mode.NOTE) {
				for(int i = 0; i < events.size(); i++) {
					AudioEvent event = events.get(i);
					if(event instanceof NoteEvent) {
						NoteEvent note = (NoteEvent)event;
						if(note2.compareTo(note) == 0) {
							events.remove(i);
							break;
						}
					}
				}
			}
			if(mode == Mode.VOLUME) {
				
			}
			if(mode == Mode.COPY) {
				int timeOffset = pixelToCol(e.getX()) - copyFromColumn;
				int pitchOffset = rowToPitch(pixelToRow(e.getY())) - rowToPitch(copyFromRow);
				for(int i = 0; i < notesToCopy.size(); i++) {
					NoteEvent note = notesToCopy.get(i);
					events.add(new NoteEvent(note.getTime() + timeOffset, trackNumber, noteDuration, note.getPitch() + pitchOffset));
					Collections.sort(events);
				}
			}
		}
		repaint();
	}
	
	/**
	 * This method handles the functionality of the track when the mouse is pressed.
	 */
	@Override
	public void mousePressed(MouseEvent e) {
		if(e.getButton() == MouseEvent.BUTTON1) {
			drawing = true;
			currentColumn = pixelToCol(e.getX());
			currentRow = pixelToRow(e.getY());
			if(mode == Mode.NOTE) {
				synth.noteOn(trackNumber, rowToPitch(currentRow));
				noteDuration = 1;
			}
			if(mode == Mode.VOLUME) {
				synth.setVolume(trackNumber, rowToVolume(currentRow));
				synth.noteOn(trackNumber, 60);
			}
			if(mode == Mode.COPY) {
				copyFromRow = currentRow;
				copyFromColumn = currentColumn;
				copyToRow = currentRow;
				copyToColumn = currentColumn;
			}
		}
		repaint();
	}
	
	/**
	 * This method handles the functionality of the track when the mouse is released.
	 */
	@Override
	public void mouseReleased(MouseEvent e) {
		if(drawing && e.getButton() == MouseEvent.BUTTON1) {
			if(this.mode == Mode.NOTE) {
				synth.noteOff(trackNumber, rowToPitch(currentRow));
				if(noteDuration > 0) {
					events.add(new NoteEvent(currentColumn, trackNumber, noteDuration, rowToPitch(currentRow)));
					Collections.sort(events);
				}
			}
			if(this.mode == Mode.VOLUME) {
				synth.noteOff(trackNumber, 60);
				events.add(new VolumeEvent(currentColumn, trackNumber, rowToVolume(currentRow)));
				Collections.sort(events);
			}
			if(this.mode == Mode.COPY) {
				copyToRow = pixelToRow(e.getY());
				copyToColumn = pixelToCol(e.getX());
				for(AudioEvent event : events) {
					if(event instanceof NoteEvent) {
						NoteEvent note = (NoteEvent)event;
						if(note.getTime() >= copyFromColumn && note.getTime() <= copyToColumn) {
							if(note.getPitch() <= rowToPitch(copyFromRow) && note.getPitch() >= rowToPitch(copyToRow)) {
								notesToCopy.add(note);
								Collections.sort(notesToCopy);
							}
						}
					}
				}
			}
		}
		drawing = false;
		repaint();
	}
	
	@Override
	public void mouseMoved(MouseEvent e) {
		
	}
	
	@Override
	public void mouseEntered(MouseEvent e) {
		//
		
	}

	@Override
	public void mouseExited(MouseEvent e) {
		//
		
	}
	
	
	

	//////////////////////////////////////////////////////////////////////
	// Private helper methods
	//////////////////////////////////////////////////////////////////////
	
	/**
	 * Convert a row index in the grid to a pitch number.
	 * 
	 * @param rowNumber - to convert
	 * @return pitch corresponding to that row
	 */
	private int rowToPitch(int rowNumber) {
		return highestPitch - rowNumber;
	}
	
	/**
	 * Convert a pitch number to a row index in the grid.
	 * 
	 * @param pitch - to convert
	 * @return row index corresponding to that pitch
	 */
	private int pitchToRow(int pitch) {
		return highestPitch - pitch;
	}
	
	/**
	 *  Convert a row index in the grid to a volume value.
	 *  
	 * @param rowNumber - to convert
	 * @return volume value corresponding to that row
	 */
	private int rowToVolume(int rowNumber) {
		return 127 - rowNumber * 127 / rows;
	}
	
	/**
	 * Convert a volume value to a row index in the grid.
	 * 
	 * @param volume - to convert
	 * @return row index corresponding to that volume
	 */
	private int volumeToRow(int volume) {
		return rows - volume * rows / 127;
	}
	
	/**
	 * Converts a row index to pixel y value of the TOP edge of the row.
	 * 
	 * @param row - index
	 * @return pixel y value of the top edge
	 */
	private int rowToPixel(int row) {
		return row * getHeight() / rows;
	}

	/**
	 * Converts a column index to pixel x value of the LEFT edge of the column.
	 * 
	 * @param col - column index
	 * @return pixel x value of the left side
	 */
	private int colToPixel(int col) {
		return col * getWidth() / columns;
	}

	/**
	 * Converts a pixel y value to a row index.
	 * 
	 * @param pixelY - pixel y value
	 * @return index of row containing that pixel
	 */
	private int pixelToRow(int pixelY) {
		return rows * pixelY / getHeight();
	}

	/**
	 * Converts a pixel x value to a column index.
	 * 
	 * @param pixelX - pixel x value
	 * @return index of column containing that pixel
	 */
	private int pixelToCol(int pixelX) {
		return columns * pixelX / getWidth();
	}

	// Required by a serializable class (ignore for now)
	private static final long serialVersionUID = 1L;

	
}
