
class Tile {
	
    private Ship ship = null;
   	private boolean placementPhase = true;
    private boolean hidden = false;
    private boolean hit = false;

    Tile (Ship ship) {
        addShip(ship);
    } 
    
	public String toString() {
		if (!placementPhase) {
			if (hidden) {
				return "~";
			} else {
				if (isOccupied()) {
					if (ship.beenHit())
						return "X";
					else
						return "S";
				} else {
					return "O";
				}
			}
		} else {
			if (isOccupied()) return "S";
			else return "~";
		}
	}
    //Gets string from Ship and sends the string down to Board, setting tile to hit so we know what string to return for it.
	protected String hit() {
    	hit = true;
    	reveal();
        if (isOccupied()) {
        	return getShip().gotHit();
        }
        return "Miss!";
    }
    
    private void reveal() {
    	hidden = false;
    }
    
    protected void hide() {
    	hidden = true;
    }
    
    protected void firePhase() {
    	placementPhase = false;
    }
    
    protected boolean isHit() {
    	return hit;
    }
    
    
    
    protected boolean isOccupied() {
        return (ship != null)? true: false;
    }

    public void addShip(Ship ship) {
        if (ship == null) return;
        this.ship = ship;
    }

    protected Ship getShip() {
        return ship;
    }
}