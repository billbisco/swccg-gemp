package com.gempukku.swccgo.cards.set1103.light;

import com.gempukku.swccgo.cards.AbstractDroid;
import com.gempukku.swccgo.cards.conditions.AtCondition;
import com.gempukku.swccgo.cards.conditions.CardsInHandEqualToOrMoreThanCondition;
import com.gempukku.swccgo.cards.conditions.InBattleWithCondition;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.AndCondition;
import com.gempukku.swccgo.logic.conditions.NotCondition;
import com.gempukku.swccgo.logic.modifiers.HyperspeedModifier;
import com.gempukku.swccgo.logic.modifiers.ManeuverModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotBePlacedInUsedPileModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotBeTargetedByWeaponsModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotCancelDestinyDrawsModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: R2-D2 (Artoo-Detoo) (V)
 * Text state: o (Original Virtual Set 3 slip (by 4 February 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Deploy 1. With C-3PO in battle at a site, your destiny draws may not be canceled.
 */
public class Card1103_016o extends AbstractDroid {
    public Card1103_016o() {
        super(Side.LIGHT, 2, 1, 1, 4, "R2-D2 (Artoo-Detoo)", Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_ORIGINAL_SET_3, Rarity.V);
        setAlternateDestiny(5);
        setVirtualSuffix(true);
        setLore("Feisty. Loyal. Heroic. Insecure. Rebel spy. Excels at trouble. Incorrigible counterpart of a mindless philosopher. Has picked up a slight flutter. A bit eccentric.");
        setGameText("When in battle at a site with C-3PO, may not be targeted by weapons and your destiny draws may not be canceled. Adds 3 to power, maneuver, and hyperspeed of any starfighter he is aboard. Opponent may not place cards in your Used Pile while you have fewer than 13 cards in hand.");
        addPersona(Persona.R2D2);
        addModelType(ModelType.ASTROMECH);
        addIcons(Icon.NAV_COMPUTER, Icon.A_NEW_HOPE);
        addKeywords(Keyword.SPY);
        setTextState(new TextState("1103_16", "Printed",
                "Original Virtual Set 3 slip (by 4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        Filter starfighterAboard = Filters.and(Filters.starfighter, Filters.hasAboard(self));

        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayNotBeTargetedByWeaponsModifier(self, new AndCondition(new InBattleWithCondition(self, Filters.C3PO), new AtCondition(self, Filters.site))));
        modifiers.add(new MayNotCancelDestinyDrawsModifier(self, new AndCondition(new InBattleWithCondition(self, Filters.C3PO), new AtCondition(self, Filters.site)), playerId, null));
        modifiers.add(new PowerModifier(self, starfighterAboard, 3));
        modifiers.add(new ManeuverModifier(self, starfighterAboard, 3));
        modifiers.add(new HyperspeedModifier(self, starfighterAboard, 3));
        modifiers.add(new MayNotBePlacedInUsedPileModifier(self, Filters.inHand(playerId),
                new NotCondition(new CardsInHandEqualToOrMoreThanCondition(playerId, 13))));
        return modifiers;
    }
}
