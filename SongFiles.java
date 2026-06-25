package assign12;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * This class contains static methods for the functionality required to save and load .song files for the sound sketcher program.
 * 
 * @version 12/2/2025
 * @author Satchit Bhate
 */
public class SongFiles{
	
	/**
	 * This method writes a file in the .song format based on the inputted song.
	 * 
	 * @param file represents the file being written
	 * @param song represents the song being written
	 */
	public static void writeFile(File file, Song song) {
		FileWriter writer;
		try {
			writer = new FileWriter(file);
		} catch (IOException e) {
			System.out.println("File cannot be written");
			return;
		} catch (NullPointerException e) {
			return;
		}
		
		try{
			writer.write(song.getTempo() + "\n");
			writer.write(song.getSongLength() + "\n");
			for(int i = 0; i < 10; i++) {
				ArrayList<AudioEvent> trackEvents = filterEvents(song.getTrack(i));
				Collections.sort(trackEvents, new ChronologicalOrder());
				writer.write("track" + i + "\n");
				writer.write(i + "\n");
				writer.write(song.getSynthesizer().getInstrument(i) + "\n");
				writer.write(trackEvents.size() + "\n");
				for(int j = 0; j < trackEvents.size(); j++) {
					if(trackEvents.get(j) instanceof NoteEvent) {
						writer.write("note\n");
						writer.write(trackEvents.get(j).getTime() + "\n");
						NoteEvent note = (NoteEvent)trackEvents.get(j);
						writer.write(note.getDuration() + "\n");
						writer.write(note.getPitch() + "\n");
					} else {
						writer.write("volume\n");
						writer.write(trackEvents.get(j).getTime() + "\n");
						VolumeEvent vol = (VolumeEvent)trackEvents.get(j);
						writer.write(vol.getValue() + "\n");
						writer.write(0 + "\n");
					}
				}
			}
			writer.close();
		} catch (IOException e) {
			System.out.println("Error writing file, enter correct file.");
		}
	}
	
	/**
	 * This method reads a file from the system in the .song format, and changes the sound sketcher program accordingly.
	 * 
	 * @param file represents the file being read.
	 * @param song represents the song being read.
	 */
	public static void readFile(File file, Song song){
		Scanner reader;
		try {
			reader = new Scanner(file);
		} catch (IOException e) {
			System.out.println("File cannot be written");
			return;
		} catch (NullPointerException e) {
			return;
		}
		
		try {
			song.setTempo(reader.nextInt());
			song.setSongLength(reader.nextInt());
			for(int i = 0; i < 10; i++) {
				reader.next();
				int trackNumber = reader.nextInt();
				song.getSynthesizer().setInstrument(trackNumber, reader.nextInt());
				int numEvents = reader.nextInt();
				for(int j = 0; j < numEvents; j++) {
					String eventType = reader.next();
					if(eventType.equals("note")) {
						song.addNoteEvent(reader.nextInt(), trackNumber, reader.nextInt(), reader.nextInt());
					} else {
						song.addVolumeEvent(reader.nextInt(), trackNumber, reader.nextInt());
						reader.nextInt();
					}
				}
			}
		} catch(InputMismatchException e) {
			System.out.println("Input Mismatch: File is formatted incorrectly, please recheck the file.");
		} catch(IllegalStateException e) {
			System.out.println("Illegal State: File is formatted incorrectly, please recheck the file.");
		}
		reader.close();
	}
	
	/**
	 * This method takes an arraylist of audio events and filters the list to remove any duplicates in order to successfully write and read files
	 * 
	 * @param events represents the list of audioevents that is being filtered
	 * @return an ArrayList of type AudioEvent containing the inputted events without duplicates.
	 */
	public static ArrayList<AudioEvent> filterEvents(ArrayList<AudioEvent> events) {
		ArrayList<AudioEvent> returnArray = new ArrayList<AudioEvent>();
		HashMap<Integer, ArrayList<AudioEvent>> eventMap = new HashMap<Integer, ArrayList<AudioEvent>>();
		for(AudioEvent event : events) {
			ArrayList<AudioEvent> mapEventList = eventMap.get(event.getTime());
			if(mapEventList == null) {
				ArrayList<AudioEvent> newList = new ArrayList<AudioEvent>();
				newList.add(event);
				eventMap.put(event.getTime(), newList);
				returnArray.add(event);
			}else {
				boolean duplicateFound = false;
				if(event instanceof NoteEvent) {
					NoteEvent other = (NoteEvent)event;
					for(int i = 0; i < mapEventList.size(); i++) {
						if(mapEventList.get(i) instanceof NoteEvent) {
							NoteEvent listEvent = (NoteEvent)mapEventList.get(i);
							if(listEvent.getPitch() == other.getPitch() && listEvent.getTime() == other.getTime()) {
								duplicateFound = true;
								break;
							}
						}
					}
				}else {
					VolumeEvent other = (VolumeEvent)event;
					for(int i = 0; i < mapEventList.size(); i++) {
						if(mapEventList.get(i) instanceof VolumeEvent) {
							VolumeEvent listEvent = (VolumeEvent)mapEventList.get(i);
							if(listEvent.getTime() == other.getTime()) {
								duplicateFound = true;
								break;
							}
						}
					}
				}
				if(!duplicateFound) {
					mapEventList.add(event);
					returnArray.add(event);
				}
			}
		}
		return returnArray;
	}
	
	/**
	 * This class is a Comparator used by the filter events method that compares two AudioEvents by their time. If their time is the same they are
	 * compared by their natural ordering
	 */
	public static class ChronologicalOrder implements Comparator<AudioEvent>{
		/**
		 * This method compares two AudioEvents and returns a positive number if the first has a larger time than the second, a negative number if
		 * the second has a larger time than the first, and an int representing its natural ordering if their times are equal
		 * 
		 * @param o1 represents the first AudioEvent being compared
		 * @param o2 represents the second AudioEvent being compared
		 * @return a pos int if o1 > o2, a neg int if o1 < o2, and an int for their natural ordering if o1 has the same time as o2
		 */
		@Override
		public int compare(AudioEvent o1, AudioEvent o2) {
			if(o1.getTime() == o2.getTime()) {
				return o1.compareTo(o2);
			}
			return o1.getTime() - o2.getTime();
		}
		
	}
}
