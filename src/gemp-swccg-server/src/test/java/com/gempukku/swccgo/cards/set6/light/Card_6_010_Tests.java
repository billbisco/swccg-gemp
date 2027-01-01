package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Devaronian */
public class Card_6_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("eisley", "1_133"); // Tatooine: Mos Eisley
                    put("bay", "1_129"); // Tatooine: Docking Bay 94
                    put("ywing", "1_147"); // Y-wing
                    put("trooper", "1_28"); // Rebel Trooper
                    put("sabacc", "6_67"); // Jabba's Palace Sabacc
                    put("jawa", "1_12"); // Jawa
                    put("chamber", "6_81"); // Jabba's Palace: Audience Chamber
                    put("kessel", "1_126"); // Kessel
                    put("card", "6_10"); // Devaronian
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
                VirtualTableScenario.Open
        );
    }

    @Test
    public void DevaronianStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Devaronian", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.DEVARONIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GAMBLER);
        }});
    }
    @Test
    public void DevaronianPowerPlusTwoAtMosEisleyMobileSiteOrDockingBay() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("eisley"));
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(1, scn.GetPower(scn.GetLSCard("card")));
        scn.MoveCardsToLocation(scn.GetLSCard("eisley"), scn.GetLSCard("card"), scn.GetLSCard("trooper"));
        assertEquals(3, scn.GetPower(scn.GetLSCard("card")));
        assertEquals(1, scn.GetPower(scn.GetLSCard("trooper")));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("card"));
        assertEquals(3, scn.GetPower(scn.GetLSCard("card")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(3, scn.GetPower(scn.GetLSCard("card")));
    }

    @Test
    public void DevaronianAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("ywing"));
        int power = scn.GetPower(scn.GetLSCard("ywing"));
        scn.BoardAsPilot(scn.GetLSCard("ywing"), scn.GetLSCard("card"));
        assertEquals(power + 2, scn.GetPower(scn.GetLSCard("ywing")));
    }

    @Test
    public void DevaronianMayCloneHisOwnDestinyNumberWhenPlayingSabacc() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("chamber"));
        scn.MoveCardsToLocation(scn.GetLSCard("chamber"), scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("sabacc"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("jawa"), scn.GetLSDestiny(5));
        scn.PrepareDSDestiny(3);
        scn.PrepareDSDestiny(4);
        scn.LSPlayCard(scn.GetLSCard("sabacc"));
        scn.LSChooseCard(scn.GetLSCard("card"));
        scn.PassAllResponsesUntil("Do you want to draw another sabacc card?");
        scn.DSChooseNo();
        scn.LSChooseNo();
        scn.LSChooseCard(scn.GetLSCard("jawa"));
        scn.LSExpectDecision("4 as the clone card value");
        scn.LSChooseNo();
        scn.LSChooseCard(scn.GetLSCard("card"));
        assertEquals(5 + 3, scn.GetLSSabaccTotal());
    }
}
