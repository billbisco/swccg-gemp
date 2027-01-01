package com.gempukku.swccgo.cards.set502.light;

import com.gempukku.swccgo.cards.AbstractAlien;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.CancelBattleEffect;
import com.gempukku.swccgo.cards.effects.usage.OncePerGameEffect;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.modifiers.AddsPowerToPilotedBySelfModifier;
import com.gempukku.swccgo.logic.modifiers.DeployCostToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.util.Collections;
import java.util.List;

/**
 * Set: Campaign
 * Type: Character
 * Subtype: Alien
 * Title: Fixer
 */
public class Card502_001 extends AbstractAlien {
    public Card502_001() {
        super(Side.LIGHT, 3, 2, 2, 2, 3, "Fixer", Uniqueness.UNIQUE, ExpansionSet.CAMPAIGN, Rarity.PM);
        setLore("Runs Tosche Station in Anchorhead. Camie's boyfriend. Complains about strangers, then lies to stormtroopers for them.");
        setGameText("Adds 2 to power of anything he pilots. Deploys -1 to same site as Camie. Once per game, when opponent initiates a battle at same site, may use 2 Force to cancel that battle.");
        hideFromDeckBuilder(); // only the story campaigns have it
        addIcons(Icon.PILOT);
    }

    @Override
    protected List<Modifier> getGameTextAlwaysOnModifiers(SwccgGame game, PhysicalCard self) {
        return Collections.singletonList(new DeployCostToLocationModifier(self, -1, Filters.sameSiteAs(self, Filters.title("Camie"))));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        return Collections.singletonList(new AddsPowerToPilotedBySelfModifier(self, 2));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(String playerId, SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.CAMPAIGN_FIXER__CANCEL_BATTLE;

        if (TriggerConditions.battleInitiatedAt(game, effectResult, game.getOpponent(playerId), Filters.sameSite(self))
                && GameConditions.isOncePerGame(game, self, gameTextActionId)
                && GameConditions.canUseForce(game, playerId, 2)) {
            OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Cancel battle");
            action.appendUsage(new OncePerGameEffect(action));
            action.appendCost(new UseForceEffect(action, playerId, 2));
            action.appendEffect(new CancelBattleEffect(action));
            return Collections.singletonList(action);
        }
        return null;
    }
}
