import java.awt.Point;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

public class Main {
	static Scanner input = new Scanner(System.in);
	static boolean gameRunning = true;
	static boolean placementPhase = true;
	static int[] fleet = new int[] {5, 4, 4, 3, 3, 2, 2, 2, 2};
	static String lastTurn;
	
	public static void main(String[] args) throws FileNotFoundException {
		mainMenu();

	}
	
	//Main menu method.
	static void mainMenu() throws FileNotFoundException {
		while (true) {
		System.out.println("+|+ Battlehips +|+");
		System.out.println("-------------------");
		System.out.println(getHighscore());
		System.out.println("-------------------");
		System.out.println("1. Play vs bot");
		System.out.println("2. Play vs player");
		System.out.println("3. Exit game"); 
			int choice = input.nextInt();
			if (choice < 1 || choice > 3) {
				System.out.println("Invalid input!");
			}
			else {
				if (choice == 1) vsBot();
				else if(choice == 2) vsPlayer();
				else if(choice == 3) System.exit(0);
				}
			}
		}
	
	//BotvsBot works, change player to new BotBoard and check!
		static void vsBot() {
			Board player = new HumanBoard(10, 10);
			Board bot = new BotBoard(10, 10);
			for (int i : fleet) {
				System.out.println(player);
				player.placeShip(i);
				System.out.println(clear());
			}
			player.firePhase();
			for (int i : fleet) {
				bot.placeShip(i);
			}
			bot.firePhase();
			while (checkShipCount(player, bot)) {
				System.out.println(stats(player, bot));
				fire(player, bot);
				if(!checkShipCount(player, bot)) break;
				fire(bot, player);
			}
			System.out.println(stats(player,bot));
		}
	
	static void vsPlayer() {
		Board player1 = new HumanBoard(10, 10);
		Board player2 = new HumanBoard(10, 10);
		input.nextLine();
		setName(player1, 1);
		setName(player2, 2);
		for (int i : fleet) {
			System.out.println(player1);
			player1.placeShip(i);
		}
		player1.firePhase();
		waitingScreen(player2);
		for (int i : fleet) {
			System.out.println(player2);
			player2.placeShip(i);
		}
		player2.firePhase();
		while (checkShipCount(player1, player2)) {
			fire(player1, player2);
			if (!checkShipCount(player1, player2)) break;
			fire(player2, player1);
		}
		System.out.println(stats(player1,player2));
	}
	//Gets stats from Board together with a switch case.
	static String stats(Board one, Board two) {
		String msg = clear();
		for (int i = 0; i < 5; i++) {
			msg += one.stats(i);
			msg += String.format("%" + (30-one.stats(i).length()+two.stats(i).length()) + "s", two.stats(i)) + "\n";
		}
		return msg += "\n";

	}
	//Fire method, if 10 previously hit tiles are targeted, the first available coordinate is chosen instead.
	static void fire(Board shooter, Board target) {
		int row;
		int col;
		int attempts = 0;
		boolean flag = true;
		shooter.startTimer();
		String msg = shooter.getName() + "'s turn to fire.";
		while (flag) {
			if(target.getShipCount()==0) break;
			System.out.println(clear());
			System.out.println(stats(shooter, target));
			System.out.println(shooter);
			System.out.println(target);
			System.out.println(msg + "\n");
			Point p = shooter.getPoint();
			row = (int) p.getX();
			col = (int) p.getY();
			first:
			if (validInput(col, row)) {
				if (target.getTile(col, row).isHit()) {
					attempts++;
					if (attempts > 10) {
						for (int y = 0; y < target.getBoard()[0].length; y++) { //Get first available tile to place ship.
							for (int x = 0; x < target.getBoard().length; x++) {
								if (!target.getTile(y, x).isHit()) {
									msg = target.shot(y, x);
									flag = false;
									break first;
								}	
							}
						}
					}
					msg = "May only fire on each tile once!";
					continue;
				}
				msg = target.shot(col, row);
				shooter.setShotCount();
				if (!msg.equals("Miss!")) {
					shooter.setHitCount();
					continue;
				}
				shooter.stopTimer();
				break;
			}
		}
	}
	static boolean validInput(int col, int row) {
		if (row >= 0 || row < 10 || col >= 0 || col < 10) {
			return true;
		}
		return false;
	}
	//To clean up the console.
	static String clear() {
		String msg = "\n";
		int i = 0;
		while (i<50) {
			msg += "\n";
			i++;
		}
		return msg;
	}
	//Our method to keep game running during fire phase.
	static boolean checkShipCount(Board one, Board two) {
		if (one.getShipCount() == 0) {
			System.out.println(two.getName() + " won!");
			putHighscore(two.getShots());
			return false;
		}
		if (two.getShipCount() == 0) {
			System.out.println(one.getName() + " won!");
			putHighscore(one.getShots());
			return false;
		}
		else return true;
	}
	//To use inbetween human players placing their ships.
	static void waitingScreen(Board board) {
		String s = clear();
		s +=  board.getName() + "'s turn. \nPress enter to continue.";
		System.out.println(s);
		input.nextLine();
	}
	//Setting names for human players.
	static void setName (Board board, int nr) {
		System.out.println("Enter name for player " + nr + ": ");
		board.setName(input.nextLine());
	}
	//Read highscore into mainmenu.
	static String getHighscore() throws FileNotFoundException {
		String str = "";
		FileReader fr = new FileReader("/home/antol256/laborationer/BattleshipAnton/src/highscore.txt");
		int x;
		try {
			while ((x = fr.read()) != -1) {
				str += (char) (x);
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		return str;
	}
	//Updates highscore.
	static void putHighscore(int oldShots) {
		FileWriter fw;
		try {
			String str = getHighscore();
			String[] lineSplit = str.split("\n");
			String[] firstLine = lineSplit[0].split(":");
			String[] secondLine = lineSplit[1].split(":");
			int gamesPlayed = Integer.parseInt(firstLine[1].trim()) + 1;
			int shots = Integer.parseInt(secondLine[1].trim());
			if (oldShots < shots)
				shots = oldShots;
			fw = new FileWriter("/home/antol256/laborationer/BattleshipAnton/src/highscore.txt");
			BufferedWriter bw = new BufferedWriter(fw);
			bw.write("Games Played: " + gamesPlayed++);
			bw.newLine();
			bw.write("Least Shots to Win: " + shots);
			bw.flush();
			bw.close();
		} catch (IOException e1) {
			System.out.println("Cant get file!");
		}
	}
	
}
