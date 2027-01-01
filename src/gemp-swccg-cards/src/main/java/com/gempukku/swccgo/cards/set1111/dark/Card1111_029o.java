package com.gempukku.swccgo.cards.set1111.dark;

import com.gempukku.swccgo.logic.modifiers.UsedInterruptPlaysForFreeModifier;
import com.gempukku.swccgo.cards.AbstractImperial;
import com.gempukku.swccgo.cards.conditions.PresentAtCondition;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;
import com.gempukku.swccgo.logic.modifiers.SpecialFlagModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Sim Aloo (V)
 * Text state: o (Original Virtual Set 11 slip (24 December 2005); docs/legacy-versions.md "Text states")
 * <p>
 * While he is present at a battleground site, opponent must first use 2 Force to [upload] or [download]; your Used Interrupts play for free. No agendas and no influence.
 */
public class Card1111_029o extends AbstractImperial {
    public Card1111_029o() {
        super(Side.DARK, 1, 4, 3, 4, 6, "Sim Aloo", Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_ORIGINAL_SET_11, Rarity.V);
        setVirtualSuffix(true);
        
        setLore("Imperial council member. Senior political advisor to Emperor Palpatine. Never speaks. Like his master, shows remarkable patience and wisdom.");
        setGameText("While present at a battleground site, opponent must first use 2 Force to [upload] or [download]. The Used portion of your Interrupts play for free (any additional costs from other cards must still be paid). Immune to attrition < 4.");
        addIcons(Icon.DEATH_STAR_II);
        addKeywords(Keyword.IMPERIAL_COUNCIL_MEMBER);
        setTextState(new TextState("1111_29", "Printed",
                "Original Virtual Set 11 slip (24 December 2005)",
                LocalDate.of(2005, 12, 24), LocalDate.of(2006, 12, 4)));
    }





    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new SpecialFlagModifier(self, new PresentAtCondition(self, Filters.and(Filters.battleground, Filters.site)), ModifierFlag.LEGACY__RESERVE_DECK_SEARCHES_COST_TWO_FORCE, opponent));
        modifiers.add(new UsedInterruptPlaysForFreeModifier(self, Filters.your(self), null));
        modifiers.add(new ImmuneToAttritionLessThanModifier(self, 4));
        return modifiers;
    }
}
