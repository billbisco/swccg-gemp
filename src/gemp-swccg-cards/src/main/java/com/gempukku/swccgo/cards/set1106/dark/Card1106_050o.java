package com.gempukku.swccgo.cards.set1106.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerGameEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.ForceDrainBonusesMayNotBeCanceledModifier;
import com.gempukku.swccgo.logic.modifiers.ForceDrainsMayNotBeCanceledModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.Effect;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: We're The Bait (V)
 * Text state: o (Original Virtual Set 6 slip (by 12 January 2004); docs/legacy-versions.md "Text states")
 * <p>
 * Protects your Force drains where Vader is present instead of stopping It's A Trap!, and takes the Effect into hand instead of deploying it.
 */
public class Card1106_050o extends Card1106_050 {
    public Card1106_050o() {
        super();
        setGameText("Deploy on table. While Vader present at a Cloud City battleground site, your Force drain and Force drain bonuses at that site may not be canceled. Once per game, you may use 1 Force to [upload] one Effect with \"Bespin\" or \"Cloud City\" in the game text. Place this Effect in Used Pile if Luke, Leia, Han, or Chewie wins a battle on Cloud City. [Immune to Alter]");
        addImmuneToCardTitle(Title.Alter);
        setTextState(new TextState("1106_50", "Printed",
                "Original Virtual Set 6 slip (by 12 January 2004)",
                LocalDate.of(2004, 1, 12), LocalDate.of(2006, 12, 4)));
    }

    private Filter baitEffectFilter() {
        return Filters.and(Filters.Effect, Filters.or(
                
                Filters.gameTextContains("Bespin"), Filters.gameTextContains("Cloud City")));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new ForceDrainsMayNotBeCanceledModifier(self, vaderSite(self), self.getOwner()));
        modifiers.add(new ForceDrainBonusesMayNotBeCanceledModifier(self, vaderSite(self)));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.LEGACY__WERE_THE_BAIT_V__DEPLOY_EFFECT;
        if (GameConditions.isOncePerGame(game, self, gameTextActionId)
                && GameConditions.canUseForce(game, playerId, 1)
                && GameConditions.canTakeCardsIntoHandFromReserveDeck(game, playerId, self, gameTextActionId)) {
            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Take Effect into hand from Reserve Deck");
            action.appendUsage(
                    new OncePerGameEffect(action));
            action.appendCost(
                    new UseForceEffect(action, playerId, 1));
            action.appendEffect(
                    new TakeCardIntoHandFromReserveDeckEffect(action, playerId, baitEffectFilter(), true));
            return Collections.singletonList(action);
        }
        return null;
    }

    private static Filter vaderSite(PhysicalCard self) {
        return Filters.and(Filters.Cloud_City_site, Filters.battleground, Filters.wherePresent(self, Filters.Vader));
    }
}
