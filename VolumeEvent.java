package assign12;

/**
 * This class is a subclass of AudioEvent. This class details the volume that will be played. The volume event has properties of value, 
 * a getter method for value, a method to set the volume , and compareTo and toString methods.
 * 
 * @author Satchit Bhate -- CS 1420
 * @version 10/29/2025
 */
public class VolumeEvent extends AudioEvent {
	private int value;
	
	/**
	 * This constructor creates a VolumeEvent object that contains a respective time, track number and value according to the ints given.
	 * 
	 * @param time represents the time this note is played
	 * @param trackNumber represents the track number this note is part of
	 * @param value represents the value of the volume.
	 * @throws IllegalArgumentException if value is not between 0 and 127 inclusive
	 */
	public VolumeEvent(int time, int trackNumber, int value) {
		super(time, trackNumber);
		if(value < 0 || value > 127) {
			throw new IllegalArgumentException();
		}
		this.value = value;
	}
	
	/**
	 * This method returns the value of this Volume event.
	 * 
	 * @return an int representing the value of this Volume event
	 */
	public int getValue() {
		return value;
	}
	
	/**
	 * This method sets the volume of the given SimpleSynthesizer object to value.
	 */
	public void execute(SimpleSynthesizer synth) {
		synth.setVolume(getTrackNumber(), value);
	}
	
	/**
	 * This method returns the String representation of this volume event in the format Volume[time, trackNumber, value].
	 * 
	 * @returns a String representing this VolumeEvent
	 */
	public String toString() {
		return "Volume[" + getTime() + ", " + getTrackNumber() + ", " + value + "]";
	}
	
	/**
	 * This method compares this volume event to a different AudioEvent object (Either note or volume event). Returns an int representation of comparison.
	 * 
	 * @return a positive int if this event comes after the other event, a negative int if this event comes before the other event, and 0 if they
	 * are equal. Audio events are ordered by type (Note comes before volume) and if both objects are Volume Events they are ordered by time.
	 */
	public int compareTo(AudioEvent other) {
		if(other instanceof VolumeEvent) {
			VolumeEvent otherEvent = (VolumeEvent)other;
			return getTime() - otherEvent.getTime();
		}
		return 1;
	}
}
