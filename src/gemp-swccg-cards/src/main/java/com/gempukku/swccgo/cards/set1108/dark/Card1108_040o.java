package com.gempukku.swccgo.cards.set1108.dark;

import com.gempukku.swccgo.cards.AbstractAlien;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerGameEffect;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.modifiers.DeployCostModifier;
import com.gempukku.swccgo.logic.modifiers.DrawsBattleDestinyIfUnableToOtherwiseModifier;
import com.gempukku.swccgo.logic.modifiers.ForfeitModifier;
import com.gempukku.swccgo.logic.modifiers.IgnoresLocationDeploymentRestrictionsWhenDeployingToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotBeCoveredByHothEnergyShieldModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: J'Quille (V)
 * Text state: o (Original Virtual Set 8 slip (24 November 2004); docs/legacy-versions.md "Text states")
 * <p>
 * Power 4, deploy 2; the shield rules stay off at his site, other Whiphids are deploy -2 and forfeit +2, and he draws a battle destiny if unable to otherwise.
 */
public class Card1108_040o extends AbstractAlien {
    public Card1108_040o() {
        this(ExpansionSet.VIRTUAL_ORIGINAL_SET_8);
    }

    /** For the other printings of this card. */
    protected Card1108_040o(ExpansionSet expansionSet) {
        super(Side.DARK, 2, 2, 4, 1, 4, Title.Jquille, Uniqueness.UNIQUE, expansionSet, Rarity.V);
        setVirtualSuffix(true);
        setLore("Whiphid spy in league with Lady Valarian. Yearns for battle. Enjoys hearing the screams of his victims. Plotting to kill Jabba.");
        setGameText("\"Hoth Shield Rules\" are ignored when he deploys and at his location. Other Whiphids are deploy -2 and forfeit +2. Once per game when deployed to a site, opponent loses 1 Force for each Light Side character there. Draws one battle destiny if unable to otherwise.");
        setSpecies(Species.WHIPHID);
        addIcons(Icon.WARRIOR, Icon.JABBAS_PALACE);
        addKeywords(Keyword.SPY);
        setTextState(new TextState("1108_40", "Printed",
                "Original Virtual Set 8 slip (24 November 2004)",
                LocalDate.of(2004, 11, 24), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextAlwaysOnModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new IgnoresLocationDeploymentRestrictionsWhenDeployingToLocationModifier(self, self, Filters.shielded_location));
        return modifiers;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<RequiredGameTextTriggerAction> actions = new LinkedList<RequiredGameTextTriggerAction>();
        if (TriggerConditions.justDeployedToLocation(game, effectResult, self, Filters.site)) {
            PhysicalCard site = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), self);
            
            GameTextActionId gameTextActionId = GameTextActionId.LEGACY__JQUILLE_V__DEPLOY_TO_SITE;
            String opponent = game.getOpponent(self.getOwner());
            int num = !GameConditions.isOncePerGame(game, self, gameTextActionId) ? 0 :
                    Filters.countActive(game, self, Filters.and(Filters.character, Filters.ofSideCalled(self, Side.LIGHT), Filters.here(self)));
            if (num > 0) {
                final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
                action.setText("Opponent loses " + num + " Force");
                action.appendUsage(
                        new OncePerGameEffect(action));
                action.appendEffect(
                        new LoseForceEffect(action, opponent, num));
                actions.add(action);
            }
        }
        return actions;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayNotBeCoveredByHothEnergyShieldModifier(self, Filters.sameSite(self)));
        modifiers.add(new DeployCostModifier(self, Filters.and(Filters.other(self), Filters.Whiphid), -2));
        modifiers.add(new ForfeitModifier(self, Filters.and(Filters.other(self), Filters.Whiphid), 2));
        modifiers.add(new DrawsBattleDestinyIfUnableToOtherwiseModifier(self, 1));
        return modifiers;
    }
}
