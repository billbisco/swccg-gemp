package com.gempukku.swccgo.cards.set1116.dark;

import com.gempukku.swccgo.logic.conditions.NoOpponentCondition;
import com.gempukku.swccgo.cards.AbstractDefensiveShield;
import com.gempukku.swccgo.cards.conditions.OccupiesCondition;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.PlayCardZoneOption;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.conditions.OrCondition;
import com.gempukku.swccgo.logic.modifiers.LimitForceLossFromForceDrainModifier;
import com.gempukku.swccgo.logic.modifiers.LimitForceLossFromInsertCardModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Set 16: Revenge Of The Sith
 * Type: Defensive Shield
 * Title: Resistance (V)
 */
public class Card1116_063 extends AbstractDefensiveShield {
    public Card1116_063() {
        this(ExpansionSet.VIRTUAL_ORIGINAL_SET_16);
    }

    /** The same shield as a later sheet printed it (Virtual Shields 1200_23). */
    protected Card1116_063(ExpansionSet expansionSet) {
        super(Side.DARK, 4, PlayCardZoneOption.YOUR_SIDE_OF_TABLE, Title.Resistance, expansionSet, Rarity.V);
        setVirtualSuffix(true);
        setLore("Oola had to choose between giving in to Jabba's constant advances or resisting him and inciting his wrath.");
        setGameText("Plays on table. While you occupy at least 3 battlegrounds or opponent occupies no battlegrounds, you lose no more than 2 Force from each Force drain or 'insert' card.");
        addIcons(Icon.JABBAS_PALACE);
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        Condition condition = new OrCondition(new OccupiesCondition(playerId, 3, Filters.battleground),
                new NoOpponentCondition(game, playerId, opponent -> new OccupiesCondition(opponent, Filters.battleground)));

        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new LimitForceLossFromForceDrainModifier(self, condition, 2, playerId));
        modifiers.add(new LimitForceLossFromInsertCardModifier(self, condition, 2, playerId));
        return modifiers;
    }
}
