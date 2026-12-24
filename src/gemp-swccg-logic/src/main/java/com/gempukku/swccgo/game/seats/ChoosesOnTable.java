package com.gempukku.swccgo.game.seats;

import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.util.Collection;

/**
 * A step of an action in which a player chooses cards on table. {@link OpponentChoice} takes such steps ahead, before the
 * action starts, when the chosen card tells which opponent the action is against.
 */
public interface ChoosesOnTable {
    /** The player who chooses. */
    String getChooser();

    String getChoiceText();

    int getMinimum();

    int getMaximum();

    /** Whether the only card there is gets chosen without asking the player. */
    boolean choosesTheOnlyCard();

    /** The cards that can be chosen now, none if there are too few. */
    Collection<PhysicalCard> getSelectableCards(SwccgGame game);

    /** Goes on with these cards as if they had just been chosen; with too few the step fails, as when a player cancels. */
    void chooseAhead(SwccgGame game, Collection<PhysicalCard> cards);

    /** The player has chosen these cards already: when the action gets to this step it takes them, if they can still be chosen. */
    void rememberChoice(Collection<PhysicalCard> cards);
}
