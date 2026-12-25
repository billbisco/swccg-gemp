package com.gempukku.swccgo.cards.set1104.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.PlaceCardInUsedPileFromTableEffect;
import com.gempukku.swccgo.logic.modifiers.ForceGenerationModifier;
import com.gempukku.swccgo.logic.modifiers.ForfeitModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotHaveDeployCostModifiedModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.SuspendsCardModifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Security Precautions (V)
 * Text state: o (Original Virtual Set 4 slip (by 4 February 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Imperials there are forfeit +1, and the Effect stays until opponent controls the site.
 */
public class Card1104_045o extends Card1104_045 {
    public Card1104_045o() {
        super();
        setGameText("Deploy on a battleground site. At same and adjacent sites: your Force generation is + 1, Imperials are forfeit + 1, Revolution is canceled, and cards may not have their deploy cost modified. Place Effect in Used Pile if this site is not a battleground or if it is controlled by an opponent. [Immune to Alter]");
        setTextState(new TextState("1104_45", "Printed",
                "Original Virtual Set 4 slip (by 4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        Filter sameOrAdjacent = Filters.sameOrAdjacentSite(self);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new ForceGenerationModifier(self, sameOrAdjacent, 1, playerId));
        modifiers.add(new ForfeitModifier(self, Filters.and(Filters.Imperial, Filters.at(sameOrAdjacent)), 1));
        modifiers.add(new SuspendsCardModifier(self, Filters.and(Filters.Revolution, Filters.at(sameOrAdjacent))));
        modifiers.add(new MayNotHaveDeployCostModifiedModifier(self, Filters.at(sameOrAdjacent)));
        return modifiers;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        String playerId = self.getOwner();
        PhysicalCard site = self.getAttachedTo();
        if (TriggerConditions.isTableChanged(game, effectResult)
                && site != null
                && (!Filters.battleground.accepts(game, site) || GameConditions.controls(game, game.getOpponent(playerId), site))) {
            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            action.setSingletonTrigger(true);
            action.setText("Place in Used Pile");
            action.appendEffect(
                    new PlaceCardInUsedPileFromTableEffect(action, self));
            return Collections.singletonList(action);
        }
        return null;
    }
}
