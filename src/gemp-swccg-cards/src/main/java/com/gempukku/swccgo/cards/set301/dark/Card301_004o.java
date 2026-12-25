package com.gempukku.swccgo.cards.set301.dark;

import com.gempukku.swccgo.cards.actions.ObjectiveDeployedTriggerAction;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;

import java.time.LocalDate;

/**
 * Set: Virtual Premium Set
 * Type: Objective
 * Title: Twin Suns Of Tatooine / Well Trained In The Jedi Arts
 * Text state: o (Printed; docs/legacy-versions.md "Text states")
 * <p>
 * Original text: the starting site must be a battleground. The 7 side is Card301_004o_BACK.
 * The end date is an upper bound (GEMP changed by 12 December 2022).
 */
public class Card301_004o extends Card301_004 {
    public Card301_004o() {
        super();
        setGameText("Deploy Tatooine system and a non-Jabba's Palace Tatooine battleground site. For remainder of game, you may not deploy Jabba's Palace sites or Sandwhirl. While this side up, once per turn, may use 1 Force to [download] a Tatooine battleground site. Flip this card if you control two Tatooine battleground sites (at least one with a Dark Jedi) and occupy Tatooine system, and opponent controls no Tatooine sites.");
        removeIcon(Icon.TATOOINE);
        removeIcon(Icon.EPISODE_I);
        addIcons(Icon.PREMIUM);
        setTextState(new TextState("301_4", "Printed",
                "PC card image, 8 July 2018 (Holotable 022435b), the earliest found",
                LocalDate.of(2018, 7, 8), LocalDate.of(2022, 12, 12)));
    }

    @Override
    protected ObjectiveDeployedTriggerAction getGameTextWhenDeployedAction(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        ObjectiveDeployedTriggerAction action = new ObjectiveDeployedTriggerAction(self);
        action.appendRequiredEffect(
                new DeployCardFromReserveDeckEffect(action, Filters.Tatooine_system, true, false) {
                    @Override
                    public String getChoiceText() {
                        return "Choose Tatooine system to deploy";
                    }
                });
        action.appendRequiredEffect(
                new DeployCardFromReserveDeckEffect(action, Filters.and(Filters.Tatooine_site, Filters.not(Filters.Jabbas_Palace_site)), Filters.battleground, false) {
                    @Override
                    public String getChoiceText() {
                        return "Choose non-Jabba's Palace Tatooine battleground site to deploy";
                    }
                });
        return action;
    }
}
