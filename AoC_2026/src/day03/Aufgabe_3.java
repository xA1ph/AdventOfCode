package day03;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Aufgabe_3 {

	private static Path path = Path.of("src/day03/Task.txt");
	private static List<String> inputList = new ArrayList<>();

	public static void main(String[] args) {
		try (Stream<String> input = Files.lines(path)) {
			inputList = input.collect(Collectors.toList());
			
			char[][] forest = create2DArray(inputList);
			
			// Part 1
			System.out.println("Amount of trees in a square: " + countTreeSquares(forest));
			
			// Part 2
			System.out.println("Including rotation: " + countTreeSquaresWithRotation(forest));

		} catch (IOException e) {
			System.out.println("Error");
		}
	}
	
	/**
	 * Returns a 2D char array of the input. The input lines and line lengths must be a square.
	 * 
	 * @param inputList - List of Strings (Input)
	 * 
	 * @return char[][]
	 */
	private static char[][] create2DArray(List<String> inputList) {
		int size = inputList.size();
		char[][] arr = new char[size][size];
		for (int i = 0; i < size; i++) {
			for (int j = 0; j < size; j++) {
				arr[j][i] = inputList.get(i).charAt(j);
			}
		}
		return arr;
	}
	
	/**
	 * Counts the amount of squares (not rotated) created by the trees ('#') in the input.
	 * 
	 * @param forest - char[][] containing the forests map.
	 * 
	 * @return Amount non-rotated squares created by the trees as <int>
	 */
	private static int countTreeSquares(char[][] forest) {
		int amountOfSquares = 0;
		
		for (int row = 0; row < forest.length - 1; row++) {
			for (int column = 0; column < forest.length - 1; column++) {
				// Finding valid starting point.
				if (forest[column][row] == '.') continue;
				
				for (int steps = 1; steps < forest.length - row; steps++) {
					if (column + steps >= forest.length) break;
					
					// Finding valid 2nd point.
					if (forest[column + steps][row] == '.') continue;
					// Calculating and checking 3rd and 4th point.
					if (forest[column + steps][row + steps] == '#') {
						if (forest[column][row + steps] == '#') amountOfSquares++;
					}
				}
			}
		}
		return amountOfSquares;
	}
	
	/**
	 * Counts the amount of squares (including rotated) created by the trees ('#') in the input.
	 * 
	 * @param forest - char[][] containing the forests map.
	 * 
	 * @return Amount rotated and non-rotated squares created by the trees as <int>
	 */
	private static int countTreeSquaresWithRotation(char[][] forest) {
		int amountOfSquares = 0;
		
		for (int row = 0; row < forest.length - 1; row++) {
			for (int column = 0; column < forest.length - 1; column++) {
				// Finding valid starting point.
				if (forest[column][row] == '.') continue;
				
				for (int steps = 1; steps < forest.length - row; steps++) {
					if (column + steps >= forest.length) break;
					
					//Part 2 - checking for ROTATED squares.
					for (int down = 1; down <= column; down++) {
						if (row + down + steps >= forest.length) break;
						// Finding valid 2nd point.
						if (forest[column + steps][row + down] == '.') continue;
						
						// Calculating and checking 3rd and 4th point.
						if (forest[column + steps - down][row + down + steps] == '#') {
							if (forest[column - down][row + steps] == '#') amountOfSquares++;
						}
					}
					
					// Same as Part 1 - checking for NON-rotated squares.
					if (forest[column + steps][row] == '.') continue;
					if (forest[column + steps][row + steps] == '#') {
						if (forest[column][row + steps] == '#') amountOfSquares++;
					}
				}
			}
		}
		return amountOfSquares;
	}
}
