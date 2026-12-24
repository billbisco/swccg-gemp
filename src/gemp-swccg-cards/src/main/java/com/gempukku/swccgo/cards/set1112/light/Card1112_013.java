package com.gempukku.swccgo.cards.set1112.light;

import com.gempukku.swccgo.cards.set1220.light.Card1220_138;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;

/**
 * Set: Virtual Set 12: Martyrs & Magistrates
 * Type: Epic Event
 * Title: It Is The Future You See
 */
public class Card1112_013 extends Card1220_138 {
    public Card1112_013() {
        super(5, ExpansionSet.VIRTUAL_ORIGINAL_SET_12);
        setGameText("If you deployed only 1 (non-[Coruscant], non-[Special Edition]) location, play this Epic Event instead of a Starting Interrupt. Deploy Battle Plan, Do, Or Do Not, and an [Immune to Alter] Effect from Reserve Deck. Insert cards and your [Permanent Weapon] and [Maintenance] cards are lost. You go first. Choose one: Jedi: Deploy on table. At start of your turn, turn all cards here face up. During your turn, may use 1 Force for each card stacked here to stack a card from hand face up here. Instead of using X Force, may turn X cards here face down. Agent of Evil: Take Luke and a site into hand from Reserve Deck. Deploy on opponent's side of table; their total battle and duel destiny is +3.");
    }

    @Override
    protected Filter getExcludedStartingLocationFilter() {
        return Filters.or(Icon.CORUSCANT, Icon.SPECIAL_EDITION);
    }

    @Override
    protected Filter getCardsLostByBothPlayersFilter() {
        return INSERT_PRINTING;
    }

    @Override
    protected int getAgentOfEvilBonus() {
        return 3;
    }
}
