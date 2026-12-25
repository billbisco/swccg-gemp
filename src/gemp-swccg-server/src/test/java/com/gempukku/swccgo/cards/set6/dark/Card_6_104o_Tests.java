package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

/** Gailid */
public class Card_6_104o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "6_104o");
                    put("tie", "1_304");
                    put("scout", "3_156");
                    put("yavin", "1_296");
                    put("mosep", "2_97");
                    put("audience", "6_162");
                    put("workshop", "6_163");
                    put("trooper", "1_194");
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
    public void GailidPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Gailid", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ACCOUNTANT);
            add(Keyword.TAX_COLLECTOR);
        }});
    }

    @Test
    public void GailidPrintedDeploysFreeToSameSiteAsMosep() {
        //free at Mosep's site, 3 Force elsewhere
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("audience"));
        scn.MoveCardsToLocation(scn.GetDSCard("audience"), scn.GetDSCard("mosep"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("card"), scn.GetDSCard("audience"));
        assertAtLocation(scn.GetDSCard("audience"), scn.GetDSCard("card"));
        assertEquals(force, scn.GetDSForcePileCount());
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("card"), scn.GetDSStartingLocation());
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void GailidPrintedAddsTwoToPowerOfStarshipHePilotsOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetDSCard("yavin"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("card"));
        assertEquals(1 + 2, scn.GetPower(scn.GetDSCard("tie")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("scout"));
        scn.BoardAsPilot(scn.GetDSCard("scout"), scn.GetDSCard("card"));
        assertEquals(3, scn.GetPower(scn.GetDSCard("scout")));
    }

    @Test
    public void GailidPrintedAddsOneToYourForceDrainsAtJabbasPalaceSitesWhileAtAudienceChamber() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("audience"));
        scn.MoveLocationToTable(scn.GetDSCard("workshop"));
        scn.MoveCardsToLocation(scn.GetDSCard("workshop"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        float before = GetForceDrainAt(scn, scn.GetDSCard("workshop"));
        float elsewhere = GetForceDrainAt(scn, scn.GetDSStartingLocation());
        scn.MoveCardsToLocation(scn.GetDSCard("audience"), scn.GetDSCard("card"));
        assertEquals(before + 1, GetForceDrainAt(scn, scn.GetDSCard("workshop")), scn.epsilon);
        assertEquals(elsewhere, GetForceDrainAt(scn, scn.GetDSStartingLocation()), scn.epsilon);
    }

    private float GetForceDrainAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        return scn.game().getModifiersQuerying().getForceDrainAmount(scn.game().getGameState(), site, scn.DS);
    }
}
