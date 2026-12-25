package com.gempukku.swccgo.cards.set1108.dark;

import com.gempukku.swccgo.cards.evaluators.MultiplyEvaluator;
import com.gempukku.swccgo.cards.evaluators.OnTableEvaluator;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.modifiers.ForfeitModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotHaveForfeitValueReducedModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.TotalForceGenerationModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Den Of Thieves (V)
 * Text state: o (Original Virtual Set 8 slip (24 November 2004); docs/legacy-versions.md "Text states")
 * <p>
 * Protects your gamblers, information brokers, smugglers and spies, and each character plotting to kill Jabba lets you activate 3 more Force.
 */
public class Card1108_031o extends Card1108_031 {
    public Card1108_031o() {
        super();
        setGameText("Deploy on table. Your gamblers, smugglers, spies and information brokers are each forfeit +1 and their forfeit may not be reduced. When you activate Force, you may activate 3 additional Force for each character on table with \"plotting to kill Jabba\" in their lore. [Immune to Alter]");
        addImmuneToCardTitle(Title.Alter);
        setTextState(new TextState("1108_31", "Printed",
                "Original Virtual Set 8 slip (24 November 2004)",
                LocalDate.of(2004, 11, 24), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        Filter crew = Filters.and(Filters.your(self), Filters.or(Filters.gambler, Filters.information_broker, Filters.smuggler, Filters.spy));
        modifiers.add(new ForfeitModifier(self, crew, 1));
        modifiers.add(new MayNotHaveForfeitValueReducedModifier(self, crew));
        modifiers.add(new TotalForceGenerationModifier(self, new MultiplyEvaluator(3, new OnTableEvaluator(self, Filters.and(Filters.character, Filters.loreContains("plotting to kill Jabba")))), playerId));
        return modifiers;
    }
}
