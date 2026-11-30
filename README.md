# Breakout — Phase 1

A Breakout game with 40 bricks and three lives. A destroyed brick earns 100 points. Bricks in the top row take two hits.

## Setup and run

This project was developed with **JDK 17** and the course ACM library (`acm.jar`).

In IntelliJ IDEA, open the repository as a Java project. Set the Project SDK to JDK 17, mark `src` as a Sources Root, and add the course `acm.jar` to the module dependencies. Run `Breakout.main()`.
## Controls

| Key | Action |
| --- | --- |
| Left / Right arrows | Move the paddle |
| Space | Launch the ball |
| P | Pause or resume |
| R | Restart the round and keep the high score |
| S | Switch between memory and file storage |

The game starts in Memory mode. File mode stores the record in `high-score.txt` in the working directory. Press **S** after reopening the game to load the saved record.
