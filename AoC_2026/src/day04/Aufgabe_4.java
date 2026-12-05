package day04;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Aufgabe_4 {

	private static Path path = Path.of("src/day04/Task.txt");
	private static List<String> inputList = new ArrayList<>();

	public static void main(String[] args) {
		try (Stream<String> input = Files.lines(path)) {
			inputList = input.collect(Collectors.toList());
			
			// **Disclaimer:**
			// This solution is coded by myself, but I've gotten the theoretical idea 
			// from a friend. 
			// His solutions: <https://github.com/Seefrass/AdventOfCode>
			
			int result1 = 0, result2 = 0;
			
			// Part 1 - Checking every line individually.
			for (String line : inputList) {
				result1 += findMinInstructions(line);
			}
			
			// Part 2 - Joining all input lines into one String.
			String longBarcode = String.join("", inputList);
			result2 = findMinInstructions(longBarcode);
			
			System.out.println("All minimum instructions added up: " + result1);
			System.out.println("Minimum instructions for long barcode: " + result2);

		} catch (IOException e) {
			System.out.println("Error");
		}
	}
	
	/**
	 * Finding the minimum amount of chars to be able to recreate the barcode when repeating.
	 * Using '?' as a placeholder for every letter.
	 * Creating a bucket array (char[]) to find the correct char amount. Comparing the buckets with
	 * their corresponding position in the barcode. Replacing '?' with found letters. Increasing the 
	 * buckets, when current size can't fit.
	 * 
	 * @param barcode - Input barcode with '?'-s.
	 * 
	 * @return Minimum instruction length as <int>
	 */
	private static int findMinInstructions(String barcode) {
		bucket: for (int i = 1; i <= barcode.length(); i++) {
			// Creating bucket array. Starting at length 1.
			char[] buckets = barcode.substring(0, i).toCharArray();
			
			// Comparing current bucket array with actual barcode.
			for (int j = 0; j < barcode.length(); j++) {
				// Skip char, if barcode position is placeholder.
				if (barcode.charAt(j) == '?') continue;
				// Skip char, if current bucket is placeholder + replacing '?' with letter.
				if (buckets[j % buckets.length] == '?') {
					char c = barcode.charAt(j);
					if (c != '?') {
						buckets[j % buckets.length] = c;
					}
					continue;
				}
				// Skip char, if bucket == barcode position.
				if (barcode.charAt(j) == buckets[j % buckets.length]) continue;
				// Skip current bucket length and increase by 1.
				continue bucket;
			}
			
			return buckets.length;
		}
		// Return 1 if input is only repeating '?'
		return 1;
	}
}
