package com.gempukku.swccgo.cards.set1106.dark;

import com.gempukku.swccgo.cards.conditions.CantSpotCondition;
import com.gempukku.swccgo.cards.conditions.PlayersTurnCondition;
import com.gempukku.swccgo.common.SpotOverride;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.AndCondition;
import com.gempukku.swccgo.logic.conditions.UnlessCondition;
import com.gempukku.swccgo.logic.modifiers.DeployCostToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.ForceDrainModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotBePlacedOutOfPlayModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotMoveModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.Effect;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Despair (V)
 * Text state: o1 (Original Virtual Set 6 slip (by 27 November 2007); docs/legacy-versions.md "Text states")
 * <p>
 * Opponent may not move during your whole turn, not only your battle phase.
 */
public class Card1106_032o1 extends Card1106_032 {
    public Card1106_032o1() {
        super();
        setGameText("Deploy on table. During your turn, while you have a frozen captive, opponent's cards may not move. At same site as Jabba's Prize, opponent's cards are deploy +1 and your Force drains are +2. My Favorite Decoration may not be placed out of play. [Immune to Alter]");
        setTextState(new TextState("1106_32", "PC-E1",
                "Players Committee sheet of Virtual Set 6, text of 14 September 2007",
                LocalDate.of(2007, 9, 14), LocalDate.of(2007, 12, 18)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        // 'Your' frozen captive is one you hold: a captive is owned by the opponent of the player holding it.
        Filter yourFrozenCaptive = Filters.and(Filters.opponents(self), Filters.frozenCaptive);
        Filter jabbasPrizeSite = Filters.sameSiteAs(self, SpotOverride.INCLUDE_CAPTIVE, Filters.Jabbas_Prize);

        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayNotMoveModifier(self, Filters.and(Filters.opponents(self), Filters.onTable),
                new AndCondition(new PlayersTurnCondition(playerId),
                        new UnlessCondition(new CantSpotCondition(self, SpotOverride.INCLUDE_CAPTIVE, yourFrozenCaptive)))));
        modifiers.add(new DeployCostToLocationModifier(self, Filters.and(Filters.opponents(self), Filters.or(Filters.character, Filters.starship, Filters.vehicle, Filters.weapon, Filters.device, Filters.Effect)), 1, jabbasPrizeSite));
        modifiers.add(new ForceDrainModifier(self, jabbasPrizeSite, 2, playerId));
        modifiers.add(new MayNotBePlacedOutOfPlayModifier(self, Filters.My_Favorite_Decoration));
        return modifiers;
    }
}
