package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Palejo Reshad */
public class Card_6_031o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "6_31o");
                    put("xwing", "1_146");
                    put("speeder", "1_149");
                    put("yavin", "1_135");
                    put("chamber", "6_81");
                    put("han", "1_11");
                    put("corellian", "2_6");
                    put("luke", "1_19");
                    put("corellia", "2_61");
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void PalejoReshadPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Palejo Reshad", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.CORELLIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void PalejoReshadPrintedAddsTwoToPowerOfStarshipHePilotsOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("card"));
        assertEquals(3 + 2, scn.GetPower(scn.GetLSCard("xwing")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("speeder"));
        scn.BoardAsPilot(scn.GetLSCard("speeder"), scn.GetLSCard("card"));
        assertEquals(1, scn.GetPower(scn.GetLSCard("speeder")));
    }

    @Test
    public void PalejoReshadPrintedAddsOneToPowerAndForfeitOfYourCorelliansOrTwoIfNonUniqueWhileAtAudienceChamber() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("chamber"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("han"), scn.GetLSCard("corellian"), scn.GetLSCard("luke"));
        int han = scn.GetPower(scn.GetLSCard("han"));
        int hanForfeit = scn.GetForfeit(scn.GetLSCard("han"));
        int corellian = scn.GetPower(scn.GetLSCard("corellian"));
        int corellianForfeit = scn.GetForfeit(scn.GetLSCard("corellian"));
        int luke = scn.GetPower(scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSCard("chamber"), scn.GetLSCard("card"));
        assertEquals(han + 1, scn.GetPower(scn.GetLSCard("han")));
        assertEquals(hanForfeit + 1, scn.GetForfeit(scn.GetLSCard("han")));
        assertEquals(corellian + 2, scn.GetPower(scn.GetLSCard("corellian")));
        assertEquals(corellianForfeit + 2, scn.GetForfeit(scn.GetLSCard("corellian")));
        assertEquals(luke, scn.GetPower(scn.GetLSCard("luke")));
    }

    @Test
    public void PalejoReshadPrintedAddsTwoToYourForceGenerationAtCorelliaWhileAtAudienceChamber() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("chamber"));
        scn.MoveLocationToTable(scn.GetLSCard("corellia"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        float before = scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.game().getGameState(), scn.GetLSCard("corellia"), scn.LS);
        scn.MoveCardsToLocation(scn.GetLSCard("chamber"), scn.GetLSCard("card"));
        assertEquals(before + 2, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.game().getGameState(), scn.GetLSCard("corellia"), scn.LS), scn.epsilon);
    }
}
