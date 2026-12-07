package day07;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Aufgabe_7 {

	private static Path path = Path.of("src/day07/Task.txt");
	private static List<String> inputList = new ArrayList<>();
	
	private static Map<String, String> points = new HashMap<>();
	private static Set<String> done = new HashSet<>();

	public static void main(String[] args) {
		try (Stream<String> input = Files.lines(path)) {
			inputList = input.collect(Collectors.toList());
			
			mapInput();
			//repairMap(); // This does not work for part 2 :')
			
			// Part 1
			String result1 = findPoint("SHOVEL");
			System.out.println("Coordinates of SHOVEL: " + result1);
			
			// Part 2
			//String result2 = findPoint2("X");
			//System.out.println("Coordinates of X: " + result2);

		} catch (IOException e) {
			System.out.println("Error");
		}
	}
	
	private static void mapInput() {
		for (String line : inputList) {
			String[] input = line.split(" is ");
			input[1] = input[1].replace("at ", "");
			if (points.containsKey(input[0])) {
				points.putIfAbsent(input[0] + 2, input[1]);
			}
			points.putIfAbsent(input[0], input[1]);
		}
		//System.out.println(points);
	}
	
	private static void repairMap() {
		boolean repeat = true;
		while (repeat) {
			for (String name : points.keySet()) {
				String currDesc = points.get(name);
				if (currDesc.matches("^\\d+,\\d+$")) continue;
				
				if (currDesc.contains("from")) {
					String[] values = currDesc.split(" from ");
					if (points.containsKey(values[1])) continue;
					else {
						points.remove(name);
						break;
					}
				}
				
				if (currDesc.contains("between")) {
					currDesc = currDesc.replace("between ", "");
					String[] values = currDesc.split(" and ");
					if (!points.containsKey(values[0])) {
						points.remove(name);
						break;
					}
					if (!points.containsKey(values[1])) {
						points.remove(name);
						break;
					}
				}
			}
			repeat = false;
		}
		System.out.println(points);
	}
	
	private static String findPoint(String name) {
		String currDesc = points.get(name);
		if (currDesc.matches("^\\d+,\\d+$")) return currDesc;
		
		if (currDesc.contains("from")) {
			String[] values = currDesc.split(" from ");
			String point = findPoint(values[1]);
			String[] p1 = point.split(","), p2 = values[0].split(",");
			int x1 = Integer.valueOf(p1[0]), y1 = Integer.valueOf(p1[1]);
			int x2 = Integer.valueOf(p2[0]), y2 = Integer.valueOf(p2[1]);
			
			String coord = (x1 + x2) + "," + (y1 + y2);
			points.put(name, coord);
			return coord;
		}
		
		if (currDesc.contains("between")) {
			currDesc = currDesc.replace("between ", "");
			String[] names = currDesc.split(" and ");
			String[] p1 = findPoint(names[0]).split(",");
			String[] p2 = findPoint(names[1]).split(",");
			int x1 = Integer.valueOf(p1[0]), y1 = Integer.valueOf(p1[1]);
			int x2 = Integer.valueOf(p2[0]), y2 = Integer.valueOf(p2[1]);
			
			int xp = mid(x1, x2), yp = mid(y1, y2);
			String coord = xp + "," + yp;
			points.put(name, coord);
			return coord;
		}
		
		return "";
	}
	
	private static String findPoint2(String name) {
		String currDesc = points.get(name);
		if (currDesc == null) return "";
		if (currDesc.matches("^\\d+,\\d+$")) return currDesc;
		
		for (int i = 1; i <= 3; i++) {
			name.replace("2", "");
			if (i == 2) {
				if (points.containsKey(name + 2)) currDesc = points.get(name + 2);
				else continue;
			}
			if (i == 3) {
				String newName = findAlternative(name);
				if (!newName.isEmpty()) {
					done.add(name);
					name = newName;
					i = 0;
					continue;
				}
				if (points.containsKey(name + 2)) {
					newName = findAlternative(name + 2);
					if (!newName.isEmpty()) {
						done.add(name);
						name = newName;
						i = 0;
						continue;
					}
				}
			}
			
			if (currDesc.contains("from")) {
				String[] values = currDesc.split(" from ");
				String point = findPoint2(values[1]);
				if (point.isEmpty()) continue;
				String[] p1 = point.split(","), p2 = values[0].split(",");
				int x1 = Integer.valueOf(p1[0]), y1 = Integer.valueOf(p1[1]);
				int x2 = Integer.valueOf(p2[0]), y2 = Integer.valueOf(p2[1]);
				
				String coord = (x1 + x2) + "," + (y1 + y2);
				points.put(name, coord);
				return coord;
			}
			
			if (currDesc.contains("between")) {
				currDesc = currDesc.replace("between ", "");
				String[] names = currDesc.split(" and ");
				
				String point1 = findPoint2(names[0]);
				if (point1.isEmpty()) continue;
				String point2 = findPoint2(names[1]);
				if (point2.isEmpty()) continue;
				
				String[] p1 = point1.split(",");
				String[] p2 = point2.split(",");
				int x1 = Integer.valueOf(p1[0]), y1 = Integer.valueOf(p1[1]);
				int x2 = Integer.valueOf(p2[0]), y2 = Integer.valueOf(p2[1]);
				
				int xp = mid(x1, x2), yp = mid(y1, y2);
				String coord = xp + "," + yp;
				points.put(name, coord);
				return coord;
			}
		}
		
		return "";
	}
	
	private static String findAlternative(String name) {
		String currDesc = points.get(name);
		System.out.println(name + ": " + currDesc);
		for (String n : points.keySet()) {
			if (n.equals(name)) continue;
			if (done.contains(n)) continue;
			String altDesc = points.get(n);
			if (currDesc.contains("from") && altDesc.contains("from")) {
				if (currDesc.equals(altDesc)) return n;
				continue;
			}
			else if (currDesc.contains("between") && altDesc.contains("between")) {
				if (currDesc.equals(altDesc)) return n;
				
				String usedDesc = currDesc.replace("between ", "");
				String[] names = usedDesc.split(" and ");
				altDesc = altDesc.replace("between ", "");
				String[] names2 = altDesc.split(" and ");
				System.out.println(name + ": " + names[0] + " " + names[1]);
				System.out.println(n + ": " + names2[0] + " " + names2[1]);
				if (names[0].equals(names2[1]) && names[1].equals(names2[0])) {
					return n;
				}
				continue;
			} else {
				continue;
			}
		}
		return "";
	}
	
	private static int mid(int x, int y) {
		return x/2 + y/2 + (x%2 + y%2)/2;
	}
	
}
