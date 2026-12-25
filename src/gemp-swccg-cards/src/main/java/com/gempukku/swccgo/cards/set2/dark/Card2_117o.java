package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.ReleaseWithEscapeEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Set: A New Hope
 * Title: Besieged
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Besieged]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed your characters anywhere on your Star Destroyer that holds the captured starship (or in Docking Bay 327) may
 * battle, not only those present with it; and if your characters in that battle are eliminated, the starship escapes.
 */
public class Card2_117o extends Card2_117 {
    public Card2_117o() {
        super();
        setGameText("Deploy on a captured starship. Your characters on your Star Destroyer (or in Docking Bay 327) may battle opponent's characters on captured starship, as if at a site. If your characters are eliminated, starship escapes.");
        setTextState(new TextState("2_117", "Printed",
                "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Filter getBesiegingPlaceFilter(SwccgGame game, PhysicalCard capturedStarship) {
        PhysicalCard location = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), capturedStarship);
        if (location != null && Filters.Docking_Bay_327.accepts(game, location)) {
            return Filters.at(Filters.sameCardId(location));
        }
        PhysicalCard starDestroyer = capturedStarship.getAttachedTo();
        if (starDestroyer != null && Filters.site.accepts(game, starDestroyer)) {
            starDestroyer = Filters.findFirstFromAllOnTable(game, Filters.relatedStarshipOrVehicle(starDestroyer));
        }
        return starDestroyer != null && Filters.Star_Destroyer.accepts(game, starDestroyer) ? Filters.aboard(starDestroyer) : Filters.none;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        PhysicalCard starship = self.getAttachedTo();

        // Check condition(s)
        if (starship != null && starship.isCapturedStarship() && TriggerConditions.battleEnding(game, effectResult)) {
            BattleState battleState = game.getGameState().getBattleState();
            if (battleState.isBesieged()) {
                Collection<PhysicalCard> besiegers = Filters.filter(battleState.getCardsParticipatingWhenResultDetermined(self.getOwner()), game, Filters.character);
                boolean againstThisStarship = Filters.canSpot(battleState.getAllCardsParticipatingWhenResultDetermined(), game, Filters.and(Filters.opponents(self), Filters.or(Filters.aboard(starship), Filters.not(Filters.onTable))));
                if (againstThisStarship && !besiegers.isEmpty() && !Filters.canSpot(besiegers, game, Filters.onTable)) {
                    RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
                    action.setText("Make starship 'escape'");
                    action.setActionMsg("Make " + GameUtils.getCardLink(starship) + " 'escape'");
                    // Perform result(s)
                    action.appendEffect(
                            new ReleaseWithEscapeEffect(action, starship));
                    return Collections.singletonList(action);
                }
            }
        }
        return super.getGameTextRequiredAfterTriggers(game, effectResult, self, gameTextSourceCardId);
    }
}
