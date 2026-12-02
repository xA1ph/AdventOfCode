package day02;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class Aufgabe_2 {

	private static Path path = Path.of("src/day02/Task.txt");
	private static List<String> inputList = new ArrayList<>();

	public static void main(String[] args) {
		try (Stream<String> input = Files.lines(path)) {
			inputList = input.collect(Collectors.toList());
			
			Map<Character, Integer> distances = mapDistances();
			
			// Part 1
			char[] destWaypoints =  inputList.get(0).toCharArray();
			System.out.println("Needed steps for given program: " + solve(destWaypoints, distances));
			
			// Part 2
			destWaypoints = rearrangeInput(destWaypoints);
			System.out.println("Furthest steps for given program: " + solve(destWaypoints, distances));

		} catch (IOException e) {
			System.out.println("Error");
		}
	}
	
	/**
	 * Solves the actual task. Adds up all steps needed to complete the input program.
	 * 
	 * @param destWaypoints - Input program as <char[]>
	 * @param distances - Map of distances used for counting the steps (See mapDistances()).
	 * 
	 * @return Sum of all needed steps as <int>
	 */
	private static int solve(char[] destWaypoints, Map<Character, Integer> distances) {
		int result = 0;
		
		for (int i = 0; i < destWaypoints.length; i++) {
			char start = i == 0 ? 'r' : destWaypoints[i - 1];
			char dest = destWaypoints[i];
			
			result += countSteps(distances, start, dest);
		}
		return result;
	}
	
	/**
	 * Maps the distance of all different waypoints from point 'r' (Depending on index in list).
	 * Also includes a new waypoint 'n' with distance 0.
	 * {'n' : 0, 'o' : 1, 'y' : 2, 'g' : 3, 'b' : 4, 'v' : 5, 'r' : 6}
	 * 
	 * @return Map with waypoints as key and distance from 'r' as value.
	 */
	private static Map<Character, Integer> mapDistances() {
		List<Character> order = List.of('n', 'o', 'y', 'g', 'b', 'v', 'r');
		return order.stream().collect(Collectors.toMap((c) -> c, order::indexOf));
	}
	
	/**
	 * Counts the steps needed to reach the next destination waypoint from the start waypoint
	 * using the map of distances.
	 * 
	 * @param distances - Map of distances from point 'r'. See mapDistances()
	 * @param start - Starting waypoint.
	 * @param destination - Destination waypoint (next waypoint with same name).
	 * 
	 * @return Steps needed to reach destination as <int> 
	 */
	private static int countSteps(Map<Character, Integer> distances, char start, char destination) {
		if (start == destination) return 6;
		
		char startKey = (start == 'r') ? 'n' : start;
		
		int destSteps = distances.get(destination), startSteps = distances.get(startKey);
		int neededSteps = destSteps >= startSteps ? destSteps - startSteps : 6 - (startSteps - destSteps);
		
		return neededSteps;
	}
	
	/**
	 * Rearranges the first input for part 2. Counts the occurrences of every waypoint in a map.
	 * Uses the occurrences to create a new input array, in which all repeating waypoints
	 * are ordered next to eachother.
	 * 
	 * @param input - char[] containing the first input
	 * 
	 * @return new input ordered by repeating waypoints as <char[]> 
	 */
	private static char[] rearrangeInput(char[] input) {
		Map<Character, Long> occurrences = IntStream.range(0, input.length).mapToObj(i -> input[i])
				.collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
		
		Character[] order = {'r', 'v', 'b', 'g', 'y', 'o'};
		String rearranged = "";
		for (Character c : order) {
			Long amount = occurrences.get(c);
			if (!occurrences.containsKey(c)) continue;
			
			for (int i = 0; i < amount; i++ ) {
				rearranged += c;
			}
		}
		
		return rearranged.toCharArray();
	}
}
