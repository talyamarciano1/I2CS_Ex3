Ex3 - Pac-Man Game Report
## Overview 
This project focuses on building a "brain" (algorithm) for Pac-Man. The goal is to make Pac-Man move automatically through a maze to eat all the pink dots while staying safe from ghosts. The project uses Object-Oriented Programming (OOP) and map-based algorithms to handle navigation and decision-making in real-time.

## The Pac-Man Algorithm
The algorithm I implemented for the yellow Pac-Man is based on three main states:

1. [x] **Monster State (Run Away)👻:** If a ghost is very close (less than 4 steps), Pac-Man stops everything else and runs to the direction that keeps him furthest from the ghost.


1. [x] **Green State (Power-up)🟢:** If a green dot is nearby and it's safer to go there than to run from a ghost, Pac-Man goes to eat it. This makes the ghosts "eatable".

1. [x] **Pink State (Eat Dots)🩷:** This is the normal mode. Pac-Man finds the closest pink dot on the map and moves toward it using the shortest path.

## Key Functions in the Code:
* **closestPink / closestGreen:** Uses a distance map to find the nearest target on the board.


* **nextMove:** Calculates the best direction (UP, DOWN, LEFT, RIGHT). It also supports Cyclic Maps, meaning if Pac-Man goes off one side of the screen, he appears on the other.

* **RunAway:** Checks all possible moves and chooses the one where the ghost's distance is the largest.








<p>score when game info is set as: DT=200, level=4</p>
<img src="Angrybirds.png" width=300> <br>