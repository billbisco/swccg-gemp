package com.gempukku.swccgo.cards.set1108.dark;

import com.gempukku.swccgo.cards.AbstractCapitalStarship;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.LegacyLadyValarian;
import com.gempukku.swccgo.cards.conditions.DuringBattleAtCondition;
import com.gempukku.swccgo.cards.conditions.HasAboardCondition;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.choose.DeployCardToLocationFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionModifier;
import com.gempukku.swccgo.logic.modifiers.MayDeployOtherCardsAsReactToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Jabba's Space Cruiser (V)
 * Text state: o (Original Virtual Set 8 slip (24 November 2004); docs/legacy-versions.md "Text states")
 * <p>
 * Deploy cost 3; the 'react' is only to a battle; Jabba must be aboard for the immunity.
 */
public class Card1108_039o extends AbstractCapitalStarship {
    public Card1108_039o() {
        super(Side.DARK, 2, 3, 5, 5, null, 4, 6, Title.Jabbas_Space_Cruiser, Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_ORIGINAL_SET_8, Rarity.V);
        setVirtualSuffix(true);
        setLore("Flying fortress of Jabba Desilijic Tiure. Reaches speeds of 800 kph in atmosphere. The crime lord installed hidden gunports as an unpleasant surprise for would-be pirates.");
        setGameText("May add 2 alien pilots and 6 passengers. When opponent initiates battle at same system, you may deploy as a 'react' (for free) with an Independent starship (and a pilot if that ship is unpiloted) from hand and/or Reserve Deck. Immune to attrition while Jabba aboard.");
        addIcons(Icon.INDEPENDENT, Icon.NAV_COMPUTER, Icon.SCOMP_LINK, Icon.SPECIAL_EDITION);
        addModelType(ModelType.UBRIKKIAN_LUXURY_SPACE_YACHT);
        addKeywords(Keyword.CRUISER);
        setPilotCapacity(2);
        setPassengerCapacity(6);
        setTextState(new TextState("1108_39", "Printed",
                "Original Virtual Set 8 slip (24 November 2004)",
                LocalDate.of(2004, 11, 24), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected Filter getGameTextValidPilotFilter(String playerId, SwccgGame game, PhysicalCard self) {
        return Filters.alien;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new ImmuneToAttritionModifier(self, new HasAboardCondition(self, LegacyLadyValarian.jabba(self))));
        modifiers.add(new MayDeployOtherCardsAsReactToLocationModifier(self, "Deploy Independent starship as a react", new DuringBattleAtCondition(Filters.here(self)), self.getOwner(),
                Filters.and(Filters.your(self), Icon.INDEPENDENT, Filters.starship), Filters.here(self), -100));
        return modifiers;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggersEvenIfUnpiloted(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.OVS__JABBAS_SPACE_CRUISER__DEPLOY_INDEPENDENT;
        Filter here = Filters.here(self);
        if (TriggerConditions.mayReactToBattleAt(game, effectResult, playerId, here)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId, true)) {
            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Deploy Independent starship as a 'react'");
            action.appendEffect(
                    new DeployCardToLocationFromReserveDeckEffect(action, Filters.and(Filters.your(self), Icon.INDEPENDENT, Filters.starship), here, true, true, true));
            return Collections.singletonList(action);
        }
        return null;
    }
}
