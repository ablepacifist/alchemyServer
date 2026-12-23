package alchemy.api;

import alchemy.logic.CallerIdentityService;

import alchemy.logic.GameManagerService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
// these api calls arent used very much yet. but they are still availible for the
// user to fuck around with.
/**
 * Exposes game management endpoints:
 *   - POST /api/game/start
 *   - POST /api/game/end
 */
@RestController
@RequestMapping("/api/game")
@CrossOrigin(origins = "*")
public class GameController {

    @Autowired
    private GameManagerService gameManagerService;

    /** Proves the caller is the player named; see CallerIdentityService. */
    @Autowired
    private CallerIdentityService callerIdentity;

    @PostMapping("/start")
    public ResponseEntity<?> startGame() {
        try {
            gameManagerService.startGame();
            return ResponseEntity.ok("Game started.");
        } catch (Exception e) {
            System.err.println("Error in startGame: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error starting game: " + e.getMessage());
        }
    }

    @PostMapping("/end")
    public ResponseEntity<?> endGame() {
        try {
            gameManagerService.endGame();
            return ResponseEntity.ok("Game ended.");
        } catch (Exception e) {
            System.err.println("Error in endGame: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error ending game: " + e.getMessage());
        }
    }

}
