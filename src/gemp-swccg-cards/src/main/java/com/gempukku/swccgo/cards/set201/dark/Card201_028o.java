package com.gempukku.swccgo.cards.set201.dark;

import com.gempukku.swccgo.cards.AbstractNormalEffect;
import com.gempukku.swccgo.cards.conditions.GameTextModificationCondition;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.PlayCardZoneOption;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.SpotOverride;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.conditions.NotCondition;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.modifiers.DeployCostToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.ForceDrainModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotBePlacedOutOfPlayModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 1
 * Type: Effect
 * Title: Despair
 * Text state: o (Printed; docs/legacy-versions.md "Text states")
 * <p>
 * Original text: opponent loses 1 Force for each character you capture; looks for Jabba's Prize; no total power bonus.
 */
public class Card201_028o extends AbstractNormalEffect {
    public Card201_028o() {
        super(Side.DARK, 6, PlayCardZoneOption.YOUR_SIDE_OF_TABLE, Title.Despair, Uniqueness.UNIQUE, ExpansionSet.SET_1, Rarity.V);
        setVirtualSuffix(true);
        setLore("The carbonite froze more than just Han's body.");
        setGameText("Deploy on table. Opponent's characters deploy +1 to same site as Jabba's Prize. When you capture a character, opponent loses 1 Force. Your Force drains at same battleground site as Jabba's Prize are +1. My Favorite Decoration may not be placed out of play. [Immune to Alter.]");
        addIcons(Icon.CLOUD_CITY, Icon.VIRTUAL_SET_1);
        addImmuneToCardTitle(Title.Alter);
        setTextState(new TextState("201_28", "Printed",
                "PC card image, 8 July 2018 (Holotable 022435b), the earliest found",
                LocalDate.of(2018, 7, 8), LocalDate.of(2020, 3, 22)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        Filter sameSiteAsJabbasPrize = Filters.sameSiteAs(self, SpotOverride.INCLUDE_CAPTIVE, Filters.Jabbas_Prize);
        Condition targetTheMythrolCondition = new GameTextModificationCondition(self, ModifyGameTextType.THE_MYTHROL__DESPAIR_V_TARGETS_THE_MYTHROL_INSTEAD_OF_JABBAS_PRIZE);
        Filter sameSiteAsTheMythrol = Filters.sameSiteAs(self, SpotOverride.INCLUDE_CAPTIVE, Filters.title("The Mythrol"));

        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new DeployCostToLocationModifier(self, Filters.and(Filters.opponents(self), Filters.character), new NotCondition(targetTheMythrolCondition), 1, sameSiteAsJabbasPrize));
        modifiers.add(new DeployCostToLocationModifier(self, Filters.and(Filters.opponents(self), Filters.character), targetTheMythrolCondition, 1, sameSiteAsTheMythrol));
        modifiers.add(new ForceDrainModifier(self, Filters.and(Filters.battleground_site, sameSiteAsJabbasPrize), new NotCondition(targetTheMythrolCondition), 1, playerId));
        modifiers.add(new ForceDrainModifier(self, Filters.and(Filters.battleground_site, sameSiteAsTheMythrol), targetTheMythrolCondition, 1, playerId));
        modifiers.add(new MayNotBePlacedOutOfPlayModifier(self, Filters.My_Favorite_Decoration));
        return modifiers;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        // When you capture a character, opponent loses 1 Force.
        if (TriggerConditions.captured(game, effectResult, self.getOwner(), Filters.character)) {
            final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            action.setText("Make opponent lose 1 Force");
            action.appendEffect(
                    new LoseForceEffect(action, game.getOpponent(self.getOwner()), 1));
            return Collections.singletonList(action);
        }
        return null;
    }
}
