import exe.ex3.game.Game;
import exe.ex3.game.GhostCL;
import exe.ex3.game.PacManAlgo;
import exe.ex3.game.PacmanGame;

import java.awt.*;

import static java.awt.Color.blue;

/**
 * This is the major algorithmic class for Ex3 - the PacMan game:
 *
 * This code is a very simple example (random-walk algorithm).
 * Your task is to implement (here) your PacMan algorithm.
 */
public class Ex3Algo implements PacManAlgo{
	private int _count;
	public Ex3Algo() {_count=0;}
	@Override
	/**
	 *  Add a short description for the algorithm as a String.
	 */
	public String getInfo() {
		return null;
	}
	@Override
	/**
	 * This ia the main method - that you should design, implement and test.
	 */
	public int move(PacmanGame game) {
        if (_count == 0 || _count == 300) {
            int code = 0;
            int[][] board = game.getGame(0);
            printBoard(board);
            int blue = Game.getIntColor(Color.BLUE, code);
            int pink = Game.getIntColor(Color.PINK, code);
            int black = Game.getIntColor(Color.BLACK, code);
            int green = Game.getIntColor(Color.GREEN, code);
            System.out.println("Blue=" + blue + ", Pink=" + pink + ", Black=" + black + ", Green=" + green);
            String pos = game.getPos(code).toString();
            System.out.println("Pacman coordinate: " + pos);
            GhostCL[] ghosts = game.getGhosts(code);
            ghosts[2].getPos(0).toString();
            String[] g = pos.split(",");
            int Gx = Integer.parseInt(g[0]);
            int Gy = Integer.parseInt(g[1]);
            printGhosts(ghosts);
            int up = Game.UP, left = Game.LEFT, down = Game.DOWN, right = Game.RIGHT;
        }
        int wallColor = 1; // Blue
        int foodColor = 3; // Pink
        int[][] board = game.getGame(0);
        String pos = game.getPos(0).toString();
        String[] p = pos.split(",");
        int x = Integer.parseInt(p[0]);
        int y = Integer.parseInt(p[1]);
        Index2D p1 = new Index2D(x,y);
        Map2D m = new Map(board);
        Map2D Dis = m.allDistance(p1, wallColor);
        Map2D Dis2 = m.allDistance(p1,10);
        Pixel2D closestPink = closestPink(m, Dis);
        if (closestPink != null) {
            return nextMove(p1, closestPink, m, wallColor);
        }


		_count++;
		int dir = randomDir();
		return dir;
	}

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
    public static Pixel2D runAway (Pixel2D pos,Pixel2D ghostPos, Map2D map, int wallColor) {
        Pixel2D ans2 = null;
        wallColor = 1;
        Pixel2D[] t = map.shortestPath(pos,ghostPos, wallColor);
        int [] n = new int[4];
        int [] dirs = {Game.UP, Game.DOWN, Game.LEFT, Game.RIGHT};
        for (int dir : dirs){

        }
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