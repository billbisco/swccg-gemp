package com.gempukku.swccgo.cards.set201.light;

import com.gempukku.swccgo.cards.AbstractDroid;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerGameEffect;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.PlaceCardInUsedPileFromTableEffect;
import com.gempukku.swccgo.logic.effects.PreventableCardEffect;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.PassthruEffect;
import com.gempukku.swccgo.logic.timing.results.AboutToLeaveTableResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set 1: R2-D2 (Artoo-Detoo) (V)
 * Text state: o1 (PC-E1; deploy 1) (docs/legacy-versions.md "Text states")
 */
public class Card201_006o1 extends AbstractDroid {
    public Card201_006o1() {
        super(Side.LIGHT, 2, 1, 1, 4, "R2-D2 (Artoo-Detoo)", Uniqueness.UNIQUE, ExpansionSet.SET_1, Rarity.V);
        setAlternateDestiny(5);
        setVirtualSuffix(true);
        setLore("Feisty. Loyal. Heroic. Insecure. Rebel spy. Excels at trouble. Incorrigible counterpart of a mindless philosopher. Has picked up a slight flutter. A bit eccentric.");
        setGameText("While aboard a starfighter, adds 2 to power, maneuver, and hyperspeed. While with a Scomp link, adds one [Light Side] icon here, and, once per game, if about to be lost, may place in Used Pile. Immune to Fire Extinguisher and Restraining Bolt.");
        addPersona(Persona.R2D2);
        addModelType(ModelType.ASTROMECH);
        addIcons(Icon.A_NEW_HOPE, Icon.NAV_COMPUTER, Icon.VIRTUAL_SET_1);
        addKeywords(Keyword.SPY);
        setTextState(new TextState("201_6", "PC-E1",
                "Players Committee \"Current Rulings and Errata\", 22 March 2020 (Tweak Set); the card image is of 12 May 2020",
                LocalDate.of(2020, 3, 22), LocalDate.of(2020, 10, 15)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        return Card201_006o2.modifiersWithScompLink(self);
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.R2D2_ARTOO_DETOO_V__PLACE_IN_USED_PILE;

        // While with a Scomp link, once per game, if about to be lost, may place in Used Pile.
        if ((TriggerConditions.isAboutToBeLostIncludingAllCardsSituation(game, effectResult, self)
                || TriggerConditions.isAboutToBeForfeitedToLostPile(game, effectResult, self))
                && GameConditions.isOncePerGame(game, self, gameTextActionId)
                && Card201_006o2.withScompLink(self).accepts(game, self)) {
            final PreventableCardEffect lossEffect = ((AboutToLeaveTableResult) effectResult).getPreventableCardEffect();
            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Place in Used Pile");
            action.setActionMsg("Place " + GameUtils.getCardLink(self) + " in Used Pile");
            action.appendUsage(
                    new OncePerGameEffect(action));
            action.appendEffect(
                    new PlaceCardInUsedPileFromTableEffect(action, self));
            action.appendEffect(
                    new PassthruEffect(action) {
                        @Override
                        protected void doPlayEffect(SwccgGame game) {
                            lossEffect.preventEffectOnCard(self);
                        }
                    });
            return Collections.singletonList(action);
        }
        return null;
    }
}
