package alchemy.logic;

import alchemy.object.IIngredient;
import alchemy.object.Potion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class GameManager implements GameManagerService {

    private final PlayerManager playerManager;
    private final PotionManager potionManager;

    @Autowired
    public GameManager(PlayerManager playerManager, PotionManager potionManager) {
        this.playerManager = playerManager;
        this.potionManager = potionManager;
    }

    @Override
    public PlayerManagerService getPlayerManager() {
        return playerManager;
    }

    @Override
    public PotionManager getPotionManager() {
        return potionManager;
    }

    @Override
    public void startGame() {
        System.out.println("Game started!");
    }

    @Override
    public void endGame() {
        System.out.println("Game ended!");
    }

    @Override
    public String forage(int playerId) {
        return playerManager.forage(playerId);
    }

    @Override
    public Potion brewPotion(int playerId, IIngredient ingredient1, IIngredient ingredient2) {
        return potionManager.brewPotion(playerId, ingredient1, ingredient2);
    }
}
