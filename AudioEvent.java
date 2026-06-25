package assign12;

/**
 * This is an abstract parent class for VolumeEvent and NoteEvent which are designed to control the volume and note being played in the program.
 * This class contains variables for time, track number, getters and setters for time and track number, and one abstract execute method. Audio event
 * or its respective subclass objects can be compared with each other.
 * 
 * @author Satchit Bhate -- 1420
 * @version 10/29/2025
 */
public abstract class AudioEvent implements Comparable<AudioEvent>{
	private int time;
	private int trackNumber;
	
	/**
	 * This constructor sets the values of time and trackNumber to the given ints. Cannot be used directly and must be used by subclasses
	 * 
	 * @param time represents the time this event is played.
	 * @param trackNumber represents the track number this event is a part of.
	 * @throws IllegalArgumentException if the time is negative or if the trackNumber is not between 0 and 9 inclusive.
	 */
	public AudioEvent(int time, int trackNumber) {
		if(time < 0 || trackNumber < 0 || trackNumber > 9) {
			throw new IllegalArgumentException();
		}
		this.time = time;
		this.trackNumber = trackNumber;
	}
	
	/**
	 * This method returns the time of this event.
	 * 
	 * @return an int representing the event time.
	 */
	public int getTime() {
		return time;
	}
	
	/**
	 * This method returns the track number of this event.
	 * 
	 * @return an int representing the event track number.
	 */
	public int getTrackNumber() {
		return trackNumber;
	}
	
	/**
	 * This abstract method executes the respective audio event (note event or volume event) from the methods from the SimpleSynthesizer class.
	 * 
	 * @param synth represents a SimpleSynthesizer object that will the audio event will be called on.
	 */
	public abstract void execute(SimpleSynthesizer synth);
}
