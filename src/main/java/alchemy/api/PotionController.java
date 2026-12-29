package alchemy.api;

import alchemy.logic.CallerIdentityService;
import alchemy.logic.GameManagerService;
import alchemy.logic.PlayerManagerService;
import alchemy.object.Potion;
import alchemy.object.IIngredient;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/potion")
@CrossOrigin(origins = "*")
public class PotionController {

    @Autowired
    private GameManagerService gameManagerService;

    @Autowired
    private PlayerManagerService playerManagerService;

    @Autowired
    private CallerIdentityService callerIdentity;

    @PostMapping("/brew")
    public ResponseEntity<?> brewPotion(@RequestBody Map<String, Object> payload, @RequestHeader(value = CallerIdentityService.SSO_HEADER, required = false) String ssoToken) {
        try {
            int playerId = (int) payload.get("playerId");
            ResponseEntity<String> refused = CallerCheck.refusal(callerIdentity.check(ssoToken, playerId));
            if (refused != null) return refused;
            int ingredientId1 = (int) payload.get("ingredientId1");
            int ingredientId2 = (int) payload.get("ingredientId2");

            IIngredient ingredient1 = playerManagerService.getIngredientFromInventory(playerId, ingredientId1);
            IIngredient ingredient2 = playerManagerService.getIngredientFromInventory(playerId, ingredientId2);

            if (ingredient1 == null || ingredient2 == null) {
                return ResponseEntity.badRequest().body("Invalid ingredient selection.");
            }

            Potion potion = gameManagerService.brewPotion(playerId, ingredient1, ingredient2);
            if (potion == null) {
                return ResponseEntity.badRequest().body("Potion brewing failed.");
            }
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Potion brewed successfully");
            response.put("potion", potion);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("Error in brewPotion: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error brewing potion: " + e.getMessage());
        }
    }
}
