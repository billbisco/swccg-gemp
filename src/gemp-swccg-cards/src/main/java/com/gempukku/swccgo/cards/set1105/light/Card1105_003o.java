package com.gempukku.swccgo.cards.set1105.light;

import com.gempukku.swccgo.cards.conditions.ArmedWithCondition;
import com.gempukku.swccgo.cards.conditions.PresentAtCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.evaluators.BaseEvaluator;
import com.gempukku.swccgo.logic.modifiers.CancelsGameTextOnSideOfLocationModifier;
import com.gempukku.swccgo.logic.modifiers.DeploysFreeToTargetModifier;
import com.gempukku.swccgo.logic.modifiers.DockingBayTransitFromCostModifier;
import com.gempukku.swccgo.logic.modifiers.DockingBayTransitFromForFreeModifier;
import com.gempukku.swccgo.logic.modifiers.DrawsBattleDestinyIfUnableToOtherwiseModifier;
import com.gempukku.swccgo.logic.modifiers.FiresForFreeModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Title: Bron Burs (V)
 * Text state: o (Original Virtual Set 5 slip (30 May 2003); docs/legacy-versions.md "Text states")
 * <p>
 * A blaster rifle also deploys free on him, and any weapon gives the immunity.
 */
public class Card1105_003o extends Card1105_003 {
    private static final Pattern TRANSIT = Pattern.compile("(?i)docking bay transit (?:to or )?from here (?:is free|requires \\+?(\\d+) Force)");

    public Card1105_003o() {
        super();
        setGameText("Where present, cancels Dark side site game text (except docking bay transit). Blaster rifle is a 'matching weapon' for Bron and deploys and fires for free. Draws one battle destiny if unable to otherwise. Immune to attrition < 4 while armed with a weapon.");
        setTextState(new TextState("1105_3", "Printed",
                "Original Virtual Set 5 slip (30 May 2003)",
                LocalDate.of(2003, 5, 30), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String opponent = game.getOpponent(self.getOwner());
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new DrawsBattleDestinyIfUnableToOtherwiseModifier(self, 1));
        modifiers.add(new CancelsGameTextOnSideOfLocationModifier(self, Filters.sameSite(self),
                new PresentAtCondition(self, Filters.site), opponent));
        // "(except docking bay transit)": what the Dark side text of the docking bay prints for it stays
        Filter samePrintedCost = Filters.and(Filters.sameSite(self), new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                return printedTransitCost(physicalCard) > 0;
            }
        });
        Filter printedFree = Filters.and(Filters.sameSite(self), new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                return printedTransitCost(physicalCard) == 0;
            }
        });
        Condition presentAtDockingBay = new PresentAtCondition(self, Filters.docking_bay);
        modifiers.add(new DockingBayTransitFromForFreeModifier(self, printedFree, presentAtDockingBay, opponent));
        modifiers.add(new DockingBayTransitFromCostModifier(self, samePrintedCost, presentAtDockingBay, new BaseEvaluator() {
            @Override
            public float evaluateExpression(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard dockingBay) {
                return printedTransitCost(dockingBay);
            }
        }, opponent));
        modifiers.add(new FiresForFreeModifier(self, Filters.and(Filters.blaster_rifle, Filters.attachedTo(self))));
        modifiers.add(new DeploysFreeToTargetModifier(self, Filters.and(Filters.your(self), Filters.blaster_rifle), self));
        modifiers.add(new ImmuneToAttritionLessThanModifier(self, new ArmedWithCondition(self, Filters.weapon), 4));
        return modifiers;
    }

    /** The Force the Dark side text prints for docking bay transit from that site: 0 if free, -1 if it prints nothing. */
    private static int printedTransitCost(PhysicalCard dockingBay) {
        String text = dockingBay.getBlueprint().getLocationDarkSideGameText();
        if (text == null)
            return -1;
        Matcher cost = TRANSIT.matcher(text);
        return !cost.find() ? -1 : cost.group(1) == null ? 0 : Integer.parseInt(cost.group(1));
    }
}
