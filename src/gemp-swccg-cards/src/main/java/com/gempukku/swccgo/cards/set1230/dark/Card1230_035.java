package com.gempukku.swccgo.cards.set1230.dark;

import com.gempukku.swccgo.cards.AbstractNormalEffect;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerPhaseEffect;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.PlayCardZoneOption;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.choose.DeployCardToTargetFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.ForfeitValueToUseWhenForfeitedModifier;
import com.gempukku.swccgo.logic.modifiers.ForfeitedToUsedPileModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Block 3
 * Type: Effect
 * Title: Inconsequential Losses
 */
public class Card1230_035 extends AbstractNormalEffect {
    public Card1230_035() {
        this(ExpansionSet.VIRTUAL_BLOCK_3);
    }

    /** For the Original Virtual printing, which prints the same text. */
    protected Card1230_035(ExpansionSet expansionSet) {
        super(Side.DARK, 5, PlayCardZoneOption.YOUR_SIDE_OF_TABLE, Title.Inconsequential_Losses, Uniqueness.UNIQUE, expansionSet, Rarity.V);
        setVirtualSuffix(true);
        setLore("With its superior numbers, the Empire knowingly sacrifices the safety of many units and weapons in order to preserve the greater war machine.");
        setGameText("Deploy on table. You may forfeit non-lightsaber weapons (using forfeit value = 3); place your just forfeited weapon in Used Pile. During your deploy phase, if you just deployed a vehicle or starship, may deploy a weapon (for free) on that vehicle or starship from Reserve Deck; reshuffle. (Immune to Alter.)");
        addIcons(Icon.DEATH_STAR_II);
        addImmuneToCardTitle(Title.Alter);
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new ForfeitValueToUseWhenForfeitedModifier(self,
                Filters.and(Filters.your(self), Filters.weapon, Filters.not(Filters.lightsaber)), 3));
        modifiers.add(new ForfeitedToUsedPileModifier(self, Filters.and(Filters.your(self), Filters.weapon)));
        return modifiers;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.LEGACY__INCONSEQUENTIAL_LOSSES_V__DEPLOY_WEAPON;
        if (GameConditions.isOnceDuringYourPhase(game, self, playerId, gameTextSourceCardId, gameTextActionId, Phase.DEPLOY)
                && TriggerConditions.justDeployed(game, effectResult, playerId, Filters.or(Filters.vehicle, Filters.starship))
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId)) {
            final PhysicalCard justDeployed = ((PlayCardResult) effectResult).getPlayedCard();
            if (justDeployed != null) {
                final OptionalGameTextTriggerAction deployWeapon = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
                deployWeapon.setText("Deploy a weapon for free");
                deployWeapon.setActionMsg("Deploy a weapon for free on " + GameUtils.getCardLink(justDeployed) + " from Reserve Deck");
                // "During your deploy phase, ... may deploy a weapon": once per deploy phase (Advanced Rulebook, the One Rule).
                deployWeapon.appendUsage(
                        new OncePerPhaseEffect(deployWeapon));
                deployWeapon.appendEffect(
                        new DeployCardToTargetFromReserveDeckEffect(deployWeapon, Filters.weapon, Filters.sameCardId(justDeployed), true, true));
                return Collections.singletonList(deployWeapon);
            }
        }
        return null;
    }
}
