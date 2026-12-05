package day05;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Aufgabe_5 {

	private final static Path path = Path.of("src/day05/Task.txt");
	private static List<String> inputList = new ArrayList<>();

	public static void main(String[] args) {
		try (Stream<String> input = Files.lines(path)) {
			inputList = input.collect(Collectors.toList());
			
			// Part 1 - Sum of all possible combinations with 3 presses.
			int result1 = tryCombinations().stream().mapToInt(Integer::valueOf).sum();
			System.out.println("Sum of all numbers with 3 presses: " + result1);
			
			// Part 2 - Sum of all possible combinations with max. 4 digits.
			long result2 = pressesMax4Digits().stream().mapToLong(Long::valueOf).sum();
			System.out.println("Sum of all numbers with endless presses: " + result2);

		} catch (IOException e) {
			System.out.println("Error");
		}
	}
	
	/**
	 * My solution for part 1. Trying every possible combination with 3 presses.
	 * Uses 3 loops to represent 3 presses. Skips all values, that won't lead to a new result.
	 * 
	 * @return All possible results in a <Set>.
	 */
	private static Set<String> tryCombinations() {
		Set<String> possibleOutcomes = new HashSet<>();
		
		String[] splitInput = inputList.get(0).split(" ");
		for (String op1 : splitInput) {
			String x1 = decideOperation("0", op1);
			if (x1.equals("0")) continue;
			possibleOutcomes.add(x1);
			for (String op2 : splitInput) {
				String x2 = decideOperation(x1, op2);
				if (x2.equals(x1)) continue;
				possibleOutcomes.add(x2);
				for (String op3 : splitInput) {
					String x3 = decideOperation(x2, op3);
					if (x3.equals(x2)) continue;
					possibleOutcomes.add(x3);
				}
			}
		}
		
		return possibleOutcomes;
	}
	
	/**
	 * My solution for part 2. Loops over all operations and puts new values
	 * into a todo set for later usage.
	 * I had a very similar approach, but the idea of the todo set comes from a friend:
	 * His solutions: <https://github.com/Seefrass/AdventOfCode>
	 * 
	 * @return All possible results in a <Set>.
	 */
	private static Set<String> pressesMax4Digits() {
		Set<String> done = new HashSet<>(); // contains final results
		Set<String> todo = new HashSet<>(); // contains values for later usage
		todo.add("0"); // start with 0
		String[] splitInput = inputList.get(0).split(" ");
		
		while(!todo.isEmpty()) {
			Optional<String> curr = todo.stream().findFirst();
			for (String op : splitInput) {
				final String res = decideOperation(curr.get(), op);
				if (res.equals("0")) continue;
				if (is4Digits(res)) {
					// add newly obtained values to the todo set.
					if (done.add(res)) todo.add(res);
				} else continue;
			}
			// remove finished values from todo.
			todo.remove(curr.get());
		}
		return done;
	}
	
	/**
	 * Checks if the value in the given String is at most 4 digits long.
	 * 
	 * @param displayed - currently displayed value.
	 * 
	 * @return new displayed value as <String>.
	 */
	private static boolean is4Digits(String display) {
		return display.length() <= 4;
	}
	
	/**
	 * Decides which of the operations (see below) should be used according the the
	 * String in the input.
	 * 
	 * @param displayed - currently displayed value.
	 * @param op - String containing the needed operation.
	 * 
	 * @return new displayed value as <String>.
	 */
	private static String decideOperation(String displayed, String op) {
		if (op.matches("\\[\\d+\\]")) return append(displayed, op);
		else if (op.matches("\\[\\*\\d+\\]")) return multiply(displayed, op);
		else if (op.matches("\\[/\\d+\\]")) return divide(displayed, op);
		else if (op.matches("\\[\\d+->\\d+\\]")) return replace(displayed, op);
		else if (op.matches("\\[oct\\]")) return oct(displayed);
		else return backspace(displayed);
	}
	
	/**
	 * Appends the number of the operation to the displayed value.
	 * Only returns the number of the operation, if a 0 is currently displayed.
	 * 
	 * @param displayed - currently displayed value.
	 * @param op - operation containing the number to append.
	 * 
	 * @return new displayed value as <String>.
	 */
	private static String append(String displayed, String op) {
		if (displayed.equals("0")) return op.substring(1, op.length() - 1);
		return displayed + op.substring(1, op.length() - 1);
	}
	
	/**
	 * Multiplies the displayed value by the number of the operation.
	 * 
	 * @param displayed - currently displayed value.
	 * @param op - operation containing the number to multiply.
	 * 
	 * @return new displayed value as <String>. 
	 */
	private static String multiply(String displayed, String op) {
		int multiplier = Integer.valueOf(op.substring(2, op.length() - 1));
		int result = Integer.valueOf(displayed) * multiplier;
		return "" + result;
	}
	
	/**
	 * Divides the displayed value by the number of the operation.
	 * 
	 * @param displayed - currently displayed value.
	 * @param op - operation containing the number to divide.
	 * 
	 * @return new displayed value as <String>. 
	 */
	private static String divide(String displayed, String op) {
		int divisor = Integer.valueOf(op.substring(2, op.length() - 1));
		int result = Integer.valueOf(displayed) / divisor;
		return "" + result;
	}
	
	/**
	 * Replaces all occurrences of the left value in the operation (is displayed)
	 * with the right value in the operation.
	 * 
	 * @param displayed - currently displayed value.
	 * @param op - operation containing the replacement.
	 * 
	 * @return new displayed value as <String>. 
	 */
	private static String replace(String displayed, String op) {
		String target = op.substring(1, op.indexOf("-"));
		String replacement = op.substring(op.indexOf(">") + 1, op.length() - 1);
		return displayed.replace(target, replacement);
	}
	
	/**
	 * Returns the octal representation of the currently displayed value.
	 * 
	 * @param displayed - currently displayed value.
	 * 
	 * @return new displayed value as <String>. 
	 */
	private static String oct(String displayed) {
		int value = Integer.valueOf(displayed);
		return Integer.toOctalString(value);
	}
	
	/**
	 * Removes the last digit of the currently displayed value.
	 * 
	 * @param displayed - currently displayed value.
	 * 
	 * @return new displayed value as <String>. 
	 */
	private static String backspace(String displayed) {
		if (displayed.length() == 1) return "0"; 
		return displayed.substring(0, displayed.length() - 1);
	}
}
