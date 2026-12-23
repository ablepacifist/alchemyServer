package alchemy.logic;

import alchemy.object.IIngredient;
import alchemy.object.Potion;

public interface GameManagerService {

    PlayerManagerService getPlayerManager();

    void startGame();

    void endGame();

    PotionManager getPotionManager();

    String forage(int playerId);

    Potion brewPotion(int playerId, IIngredient ingredient1, IIngredient ingredient2);
}
