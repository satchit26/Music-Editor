package assign12;

/**
 * This class is a subclass of AudioEvent. This class details the note that will be played. The note event has properties of duration and pitch, 
 * getter methods for duration and pitch, methods to play and turn off the note, and compareTo and toString methods.
 * 
 * @author Satchit Bhate -- CS 1420
 * @version 10/29/2025
 */
public class NoteEvent extends AudioEvent {
	private int duration;
	private int pitch;
	
	/**
	 * This constructor creates a NoteEvent object that contains a respective time, track number, duration and pitch according to the ints given.
	 * 
	 * @param time represents the time this note is played
	 * @param trackNumber represents the track number this note is part of
	 * @param duration represents how long this note is played
	 * @param pitch represents the pitch of this note
	 * @throws IllegalArgumentException if duration is negative or if the pitch is not between 0 and 127 inclusive
	 */
	public NoteEvent(int time, int trackNumber, int duration, int pitch) {
		super(time,trackNumber);
		if(duration < 0 || pitch < 0 || pitch > 127) {
			throw new IllegalArgumentException();
		}
		this.duration = duration;
		this.pitch = pitch;
	}
	
	/**
	 * This method returns the duration of the note.
	 * 
	 * @return an int representing the duration.
	 */
	public int getDuration() {
		return duration;
	}
	
	/**
	 * This method returns the pitch of the note.
	 * 
	 * @return an int representing the pitch.
	 */
	public int getPitch() {
		return pitch;
	}
	
	/**
	 * This method stops playing the note event.
	 * 
	 * @param synth represents a SimpleSynthesizer object that note is called on.
	 */
	public void complete(SimpleSynthesizer synth) {
		synth.noteOff(getTrackNumber(), pitch);
	}
	
	/**
	 * This method plays the note event.
	 * 
	 * @param synth represents a SimpleSynthesizer object that note is called on.
	 */
	public void execute(SimpleSynthesizer synth) {
		synth.noteOn(getTrackNumber(), pitch);
	}
	
	/**
	 * This method returns the information of the note event in the form of a String with the format Note[time, trackNumber, duration, pitch].
	 * 
	 * @return a String representation of the note event.
	 */
	public String toString() {
		return "Note[" + getTime() + ", " + getTrackNumber() + ", " + duration + ", " + pitch + "]";
	}
	
	/**
	 * This method compares this note event to a different AudioEvent object (Either note or volume event). Returns an int representation of comparsion.
	 * 
	 * @return a positive int if this event comes after the other event, a negative int if this event comes before the other event, and 0 if they
	 * are equal. Audio events are ordered by type (Note comes before volume) and if both objects are Note Events they are ordered by pitch.
	 */
	public int compareTo(AudioEvent other) {
		if(other instanceof NoteEvent) {
			NoteEvent otherNote = (NoteEvent)other;
			return otherNote.pitch - this.pitch;
		}
		return -1;
	}
}
