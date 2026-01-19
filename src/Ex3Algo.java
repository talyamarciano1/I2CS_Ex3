import exe.ex3.game.Game;
import exe.ex3.game.GhostCL;
import exe.ex3.game.PacManAlgo;
import exe.ex3.game.PacmanGame;
//
import java.awt.*;

/**
 * This is the major algorithmic class for Ex3 - the PacMan game:
 *
 * This code is a very simple example (random-walk algorithm).
 * Your task is to implement (here) your PacMan algorithm.
 */
public class Ex3Algo implements PacManAlgo{
    int ans = 0; int pinkState = 1;  int monsterState = 2; int greenState = 3;
    int blue = Game.getIntColor(Color.BLUE, 0);
    int pink = Game.getIntColor(Color.PINK, 0);
    int black = Game.getIntColor(Color.BLACK, 0);
    int green = Game.getIntColor(Color.GREEN, 0);
	private int _count;
	public Ex3Algo() {_count=0;}
	/**
	 *  in this algo there are 3 states:
     *  pinkState - pacman go to the closest pink
     *  greenState - pacman go to the closest green
     *  monsterState - run away from ghosts
     *
     *  step 1: check current state by calculating : self location,distances from ghosts.
     *
     *  step 2:
     *  if state is "monsterState" :
     *     find where the closest ghost
     *          run away from it.
     *
     * if state is "pinkState" :
     *    find the closest pink
     *        go for pink
     *
     * if state is "greenState" :
     *     find the closest green
     *         go for green
     *
     * else : go for pink
	 */
	public String getInfo() {
		return null;
	}
	@Override
	/**
	 * This ia the main method - that you should design, implement and test.
	 */
	public int move(PacmanGame game) {
        int wallColor = 1; // Blue
        int foodColor = 3; // Pink
        int[][] board = game.getGame(0);
        GhostCL [] gs = game.getGhosts(0);
        String pos = game.getPos(0).toString();
        String[] p = pos.split(",");
        int x = Integer.parseInt(p[0]);
        int y = Integer.parseInt(p[1]);
        Index2D p1 = new Index2D(x, y);
        Map2D m = new Map(board);
        Map2D Dis = m.allDistance(p1, wallColor);
        Map2D Dis2 = m.allDistance(p1, 10);

        int state = getState(p1,m,Dis, wallColor, gs);
        if (state == monsterState) {
            Pixel2D closestM = closestGhost(p1,gs,m,wallColor);
            if (closestM != null) {
                return RunAway(p1, closestM, m, wallColor);
            }
        }
        if (state == pinkState) {
            Pixel2D closestPink = closestPink(m, Dis);
            if (closestPink != null) {
                return nextMove(p1, closestPink, m, wallColor);
            }
        }
        if (state == greenState) {
            Pixel2D closestgreen = closestGreen(m, Dis);
            if (closestgreen != null) {
                return nextMove(p1, closestgreen, m, wallColor);
            }
        }
		int dir = randomDir();
		return pinkState ;
	}

    /**
     *
     * this method gets distance map and game map and return the index (x,y) of the closest pink
     * @param m
     * @param Dis
     * @return Pixel2D
     */
    public static Pixel2D closestPink (Map2D m, Map2D Dis) {
        int foodColor = 3;
        Pixel2D ans = null;
        int minDist = Integer.MAX_VALUE;
        for (int x = 0; x < m.getWidth(); x++) {
            for (int y = 0; y < m.getHeight(); y++) {
                if (m.getPixel(x, y) == foodColor) {
                    int currDist = Dis.getPixel(x, y);
                    if (currDist > 0 && currDist < minDist) {
                        minDist = currDist;
                        ans = new Index2D(x, y);
                    }
                }
            }
        }
        return ans;
    }

    /**
     * this method gets distance map and game map and return the index (x,y) of the closest green
     * @param m
     * @param Dis
     * @return  Pixel2D
     */
    public static Pixel2D closestGreen (Map2D m, Map2D Dis) {
        int goodPoints = 5;
        Pixel2D ans = null;
        int minDist = Integer.MAX_VALUE;
        for (int x = 0; x < m.getWidth(); x++) {
            for (int y = 0; y < m.getHeight(); y++) {
                if (m.getPixel(x, y) == goodPoints) {
                    int currDist = Dis.getPixel(x, y);
                    if (currDist > 0 && currDist < minDist) {
                        minDist = currDist;
                        ans = new Index2D(x, y);
                    }
                }
            }
        }
        return ans;
    }

    /**
     * this method works on cyclic map.
     * it calculates the next move of the pacman by given pacman position, target, map, and wallcolor.
     * it returns one of 4 directions: UP, DOWN, RIGHT, LEFT.
     * @param pos
     * @param target
     * @param map
     * @param wallColor
     * @return int (dir)
     */
    private static int nextMove(Pixel2D pos, Pixel2D target, Map2D map, int wallColor) {
        int UP = Game.UP, LEFT = Game.LEFT, DOWN = Game.DOWN, RIGHT = Game.RIGHT;
        wallColor = 1;
        Pixel2D[] path = map.shortestPath(pos, target, wallColor);
        if (path == null || path.length < 2) return randomDir();
        Pixel2D next = path[1]; // packman next spot

        int dx = next.getX() - pos.getX();
        int dy = next.getY() - pos.getY();

        if (dx < -1) return RIGHT;// cyclic map (big jump)
        if (dx > 1)  return LEFT;
        if (dx == 1)  return RIGHT;// regular moves
        if (dx == -1) return LEFT;
        if (dy < -1) return DOWN; // cyclic map (big jump)
        if (dy > 1)  return UP;
        if (dy == 1)  return UP; // regular moves
        if (dy == -1) return DOWN;

        return randomDir();
    }

    /**
     * this method gets pacman position, ghosts, map
     * return the index (x,y) of the closest ghost.
     * @param pos
     * @param ghosts
     * @param map
     * @param wallColor
     * @return Pixel2D
     */
    public static Pixel2D closestGhost(Pixel2D pos,  GhostCL [] ghosts, Map2D map, int wallColor) {
        Pixel2D ans2 = null;
        int minPathLength = Integer.MAX_VALUE;
        for (GhostCL ghost : ghosts) {
            String[] parts = ghost.getPos(0).toString().split(",");
            Pixel2D ghostPos = new Index2D(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));

            Pixel2D[] path = map.shortestPath(pos, ghostPos, wallColor);
            if (path != null){
                if (path.length < minPathLength) {
                    minPathLength = path.length;
                    ans2 = ghostPos;
                }
            }
        }
        return ans2;
    }

    /**
     * this method gets pacman position, ghosts and map.
     * returns direction that makes the distance from the ghost bigger.
     * @param pos
     * @param ghostPos
     * @param map
     * @param wallColor
     * @return int direction
     */
    public static int RunAway (Pixel2D pos,Pixel2D ghostPos, Map2D map, int wallColor) {
        int ans2 = 0;
        int UP = Game.UP, LEFT = Game.LEFT, DOWN = Game.DOWN, RIGHT = Game.RIGHT;

        Map2D Dis = map.allDistance(ghostPos, wallColor);
        int x =  Dis.getPixel(pos.getX(), pos.getY());

        if (Dis.getPixel(pos.getX(), pos.getY())< Dis.getPixel(pos.getX(), pos.getY()+1)) {
            return UP;} //new Index2D(pos.getX(),pos.getY()+1);};//x<upN : UP

        if (Dis.getPixel(pos.getX(), pos.getY()) < Dis.getPixel(pos.getX(), pos.getY()-1)) {
            return DOWN;} // new Index2D(pos.getX(), pos.getY()-1);} ;// x<downN : DOWN

        if (Dis.getPixel(pos.getX(), pos.getY()) < Dis.getPixel(pos.getX()+1, pos.getY())) {
            return RIGHT;}//new Index2D(pos.getX()+1, pos.getY());} // x<rightN : RIGHT

            if (Dis.getPixel(pos.getX(), pos.getY()) < Dis.getPixel(pos.getX() - 1, pos.getY())) {
                return LEFT;}// new Index2D(pos.getX()-1, pos.getY());} // x<leftN : LEFT

                return ans2;
            }

    /**
     * this method check the pacman state.
     * 3 options: pinkState, greenState, monsterState.
     * return current state
     * @param pos
     * @param map
     * @param Dis
     * @param wallColor
     * @param ghosts
     * @return int state.
     */
    public int getState (Pixel2D pos, Map2D map,Map2D Dis, int wallColor, GhostCL [] ghosts) {
        Pixel2D g = closestGhost(pos, ghosts, map, wallColor);
        Pixel2D []  pathToMonster = map.shortestPath(pos, g, wallColor);
        Pixel2D t = closestGreen(map, Dis);
        Pixel2D[] pathToGreen;
        try {
            pathToGreen = map.shortestPath(pos, t, wallColor);
        }
        catch (Exception e) {
            return pinkState;
        }

        if (pathToMonster.length < 4 && ghosts[0].remainTimeAsEatable(0) < 1) {
            if(pathToGreen.length < pathToMonster.length) {
                if (t != null) {
                    if (pathToGreen.length > 1) {
                        return greenState;
                    }
                }
            }
            return monsterState;
        }
        return pinkState;
    }


	private static void printBoard(int[][] b) {
		for(int y =0;y<b[0].length;y++){
			for(int x =0;x<b.length;x++){
				int v = b[x][y];
				System.out.print(v+"\t");
			}
			System.out.println();
		}
	}
	private static void printGhosts(GhostCL[] gs) {
		for(int i=0;i<gs.length;i++){
			GhostCL g = gs[i];
			System.out.println(i+") status: "+g.getStatus()+",  type: "+g.getType()+",  pos: "+g.getPos(0)+",  time: "+g.remainTimeAsEatable(0));
		}
	}
	private static int randomDir() {
		int[] dirs = {Game.UP, Game.LEFT, Game.DOWN, Game.RIGHT};
		int ind = (int)(Math.random()*dirs.length);
		return dirs[ind];
	}
}