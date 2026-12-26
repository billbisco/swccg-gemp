package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.cards.conditions.AtCondition;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfGameModifierEffect;
import com.gempukku.swccgo.logic.modifiers.MayNotDeployModifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextModifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;
import com.gempukku.swccgo.logic.modifiers.SuspendsCardModifier;

import java.time.LocalDate;

/**
 * Set: Set 4
 * Text state: 204_32o (docs/legacy-versions.md "Text states")
 * <p>
 * Old Allies as first published: does not stop you from deploying Harc Seff or Combined Fleet Action.
 * Superseded by the Players Committee errata sheet Fall 2019 (9 September 2019).
 */
public class Card204_032o extends Card204_032 {
    public Card204_032o() {
        setGameText("Deploy Jakku system and Niima Outpost Shipyard (with [Episode VII] Falcon there). May deploy Graveyard Of Giants. For remainder of game, you may not deploy Luke or Jedi. Your Destiny is suspended. Opponent's [Reflections II] objective targets Rey instead of Luke. While Rey at a battleground site, Visage Of The Emperor is suspended. While this side up, once per turn, may [download] a Jakku location. Flip this card if you control Jakku system and occupy two Jakku battleground sites (or vice versa).");
        addIcons(Icon.PREMIUM);
        setTextState(new TextState("204_32", "Printed",
                "PC card images uploaded by 8 July 2018 (Holotable 022435b); Virtual Set 4 released 29 June 2016",
                LocalDate.of(2016, 6, 29), LocalDate.of(2019, 9, 9)));
    }

    @Override
    protected RequiredGameTextTriggerAction getGameTextAfterDeploymentCompletedAction(String playerId, SwccgGame game, final PhysicalCard self, final int gameTextSourceCardId) {
        RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
        action.appendEffect(
                new AddUntilEndOfGameModifierEffect(action,
                        new MayNotDeployModifier(self, Filters.or(Filters.Luke, Filters.Jedi), playerId), null));
        action.appendEffect(
                new AddUntilEndOfGameModifierEffect(action,
                        new SuspendsCardModifier(self, Filters.Your_Destiny), null));
        action.appendEffect(
                new AddUntilEndOfGameModifierEffect(action,
                        new ModifyGameTextModifier(self, Filters.and(Filters.opponents(self), Filters.Objective, Icon.REFLECTIONS_II), ModifyGameTextType.REFLECTIONS_II_OBJECTIVE__TARGETS_REY_INSTEAD_OF_LUKE), null));
        action.appendEffect(
                new AddUntilEndOfGameModifierEffect(action,
                        new SuspendsCardModifier(self, Filters.Visage_Of_The_Emperor, new AtCondition(self, Filters.Rey, Filters.battleground_site)), null));
        return action;
    }
}
