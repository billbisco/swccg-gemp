package com.gempukku.swccgo.cards.set1109.light;

import com.gempukku.swccgo.cards.AbstractNormalEffect;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.PlayCardZoneOption;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.CancelCardsOnTableEffect;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.effects.ReduceForceLossEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Entrenchment (V)
 * Text state: o (Original Virtual Set 9 slip (May 2005); docs/legacy-versions.md "Text states")
 * <p>
 * A different card: deploys on table, cancels Imperial Atrocity, and lets you lose Force equal to the Light Side icons instead of to a Force drain.
 */
public class Card1109_008o extends AbstractNormalEffect {
    public Card1109_008o() {
        super(Side.LIGHT, 4, PlayCardZoneOption.YOUR_SIDE_OF_TABLE, Title.Entrenchment, Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_ORIGINAL_SET_9, Rarity.V);
        setVirtualSuffix(true);
        setLore("As the Empire advances, Rebels retreat to fortified positions to marshal their resources and redeploy the troops.");
        setGameText("Deploy on table. Imperial Atrocity is canceled. Whenever opponent Force drains, if you control two battlegrounds (a site and a system), or Jedi Test 1 completed, you may lose Force equal to the number of Light Side icons at that location instead of losing Force to the Force drain. [Immune to Alter]");
        addImmuneToCardTitle(Title.Alter);
        
        addIcons(Icon.SPECIAL_EDITION);
        setTextState(new TextState("1109_8", "Printed",
                "Original Virtual Set 9 slip (May 2005)",
                LocalDate.of(2005, 5, 1), LocalDate.of(2006, 12, 4)));
    }





    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(final SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<RequiredGameTextTriggerAction> actions = new LinkedList<RequiredGameTextTriggerAction>();
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        final Collection<PhysicalCard> atrocity = Filters.filterActive(game, self, Filters.title("Imperial Atrocity"));
        GameTextActionId id1 = GameTextActionId.OTHER_CARD_ACTION_1;
        if (TriggerConditions.isTableChanged(game, effectResult) && !atrocity.isEmpty()) {
            final RequiredGameTextTriggerAction action1 = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, id1);
            action1.setText("Cancel Imperial Atrocity");
            action1.appendEffect(
                    new CancelCardsOnTableEffect(action1, atrocity));
            actions.add(action1);
        }
        return actions;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, final SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<OptionalGameTextTriggerAction> actions = new LinkedList<OptionalGameTextTriggerAction>();
        final PhysicalCard drained = game.getGameState().getForceDrainState() == null ? null : game.getGameState().getForceDrainState().getLocation();
        final int icons = drained == null ? 0 : (int) game.getModifiersQuerying().getForceIconCount(game.getGameState(), self, drained, Icon.LIGHT_FORCE);
        GameTextActionId id2 = GameTextActionId.OTHER_CARD_ACTION_2;
        if (drained != null && TriggerConditions.isAboutToLoseForceFromForceDrainAt(game, effectResult, playerId, Filters.any) && (GameConditions.controls(game, playerId, Filters.battleground_site) && GameConditions.controls(game, playerId, Filters.battleground_system) || GameConditions.canSpot(game, self, Filters.and(Filters.Jedi_Test_1, Filters.completed_Jedi_Test)))) {
            final OptionalGameTextTriggerAction action2 = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, id2);
            action2.setText("Lose Force equal to Light Side icons instead");
            action2.appendEffect(
                    new ReduceForceLossEffect(action2, playerId, 0, 0, true));
            action2.appendEffect(
                    new LoseForceEffect(action2, playerId, icons));
            actions.add(action2);
        }
        return actions;
    }
}
