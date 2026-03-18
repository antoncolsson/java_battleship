import java.awt.Point;
import java.util.Random;
import java.util.Scanner;

class HumanBoard extends Board{

	private String name = "Human";
	
	// Konstruktren fyller brdet med tomma tiles indexerat som en 2d array.
	HumanBoard(int row, int col) {
		super(row, col);
		setName();
	}
	//Gets input from human
	private String askInput() {
			Scanner input = new Scanner(System.in);
			System.out.println("Enter input: ");
			String location = input.nextLine();
			location = location.toUpperCase();
			return location;
	}
		
	//Converts askInput string to a point.
	protected Point getPoint() {
		while (true) {
			String s = askInput();
			if (s.length() != 2) {
				System.out.println("Invalid input!");
				continue;
			}
			Point p = new Point();
			int col = s.charAt(0) - 65; // Converts the char from char to ASCIi to int. 65 = A
			int row = Character.getNumericValue(s.charAt(1)); // Convert from string to char to int.
			if (verifyInput(row, col, 0, false)) {
				p.setLocation(row, col);
				return p;
			}
			System.out.println("Invalid input!");
		}
	}
	
	//For placing ship for a human player, controls input.
	//Since we need to compare the string (X or H) we have to use askInput instead of getPoint.
	protected void placeShip(int size) {
		while (true) {
			String suggestion = placementSuggestion(size);
			System.out.println(alignment());
			System.out.println("Enter 'X' for random placement.");
			System.out.println("Enter 'H' to toggle placement alignment.");
			System.out.println("Suggested placement: " + suggestion);
			System.out.println("Ship size: " + size);
			String s = askInput();
			if (suggestion.equals("No room left!")) {
				System.out.println("Game will start without a 9th ship for you.");
				break;
			}
			if (s.equals("X")) {
				s = suggestion;
			}
			if (s.length() == 2) {
				int col = s.charAt(0) - 65; // Converts the char from char to ASCIi to int. 65 = A
				int row = Character.getNumericValue(s.charAt(1)); // Convert from string to char to int.
				if (verifyInput(row, col, size, true)) {
					createShip(size, col, row);
					break;
				}
				System.out.println("Invalid input!");
			} else if (s.equals("H")) {
				changeAlignment();
			}
			else System.out.println("Invalid input!");
		}
	}
	
	private String placementSuggestion(int size) {
		String msg;
		int attempt = 0;
		for (int count = 0; count < 10; count++) {
			for (int i = 0; i < 10; i++) { //Randomizes a placement suggestion 10 times and checks if its valid each time.
				int row = random.nextInt(board.length);
				int col = random.nextInt(board[0].length);
				if (verifyInput(row, col, size, true)) {
					msg = (char) (col + 65) + String.valueOf(row);
					return msg;
				}
			}
		}
		while (true) {
			for (int col = 0; col < board[0].length; col++) { // Hr tar den reda p frsta tillgngliga plats. Om den ej hittar s� byter den alignment.
				for (int row = 0; row < board.length; row++) {
					if (verifyInput(row, col, size, true)) {
						msg = (char) (col + 65) + String.valueOf(row);
						return msg;
					}
				}
			}
			attempt++;
			if(attempt==2) { //If we have done two passes (0, 1) then no slots are available.
				return "No room left!";
			}
			changeAlignment(); //Switches alignment if no free spots are found.
			System.out.print("Force switched alignment to " + alignment());
			continue;
		}
	}

	//Styr vertikal elr horisontell placering av skeppen.
	private String alignment() {
		if (getAlignment()) {
			return "Vertical placement. ";
		} else {
			return "Horizontal placement. ";
		}
	}
	
	protected void setName() {
		super.name = this.name;
	}
}