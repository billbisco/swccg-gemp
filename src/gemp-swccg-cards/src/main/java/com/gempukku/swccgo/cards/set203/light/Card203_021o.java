package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.cards.AbstractCapitalStarship;
import com.gempukku.swccgo.cards.AbstractPermanentAboard;
import com.gempukku.swccgo.cards.AbstractPermanentPilot;
import com.gempukku.swccgo.cards.evaluators.OnTableEvaluator;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.InBattleCondition;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.TotalBattleDestinyModifier;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 3
 * Type: Starship
 * Subtype: Capital
 * Title: Wild Karrde
 * Text state: o (as first published; docs/legacy-versions.md "Text states")
 * <p>
 * Deploy cost 5 (now 3).
 */
public class Card203_021o extends AbstractCapitalStarship {
    public Card203_021o() {
        super(Side.LIGHT, 2, 5, 3, 4, null, 5, 6, Title.Wild_Karrde, Uniqueness.UNIQUE, ExpansionSet.SET_3, Rarity.V);
        setGameText("May add 3 pilots and 6 passengers. Permanent pilot provides ability of 2. During battle, your total battle destiny is +1 for each smuggler aboard. Deploys and moves like a starfighter. Immune to attrition < 5.");
        addIcons(Icon.PILOT, Icon.NAV_COMPUTER, Icon.INDEPENDENT, Icon.SCOMP_LINK, Icon.VIRTUAL_SET_3);
        addModelType(ModelType.MODIFIED_ACTION_VI_FREIGHTER);
        setPilotCapacity(3);
        setPassengerCapacity(6);
        setTextState(new TextState("203_21", "Printed",
                "PC card image uploaded by 8 July 2018 (Holotable 022435b); Virtual Set 3 released 4 December 2015",
                LocalDate.of(2015, 12, 4), LocalDate.of(2020, 5, 12)));
    }

    @Override
    protected List<? extends AbstractPermanentAboard> getGameTextPermanentsAboard() {
        return Collections.singletonList(new AbstractPermanentPilot(2) {});
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();

        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new TotalBattleDestinyModifier(self, new InBattleCondition(self),
                new OnTableEvaluator(self, Filters.and(Filters.smuggler, Filters.aboard(self))), playerId));
        modifiers.add(new ImmuneToAttritionLessThanModifier(self, 5));
        return modifiers;
    }

    @Override
    public boolean isDeploysLikeStarfighter() {
        return true;
    }

    @Override
    public boolean isMovesLikeStarfighter() {
        return true;
    }
}
