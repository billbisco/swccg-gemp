package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.cards.conditions.GameTextModificationCondition;
import com.gempukku.swccgo.cards.conditions.PlayCardOptionIdCondition;
import com.gempukku.swccgo.cards.evaluators.AddEvaluator;
import com.gempukku.swccgo.cards.evaluators.ConditionEvaluator;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.evaluators.Evaluator;
import com.gempukku.swccgo.logic.modifiers.IconModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Premiere
 * Title: Ellorrs Madak
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Ellorrs Madak]] and its image (Premiere-L-ellorrsmadak-decipher-archive.gif); superseded by Decipher's Glossary Version 2.0 errata (November 1998).
 * As printed it says "any" character, so it may also deploy on an opponent's character (as the printed Ket Maliss and Sai'torr Kal Fas), and it adds power only to a starship that character pilots; the errata limits it to your own character and adds to anything piloted.
 * Otherwise this state plays as the bare card (Card1_049).
 */
public class Card1_049o extends Card1_049 {
    public Card1_049o() {
        super();
        setGameText("Deploy on any non-pilot character (except droids) to give that character pilot [Pilot] skill. Adds 2 to power of any starship that character pilots. OR Deploy on any pilot. Adds 1 to power of any starship that character pilots. (Immune to Alter.)");
        setTextState(new TextState("1_49", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        if (playCardOptionId == PlayCardOptionId.PLAY_CARD_OPTION_1) {
            return Filters.and(Filters.character, Filters.not(Filters.or(Filters.pilot, Filters.droid)));
        }
        else if (playCardOptionId == PlayCardOptionId.PLAY_CARD_OPTION_2) {
            return Filters.and(Filters.character, Filters.pilot);
        }
        return Filters.none;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        Condition playCardOptionId1 = new PlayCardOptionIdCondition(self, PlayCardOptionId.PLAY_CARD_OPTION_1);
        Condition playCardOptionId2 = new PlayCardOptionIdCondition(self, PlayCardOptionId.PLAY_CARD_OPTION_2);
        Filter pilotedStarship = Filters.and(Filters.starship, Filters.hasPiloting(self.getAttachedTo()));
        Evaluator evaluator = new ConditionEvaluator(0, 2, new GameTextModificationCondition(self, ModifyGameTextType.ELLORRS_MADAK__ADDITIONAL_2_TO_POWER_BONUS));

        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new IconModifier(self, self.getAttachedTo(), playCardOptionId1, Icon.PILOT));
        modifiers.add(new PowerModifier(self, pilotedStarship, playCardOptionId1, new AddEvaluator(2, evaluator)));
        modifiers.add(new PowerModifier(self, pilotedStarship, playCardOptionId2, new AddEvaluator(1, evaluator)));
        return modifiers;
    }
}
