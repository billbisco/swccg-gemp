package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_043_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "221_43");
                    put("destiny", "221_66");
                    put("luke", "9_24");
                    put("obi", "1_21");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("levitation", "5_160");
                    put("beaten", "5_163");
                    put("strike", "5_135");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void AJedisFuryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("A Jedi's Fury", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_21);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void AJedisFuryAddsTwoToPowerOfJediForRemainderOfTurnOnlyWithHisDestinyOnTable() {
        for (boolean table : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            if (table)
                scn.MoveCardsToSideOfTable(scn.GetLSCard("destiny"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("rebel"));
            scn.MoveCardsToLSHand(scn.GetLSCard("card"));
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(table, scn.LSCardPlayAvailable(scn.GetLSCard("card")));
        }
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("destiny"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int power = scn.GetPower(scn.GetLSCard("luke"));
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertEquals(power + 2, scn.GetPower(scn.GetLSCard("luke")));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertEquals(power, scn.GetPower(scn.GetLSCard("luke")));
    }

    @Test
    public void AJedisFuryCancelsGameTextOfDarkJediWithLukeForRemainderOfTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("destiny"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("card"), "ancel");
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("vader").isGameTextCanceled());
        scn.SkipToPhase(Phase.DRAW);
        scn.SkipToPhase(Phase.ACTIVATE);
        assertFalse(scn.GetDSCard("vader").isGameTextCanceled());
    }
}
