package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerGameEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.choose.DeployCardToTargetFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.IconModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 0
 * Type: Starship
 * Subtype: Starfighter
 * Title: Elis In Hinthra
 * Text state: o (as first published: PC card image of 8 July 2018; docs/legacy-versions.md "Text states")
 * <p>
 * The smuggler download costs no Force, and at an opponent's system this starship adds one Light Side Force icon.
 */
public class Card200_134o extends Card200_134 {
    public Card200_134o() {
        super();
        setGameText("May add 1 pilot and 3 passengers. Permanent pilot is •Elis, who provides ability of 2. Once per game, may [download] a smuggler aboard. While at opponent's system, adds one [Light Side] icon. Immune to attrition < 5.");
        addIcons(Icon.REFLECTIONS_II); // on this picture; the current one has no expansion icon
        setTextState(new TextState("200_134", "Printed",
                "PC card image, 8 July 2018 (Holotable 022435b)",
                LocalDate.of(2018, 7, 8), LocalDate.of(2021, 6, 22)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>(super.getGameTextWhileActiveInPlayModifiers(game, self));
        modifiers.add(new IconModifier(self, Filters.and(Filters.opponents(self), Filters.system, Filters.sameLocation(self)), Icon.LIGHT_FORCE, 1));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.ELIS_IN_HINTHRA__DOWNLOAD_SMUGGLER;

        // Check condition(s)
        if (GameConditions.isOncePerGame(game, self, gameTextActionId)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Deploy smuggler from Reserve Deck");
            action.setActionMsg("Deploy a smuggler aboard " + GameUtils.getCardLink(self) + " from Reserve Deck");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerGameEffect(action));
            // Perform result(s)
            action.appendEffect(
                    new DeployCardToTargetFromReserveDeckEffect(action, Filters.smuggler, Filters.sameCardId(self), true));
            return Collections.singletonList(action);
        }
        return null;
    }
}
