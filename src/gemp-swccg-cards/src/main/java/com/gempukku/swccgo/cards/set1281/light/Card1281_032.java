package com.gempukku.swccgo.cards.set1281.light;

import com.gempukku.swccgo.cards.AbstractNormalEffect;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.PlayCardZoneOption;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.PlaceCardInUsedPileFromTableEffect;
import com.gempukku.swccgo.logic.effects.RelocateCardToSideOfTableEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Block 8.1
 * Type: Effect
 * Title: Imperial Navigation Charts
 * Text: PC-E1, the errata posted on the PC forum on 2012-07-13 ("Current Rulings/Errata" p739757: "the stealing of the
 * Charts is no longer optional"); the re-made release sheet (2012-07-18), the Master List and the PC card image print
 * it. The optional steal of the first 8.1 printing (as the PC website card list kept it to 2013) is 2281_32 (legacy
 * batch B41).
 */
public class Card1281_032 extends AbstractNormalEffect {
    public Card1281_032() {
        super(Side.LIGHT, 3, PlayCardZoneOption.ATTACHED, "Imperial Navigation Charts", Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_BLOCK_8_1, Rarity.V);
        setGameText("Deploy on a Nar Shaddaa battleground site. If you control three Nar Shaddaa locations or just won a battle (or initiated a Force drain) here, 'steal' this Effect (relocate to your side of table). Place in Used Pile if opponent controls three Nar Shaddaa locations. (Immune to Alter.)");
        setLore("Spies and informants gave Rebels vital data to plan strategic turnabouts, create local insurgencies, and hamper Imperial activities.");
        addImmuneToCardTitle(Title.Alter);
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.and(Filters.partOfSystem(Title.Nar_Shaddaa), Filters.battleground_site);
    }

    @Override
    protected Filter getGameTextValidTargetFilterToRemainAttachedTo(final SwccgGame game, final PhysicalCard self) {
        return Filters.location;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        return stealIsOptional() ? stealIfControlsThree(playerId, game, self, gameTextSourceCardId) : null;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        return stealIsOptional() ? stealIfWonBattleOrDrainedHere(playerId, game, effectResult, self, gameTextSourceCardId) : null;
    }

    /** PC-E1 (2012-07-13): the steal is not optional. The first 8.1 printing (2281_32): "may 'steal'". */
    protected boolean stealIsOptional() {
        return false;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        List<RequiredGameTextTriggerAction> actions = new LinkedList<RequiredGameTextTriggerAction>();
        String owner = self.getOwner();
        String opponent = game.getOpponent(owner);

        if (TriggerConditions.isTableChanged(game, effectResult)
                && GameConditions.controls(game, opponent, 3, Filters.partOfSystem(Title.Nar_Shaddaa))) {
            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            action.setSingletonTrigger(true);
            action.setText("Place in Used Pile");
            action.appendEffect(new PlaceCardInUsedPileFromTableEffect(action, self));
            actions.add(action);
        }
        if (!stealIsOptional()) {
            String playerId = owner;
            Filter here = Filters.here(self);
            if (!alreadyOnYourSideOfTable(self, playerId)
                    && ((TriggerConditions.isTableChanged(game, effectResult) && GameConditions.controls(game, playerId, 3, Filters.partOfSystem(Title.Nar_Shaddaa)))
                    || TriggerConditions.wonBattleAt(game, effectResult, playerId, here)
                    || TriggerConditions.forceDrainInitiatedBy(game, effectResult, playerId, here))) {
                RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
                action.setSingletonTrigger(true);
                action.setText("'Steal' Imperial Navigation Charts");
                action.appendEffect(stealToSideOfTable(action, self, playerId));
                actions.add(action);
            }
        }
        return actions.isEmpty() ? null : actions;
    }

    private List<TopLevelGameTextAction> stealIfControlsThree(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.LEGACY__IMPERIAL_NAVIGATION_CHARTS__STEAL;
        if (!alreadyOnYourSideOfTable(self, playerId)
                && GameConditions.controls(game, playerId, 3, Filters.partOfSystem(Title.Nar_Shaddaa))) {
            TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId, gameTextActionId);
            action.setText("'Steal' Imperial Navigation Charts");
            action.appendEffect(stealToSideOfTable(action, self, playerId));
            return Collections.singletonList(action);
        }
        return null;
    }

    private List<OptionalGameTextTriggerAction> stealIfWonBattleOrDrainedHere(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.LEGACY__IMPERIAL_NAVIGATION_CHARTS__STEAL;
        Filter here = Filters.here(self);
        if (!alreadyOnYourSideOfTable(self, playerId)
                && (TriggerConditions.wonBattleAt(game, effectResult, playerId, here)
                || TriggerConditions.forceDrainInitiatedBy(game, effectResult, playerId, here))) {
            OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, playerId, gameTextSourceCardId, gameTextActionId);
            action.setText("'Steal' Imperial Navigation Charts");
            action.appendEffect(stealToSideOfTable(action, self, playerId));
            return Collections.singletonList(action);
        }
        return null;
    }

    protected boolean alreadyOnYourSideOfTable(PhysicalCard self, String playerId) {
        return self.getZone() == Zone.SIDE_OF_TABLE;
    }

    protected RelocateCardToSideOfTableEffect stealToSideOfTable(final com.gempukku.swccgo.logic.timing.Action action, final PhysicalCard self, final String playerId) {
        return new RelocateCardToSideOfTableEffect(action, self, playerId);
    }
}
