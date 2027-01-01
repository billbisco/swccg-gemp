package com.gempukku.swccgo.cards.set1107.dark;

import com.gempukku.swccgo.cards.AbstractAlien;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.cards.evaluators.MultiplyEvaluator;
import com.gempukku.swccgo.cards.evaluators.OnTableEvaluator;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.AddsPowerToPilotedBySelfModifier;
import com.gempukku.swccgo.logic.modifiers.DrawsBattleDestinyIfUnableToOtherwiseModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import com.gempukku.swccgo.logic.modifiers.KeywordModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Prince Xizor (V)
 * Text state: o (Original Virtual Set 7 slip (16 July 2004); docs/legacy-versions.md "Text states")
 * <p>
 * Deploy cost 3; your Black Sun agents at sites draw a battle destiny if unable to otherwise; immune to attrition < twice the number of Black Sun agents on table.
 */
public class Card1107_018o extends AbstractAlien {
    public Card1107_018o() {
        this(ExpansionSet.VIRTUAL_ORIGINAL_SET_7);
    }

    /** For the Original Virtual printing, which prints the same text. */
    protected Card1107_018o(ExpansionSet expansionSet) {
        super(Side.DARK, 1, 3, 5, 3, 6, Title.Xizor, Uniqueness.UNIQUE, expansionSet, Rarity.V);
        setVirtualSuffix(true);
        setLore("Falleen gangster and leader. Black Sun agent. Dark Prince of the Black Sun crime syndicate. Fortifies his personal defenses with information gathered by his agents.");
        setGameText("[Pilot] 2. Your unique smugglers, gamblers, thieves, gangsters, and information brokers are Black Sun agents. Your Black Sun agents at sites may draw one battle destiny if unable to otherwise. Once per turn, may [upload] Unexpected Interruption. Immune to attrition < 2X, where X = the number of Black Sun agents on table.");
        addIcons(Icon.REFLECTIONS_II, Icon.PILOT, Icon.WARRIOR);
        addKeywords(Keyword.GANGSTER, Keyword.LEADER, Keyword.BLACK_SUN_AGENT);
        setSpecies(Species.FALLEEN);
        setTextState(new TextState("1107_18", "Printed",
                "Original Virtual Set 7 slip (16 July 2004)",
                LocalDate.of(2004, 7, 16), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new AddsPowerToPilotedBySelfModifier(self, 2));
        modifiers.add(new DrawsBattleDestinyIfUnableToOtherwiseModifier(self, Filters.and(Filters.your(self), Filters.Black_Sun_agent, Filters.at(Filters.site)), 1));
        modifiers.add(new KeywordModifier(self, Filters.and(Filters.your(self), Filters.unique, Filters.or(Filters.gambler, Filters.gangster, Filters.information_broker, Filters.smuggler, Filters.thief)), Keyword.BLACK_SUN_AGENT));
        modifiers.add(new ImmuneToAttritionLessThanModifier(self, new MultiplyEvaluator(2, new OnTableEvaluator(self, Filters.Black_Sun_agent))));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();
        GameTextActionId gameTextActionId = GameTextActionId.OVS__PRINCE_XIZOR__TAKE_UNEXPECTED_INTERRUPTION;

        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.canTakeCardsIntoHandFromReserveDeck(game, playerId, self, gameTextActionId)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Take Unexpected Interruption into hand");
            action.appendUsage(
                    new OncePerTurnEffect(action));
            action.appendEffect(
                    new TakeCardIntoHandFromReserveDeckEffect(action, playerId, Filters.title("Unexpected Interruption"), true));
            actions.add(action);
        }
        return actions;
    }
}
