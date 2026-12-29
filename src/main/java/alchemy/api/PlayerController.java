package alchemy.api;

import alchemy.logic.CallerIdentityService;
import alchemy.logic.PlayerManagerService;
import alchemy.object.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/player")
@CrossOrigin(origins = "*")
public class PlayerController {

    @Autowired
    private PlayerManagerService playerManagerService;

    /** Proves the caller is the player named; see CallerIdentityService. */
    @Autowired
    private CallerIdentityService callerIdentity;
    @GetMapping("/{id}")
    public ResponseEntity<?> getPlayerById(@PathVariable int id) {
        try {
            Player player = playerManagerService.getPlayerById(id);
            if (player == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(player);
        } catch (Exception e) {
            System.err.println("Error in getPlayerById: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error retrieving player: " + e.getMessage());
        }
    }

    @GetMapping("/username/{username}")
    public ResponseEntity<?> getPlayerByUsername(@PathVariable String username) {
        try {
            Player player = playerManagerService.getPlayerByUsername(username);
            if (player == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(player);
        } catch (Exception e) {
            System.err.println("Error in getPlayerByUsername: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error retrieving player: " + e.getMessage());
        }
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllPlayers() {
        try {
            List<Player> players = (List<Player>) playerManagerService.getAllPlayers();
            return ResponseEntity.ok(players);
        } catch (Exception e) {
            System.err.println("Error in getAllPlayers: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error retrieving players: " + e.getMessage());
        }
    }

    // -----------------------------------------------
    //Endpoint for Inventory Retrieval
    // -----------------------------------------------
 @GetMapping("/inventory/{playerId}")
public ResponseEntity<?> getInventory(@PathVariable int playerId, @RequestHeader(value = CallerIdentityService.SSO_HEADER, required = false) String ssoToken) {
    try {
        ResponseEntity<String> refused = CallerCheck.refusal(callerIdentity.check(ssoToken, playerId));
        if (refused != null) return refused;
        Map<String, Object> view = playerManagerService.getInventoryView(playerId);
        if (view == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(view);
    } catch (Exception e) {
        System.err.println("Error in getInventory: " + e.getMessage());
        e.printStackTrace();
        return ResponseEntity.status(500).body("Error retrieving inventory: " + e.getMessage());
    }
}


    // -----------------------------------------------
    // Endpoint for Foraging
    // -----------------------------------------------
    @GetMapping("/forage/{playerId}")
    public ResponseEntity<?> forage(@PathVariable int playerId, @RequestHeader(value = CallerIdentityService.SSO_HEADER, required = false) String ssoToken) {
        try {
        ResponseEntity<String> refused = CallerCheck.refusal(callerIdentity.check(ssoToken, playerId));
        if (refused != null) return refused;
            String foragedIngredient = playerManagerService.forage(playerId);
            if (foragedIngredient.isEmpty()) {
                return ResponseEntity.badRequest().body("No ingredient available to forage.");
            }
            Map<String, String> response = new HashMap<>();
            response.put("forage", foragedIngredient);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("Error in forage: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error during foraging: " + e.getMessage());
        }
    }

    /**
     * Consume an ingredient from the player's inventory.
     * Expected JSON payload: { "playerId": <number>, "ingredientId": <number> }
     */
    @PostMapping("/ingredient/consume")
    public ResponseEntity<?> consumeIngredient(@RequestBody Map<String, Object> payload, @RequestHeader(value = CallerIdentityService.SSO_HEADER, required = false) String ssoToken) {
        try {
            int playerId = (Integer) payload.get("playerId");
        ResponseEntity<String> refused = CallerCheck.refusal(callerIdentity.check(ssoToken, playerId));
        if (refused != null) return refused;
            int ingredientId = (Integer) payload.get("ingredientId");
            // Use the helper method to get the ingredient from the player's inventory.
            IIngredient ingredient = playerManagerService.getIngredientFromInventory(playerId, ingredientId);
            if (ingredient == null) {
                return ResponseEntity.badRequest().body("Ingredient not found in inventory.");
            }
            playerManagerService.consumeIngredient(playerId, ingredient);
            return ResponseEntity.ok("Ingredient consumed successfully.");
        } catch (Exception ex) {
            System.err.println("Error in consumeIngredient: " + ex.getMessage());
            ex.printStackTrace();
            return ResponseEntity.status(500).body("Error consuming ingredient: " + ex.getMessage());
        }
    }

    /**
     * Consume a potion from the player's inventory.
     * Expected JSON payload: { "playerId": <number>, "potionId": <number> }
     */
    @PostMapping("/potion/consume")
    public ResponseEntity<?> consumePotion(@RequestBody Map<String, Object> payload, @RequestHeader(value = CallerIdentityService.SSO_HEADER, required = false) String ssoToken) {
        try {
            int playerId = (Integer) payload.get("playerId");
        ResponseEntity<String> refused = CallerCheck.refusal(callerIdentity.check(ssoToken, playerId));
        if (refused != null) return refused;
            int potionId = (Integer) payload.get("potionId");
            // Use the helper method to get the potion from the player's inventory.
            IPotion potion = playerManagerService.getPotionFromInventory(playerId, potionId);
            if (potion == null) {
                return ResponseEntity.badRequest().body("Potion not found in inventory.");
            }
            playerManagerService.consumePotion(playerId, potion);
            return ResponseEntity.ok("Potion consumed successfully.");
        } catch (Exception ex) {
            System.err.println("Error in consumePotion: " + ex.getMessage());
            ex.printStackTrace();
            return ResponseEntity.status(500).body("Error consuming potion: " + ex.getMessage());
        }
    }

@PostMapping("/levelup")
public ResponseEntity<?> levelUpPlayer(@RequestBody Map<String, Object> payload, @RequestHeader(value = CallerIdentityService.SSO_HEADER, required = false) String ssoToken) {
    try {
        int playerId = (Integer) payload.get("playerId");
        // Identity first; the secret-password gate below is unchanged.
        ResponseEntity<String> refused = CallerCheck.refusal(callerIdentity.check(ssoToken, playerId));
        if (refused != null) return refused;
        String secretPassword = (String) payload.get("secretPassword");
        Player player = playerManagerService.getPlayerById(playerId);
        if (player == null) {
            return ResponseEntity.badRequest().body("Player not found.");
        }
        boolean leveledUp = playerManagerService.levelUpPlayer(player, secretPassword);
        if (!leveledUp) {
            return ResponseEntity.badRequest().body("Level up failed: either maximum level reached or incorrect password.");
        }
        // Return the updated player object (or just a success message as you prefer).
        return ResponseEntity.ok(player);
    } catch (Exception ex) {
        System.err.println("Error in levelUpPlayer: " + ex.getMessage());
        ex.printStackTrace();
        return ResponseEntity.status(500).body("Error leveling up player: " + ex.getMessage());
    }
}


@GetMapping("/knowledge/{playerId}")
public ResponseEntity<?> getKnowledgeBook(@PathVariable int playerId, @RequestHeader(value = CallerIdentityService.SSO_HEADER, required = false) String ssoToken) {
    try {
        ResponseEntity<String> refused = CallerCheck.refusal(callerIdentity.check(ssoToken, playerId));
        if (refused != null) return refused;
        List<Map<String, Object>> view = playerManagerService.getKnowledgeBookView(playerId);
        if (view == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(view);
    } catch (Exception e) {
        System.err.println("Error in getKnowledgeBook: " + e.getMessage());
        e.printStackTrace();
        return ResponseEntity.status(500).body("Error retrieving knowledge book: " + e.getMessage());
    }
}






    
}
