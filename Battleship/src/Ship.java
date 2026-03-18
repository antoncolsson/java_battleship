

class Ship {
	private int size;
	private int hp;
	private int x;
	private int y;
	private boolean hit = false;

	Ship(int size, int y, int x) {
		this.size = size;
		this.hp = size;
		this.y = y;
		this.x = x;
	}

	//Sends a string down the line for other methods to compare with.
	protected String gotHit() {
		hit = true;
		hp--;
		String msg = "Hit!";
		if (hp == 0) {
			msg = "Sunk!";
			return msg;
		}
		return msg;
	}
	//In Tile class, to know what string we should return.
	protected boolean beenHit() {
		return hit;
	}
	//Used for placement phase.
	public int getSize() {
		return size;
	}
}