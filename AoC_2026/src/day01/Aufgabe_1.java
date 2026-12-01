package day01;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Aufgabe_1 {

	private static Path path = Path.of("src/day01/Task01.txt");
	private static List<String> inputList = new ArrayList<>();

	public static void main(String[] args) {
		try (Stream<String> input = Files.lines(path)) {
			inputList = input.collect(Collectors.toList());
			
			// Counting all id occurrences in a map. Map<id, amount>
			Map<String, Long> ids = inputList.stream()
					.collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
			
			int result1 = 1, result2 = 1;
			
			for (int i = 0; i < 3; i++) {
				// Getting the key of the id with most occurrences in the map.
				String max = ids.entrySet().stream()
						  .max(Map.Entry.comparingByValue()).get().getKey();
				
				// Getting the key of the id with least occurrences in the map.
				String min = ids.entrySet().stream()
						  .min(Map.Entry.comparingByValue()).get().getKey();
				
				result1 *= Integer.valueOf(max);
				result2 *= Integer.valueOf(min);
				ids.remove(max);
				ids.remove(min);
			}
			
			System.out.println("3 most occurring ids: " + result1);
			System.out.println("3 least occurring ids: " + result2);

		} catch (IOException e) {
			System.out.println("Error");
		}
	}
}
