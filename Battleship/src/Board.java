import java.awt.Point;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

abstract public class Board {

	private boolean vertical = false;
	private int shipCount = 0;
	private int hpStart = 0;
	private int hpLeft = 0;
	private int shots = 0;
	private int hits = 0;
	private int seconds = 0;
	private int minutes = 0;
	protected Tile[][] board;
	protected String name;
	Random random = new Random();  
	private Timer timer;
	
	public Board(int row, int col) {
		board = new Tile[row][col];
		for (int x = 0; x < row; x++) {
			for (int y = 0; y < col; y++) {
				board[x][y] = new Tile(null);
			}
		}
	}
	
	//Our timer, a new one needs to be created everytime it is called since stopTimer() and cancel "deletes" the object timer.
	public void startTimer() {
		timer = new Timer();
		timer.schedule(new TimerTask() {
			public void run() {
				seconds++;
				if (seconds==60) {
					minutes++;
					seconds=0;
				}
			}
		}, 1000, 1000);
	}
	
	public void stopTimer() {
		timer.cancel();
	}
	
	public String toString() {
		String str = name + "'s board \n \n";
		str += "   |";
		for (int i = 0; i < board.length; i++) {
			str += "  " + String.valueOf(i);
		}
		str += "\n---+------------------------------\n";
		for (int y = 0; y < board.length; y++) {
			str += " " + (char) (y + 65) + " |";
			for (int x = 0; x < board[y].length; x++) {
				str += "  " + board[y][x];
			}
			str += "\n";
		}
		return str;
	}
	
	//Creates ship at given coordinates and increments one coordinate depending on vertical boolean.
	protected void createShip(int size, int y, int x) {
		Ship ship = new Ship(size, y, x);
		shipCount++;
		hpStart += size;
		if (vertical) {
			for (int i = 0; i < ship.getSize(); i++) {
				board[y][x].addShip(ship);
				y++;
			}
		} else {
			for (int i = 0; i < ship.getSize(); i++) {
				board[y][x].addShip(ship);
				x++;
			}
		}
	}
	
	//Used to make sure that inputs are valid.
	protected boolean verifyInput(int row, int col, int size, boolean placingShip) {
		if (col < 0 || col >= board[0].length || row < 0 || row >= board.length) {
			return false;
		}

		if (placingShip) { //If ships are being placed.
			int colLimit = col + 1; //Defaults to horizontal placement.
			int rowLimit = row + size;
			if (vertical) { // Vertical placement.
				if (col + size > board[0].length) {
					return false;
				}
				colLimit = col + size;
				rowLimit = row + 1;
			}

			else { // Horisontell placering
				if (row + size > board.length) {
					return false;
				}
			}
			for (int colStart = col - 1; colStart <= colLimit; colStart++) { //Checks all surrounding tiles for a ship.
				for (int rowStart = row - 1; rowStart <= rowLimit; rowStart++) {
					if (verifyInput(colStart, rowStart, 0, false)) {
						if (board[colStart][rowStart].isOccupied()) {
							return false;
						}
					}
				}
			}
		}
		return true;
	}
	//Hides all tiles after ship placement is completed which controls toString in tile.
	protected void firePhase() {
		hpLeft = hpStart;
		for (int x = 0; x < board.length; x++) {
			for (int y = 0; y < board[0].length; y++) {
				board[x][y].hide();
				board[x][y].firePhase();
			}
		}
	}
	//Switch case mixed with a for-loop in main to konkatinera(?) a string to return.
	public String stats(int choice) {
		float result;
		String str = "";
		switch (choice) {
		case 0: //Name
			return getName();
		case 1: // Hit rate
			str += "Hit Percentage: ";
			if (shots == 0) return str += "0 %";
			result = ((float)(hits) / (float)(shots)) * 100;
			return str += String.format("%.02f", result) + " %";
		case 2: //totalHP
			str += "Total HP: ";
			if (hpStart == 0) return str += "0 %";
			result = ((float)(hpLeft) / (float)(hpStart)) * 100;
			return str += String.format("%.02f", result) + " %";

		case 3: //shipsLeft
			str += "Ships Left: ";
			return str += Integer.toString(shipCount);
		case 4: //Time
			str += "Time: ";
			return str+= minutes + "." + seconds + " mins";
		}
		return "Sometin went wrong";
	}
	//Receives String from Tile and returns it to board.
	protected String shot(int row, int col) {
		String msg;
		msg = board[row][col].hit();
		if (msg.equals("Sunk!")) {
			shipCount--;
			hpLeft--;
			return msg;
		}
		if (msg.equals("Hit!")) hpLeft--;
		return msg;
	}
	
	public Tile getTile(int x, int y) {
		return board[x][y];
	}
	
	public String getName () {
		return name;
	}
	
	public void setName(String s) {
		name = s;
	} 
	
	public int getShipCount() {
		return shipCount;
	} 
	
	public void setShotCount() {
		shots++;
	}
	
	public void setHitCount() {
		hits++;
	}
	
	public int getShots() {
		return shots;
	}
	
	protected void changeAlignment() {
		vertical = !vertical;
	}
	
	protected boolean getAlignment() {
		return vertical;
	}
	
	protected Tile[][] getBoard() {
		return board;
	}
	
	protected abstract void placeShip(int i);

	protected abstract Point getPoint();
	
}
