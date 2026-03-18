import java.awt.Point;
import java.util.Random;

public class BotBoard extends Board{

	private String name = "Bot";

	BotBoard(int row, int col) {
		super(row, col);
		setName();
	}
	//Randomizes ship placement.
	protected void placeShip(int size) {
		int alignmentChoice = random.nextInt(2);
		if (alignmentChoice == 1) changeAlignment();
		boolean flag = true;
		for (int i = 0; i < 10; i++) { //10 random points, checks if theyre valid, if so create ship.
			Point p = getPoint();
			int col = (int) p.getX();
			int row = (int) p.getY();
			if (verifyInput(row, col, size, true)) {
				createShip(size, col, row);
				flag = false;
				break;
			}
		}
		while (flag) { //Gets first available ship position.
			first:
			for (int col = 0; col < board[0].length; col++) { //Get first available tile to place ship.
				for (int row = 0; row < board.length; row++) {
					if (verifyInput(row, col, size, true)) {
						createShip(size, col, row);
						flag = false;
						break first;
					}
				}
			}
			changeAlignment();//Toggle alignment if no free place found.
			continue;
		}
	}
	

	//Gets a point at random.
	protected Point getPoint() {
		while (true) {
			Point p = new Point();
			int col = random.nextInt(board[0].length);
			int row = random.nextInt(board.length);
			p.setLocation(row, col);
			return p;
		}
	} 
	
	protected void setName() {
		super.name = this.name;
	}

}
	

