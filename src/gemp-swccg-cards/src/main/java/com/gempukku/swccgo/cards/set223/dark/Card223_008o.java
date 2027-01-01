package com.gempukku.swccgo.cards.set223.dark;

import com.gempukku.swccgo.cards.AbstractSystem;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.FlipCardEffect;
import com.gempukku.swccgo.logic.modifiers.CancelsGameTextModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToTitleModifier;
import com.gempukku.swccgo.logic.modifiers.LimitForceLossFromCardModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 23
 * Type: Location
 * Title: Bespin
 * Text state: o (Printed; docs/legacy-versions.md "Text states")
 * <p>
 * Original text: flips This Deal Is Getting Worse All The Time with Dark Deal, cancels opponent's Admiral's Orders, and
 * is immune to Revolution. The end date is an upper bound (GEMP changed by 7 December 2025).
 * Superseded by the Players Committee errata sheet (8 December 2025).
 */
public class Card223_008o extends AbstractSystem {
    public Card223_008o() {
        super(Side.DARK, Title.Bespin, 6, ExpansionSet.SET_23, Rarity.V);
        setLocationDarkSideGameText("If you occupy and Dark Deal on table, flip This Deal Is Getting Worse All The Time. Immune to Revolution.");
        setLocationLightSideGameText("You lose no more than 2 Force to Cloud City Occupation. Game text of opponent's Admiral's Orders is canceled.");
        addIcon(Icon.DARK_FORCE, 2);
        addIcon(Icon.LIGHT_FORCE, 1);
        addIcons(Icon.SPECIAL_EDITION, Icon.PLANET, Icon.VIRTUAL_SET_23);
        setVirtualSuffix(true);
        setTextState(new TextState("223_8", "Printed",
                "PC card image, 20 July 2024 (Holotable 335d47f)",
                LocalDate.of(2024, 7, 20), LocalDate.of(2025, 12, 8)));
    }

    @Override
    protected List<Modifier> getGameTextLightSideWhileActiveModifiers(String playerOnLightSideOfLocation, SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new CancelsGameTextModifier(self, Filters.and(Filters.opponents(playerOnLightSideOfLocation), Filters.Admirals_Order)));
        modifiers.add(new LimitForceLossFromCardModifier(self, Filters.Cloud_City_Occupation, 2, playerOnLightSideOfLocation));
        return modifiers;
    }

    @Override
    protected List<Modifier> getGameTextDarkSideWhileActiveModifiers(String playerOnDarkSideOfLocation, SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new ImmuneToTitleModifier(self, Title.Revolution));
        return modifiers;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextDarkSideRequiredAfterTriggers(String playerOnDarkSideOfLocation, SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        if (TriggerConditions.isTableChanged(game, effectResult)
                && GameConditions.occupies(game, playerOnDarkSideOfLocation, self)
                && GameConditions.canSpot(game, self, Filters.Dark_Deal)
                && GameConditions.canSpot(game, self, Filters.This_Deal_Is_Getting_Worse_All_The_Time)){

            PhysicalCard thisDeal = Filters.findFirstActive(game, self, Filters.This_Deal_Is_Getting_Worse_All_The_Time);
            
            if (GameConditions.canBeFlipped(game, thisDeal)) {
                final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
                // Build action using common utility
                action.appendEffect(new FlipCardEffect(action, thisDeal));
                return Collections.singletonList(action);
            }
        }
        return null;
    }

}
