package day03;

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

public class Aufgabe_3 {

	private static Path path = Path.of("src/day03/Task.txt");
	private static List<String> inputList = new ArrayList<>();

	public static void main(String[] args) {
		try (Stream<String> input = Files.lines(path)) {
			inputList = input.collect(Collectors.toList());
			
			Character[][] forest = create2DArray(inputList);
			
			// Part 1
			System.out.println("Amount of trees in a square: " + countTreeSquares(forest));

		} catch (IOException e) {
			System.out.println("Error");
		}
	}
	
	private static Character[][] create2DArray(List<String> inputList) {
		Character[][] arr = new Character[inputList.size()][inputList.size()];
		
		for (int i = 0; i < inputList.size(); i++) {
			String line = inputList.get(i);
			char[] symbols = line.toCharArray();
			for (int j = 0; j < line.length(); j++) {
				arr[j][i] = symbols[j];
			}
		}
		
		return arr;
	}
	
	private static int countTreeSquares(Character[][] forest) {
		int amountOfSquares = 0;
		
		for (int row = 0; row < forest.length - 1; row++) {
			for (int column = 0; column < forest.length - 1; column++) {
				if (forest[column][row] == '.') continue;
				
				int start = column;
				for (int steps = 0; steps < forest.length - row; steps++) {
					if (start + steps >= forest.length) break;
					if (forest[start + steps][row] == '.') continue;
					
					if (steps == 0) continue;
					
					if (forest[start + steps][row + steps] == '#') {
						if (forest[start][row + steps] == '#') {
							amountOfSquares++;
						}
					}
				}
			}
		}
		
		return amountOfSquares;
	}
}
