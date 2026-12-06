package day06;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Aufgabe_1 {

	private static Path path = Path.of("src/day06/Task.txt");
	private static List<String> inputList = new ArrayList<>();

	public static void main(String[] args) {
		try (Stream<String> input = Files.lines(path)) {
			inputList = input.collect(Collectors.toList());
			
			Map<Integer, Set<Integer>> mappedConnections = mapConnections();
			
			// Part 1
			int result1 = findIDInMiddle(mappedConnections);
			System.out.println("ID in the middle of the grid: " + result1);
			

		} catch (IOException e) {
			System.out.println("Error");
		}
	}
	
	/**
	 * Moves diagonally from a corner to the middle point and returns the id there.
	 * 
	 * @param mappedConnections
	 * 
	 * @return id in the middle as <int>
	 */
	private static int findIDInMiddle(Map<Integer, Set<Integer>> mappedConnections) {
		int middleIndex = getMiddleIndex(mappedConnections);
		int currID = getCornerID(mappedConnections);
		int nextID1 = 0, nextID2 = 0;
		
		for (int i = 1; i <= middleIndex; i++) {
			List<Integer> connections = new ArrayList<>(mappedConnections.get(currID));
			connections.removeAll(List.of(nextID1, nextID2));
			nextID1 = connections.get(0);
			nextID2 = connections.get(1);
			for (Integer next : mappedConnections.get(nextID1)) {
				if (mappedConnections.get(nextID2).contains(next) && next != currID) {
					currID = next;
					break;
				}
			}
		}
		return currID;
	}
	
	/**
	 * Builds a map containing all existing light ids and their corresponding connections.
	 * 
	 * @return Map with all connections.
	 */
	private static Map<Integer, Set<Integer>> mapConnections() {
		Map<Integer, Set<Integer>> mappedConnections = new HashMap<>();
		
		for (String line : inputList) {
			String[] split = line.split("-");
			int baseID = Integer.valueOf(split[0]);
			// List of all connected ids in input.
			List<Integer> conIds = Arrays.stream(split[1].split(","))
					.map(Integer::valueOf).collect(Collectors.toList());
			// adds a new HashSet if key (baseID) doesn't exist, otherwise appends values to HashSet.
			mappedConnections.compute(baseID, 
					(k, v) -> (v == null) ? new HashSet<Integer>(conIds) : appendSet(v, conIds));
			// adds the baseID to all connected lights as connection.
			for (Integer id : conIds) {
				if (mappedConnections.containsKey(id)) {
					mappedConnections.get(id).add(baseID);
				} else {
					mappedConnections.put(id, new HashSet<>());
					mappedConnections.get(id).add(baseID);
				}
			}
		}
		return mappedConnections;
	}
	
	/**
	 * Helper method, because I wanted to use the map.compute() method (see mapConnections() ) :')
	 * Adds the given list to the given set.
	 * 
	 * @param set
	 * @param add - list to add.
	 * 
	 * @return <Set> with all items of list added.
	 */
	private static Set<Integer> appendSet(Set<Integer> set, List<Integer> add){
		set.addAll(add);
		return set;
	}
	
	/**
	 * Returns the theoretical array index of the middle (half length).
	 * 
	 * @param mappedConnections
	 * 
	 * @return Index of middle as <int>
	 */
	private static int getMiddleIndex(Map<Integer, Set<Integer>> mappedConnections) {
		int length = (int) Math.sqrt(mappedConnections.size());
		return length / 2;
	}
	
	/**
	 * Returns the ID of the first corner light in the map of all light connections.
	 * 
	 * @param mappedConnections
	 * 
	 * @return ID of first corner light as <int>
	 */
	private static int getCornerID(Map<Integer, Set<Integer>> mappedConnections) {
		for (Integer i : mappedConnections.keySet()) {
			if (mappedConnections.get(i).size() == 2) return i;
		}
		return 0;
	}
}
