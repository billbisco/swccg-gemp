package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_069_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kukuta", "6_69");
                    put("luke", "1_19");
                    put("palace", "1_12");
                }},
                new HashMap<>() {{
                    put("chamber", "6_162");
                    put("vader", "1_168");
                    put("bossk", "4_92");
                    put("entrance", "6_165");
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
    public void KeChuKeKukutaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("kukuta").getBlueprint();

        assertEquals("Ke Chu Ke Kukuta?", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void Deploy(VirtualTableScenario scn, PhysicalCardImpl character, PhysicalCardImpl site) {
        var kukuta = scn.GetLSCard("kukuta");
        var chamber = scn.GetDSCard("chamber");
        var entrance = scn.GetDSCard("entrance");
        scn.MoveLocationToTable(entrance);
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToDSHand(character);
        scn.MoveCardsToLSHand(kukuta);
        scn.DSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(character);
        scn.DSChooseCard(site);
        scn.PassCardAndForceUseResponses();
    }

    @Test
    public void KeChuKeKukutaReturnsImperialJustDeployedToJabbasPalaceSiteToHand() {
        var scn = GetScenario();
        //test1: in hand, the Force stays used
        //test2: may not be deployed again this turn
        //test3: may be deployed next turn
        var kukuta = scn.GetLSCard("kukuta");
        var chamber = scn.GetDSCard("chamber");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        Deploy(scn, vader, chamber);
        int force = scn.GetDSForcePileCount();
        scn.LSPlayCard(kukuta);
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertInHand(vader); //test1
        assertEquals(force, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, kukuta);
        assertTrue(scn.GetDSForcePileCount() >= 6);
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSDeployAvailable(vader)); //test2
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(vader)); //test3
    }

    @Test
    public void KeChuKeKukutaCannotBePlayedWhileYouHaveRebelAtJabbasPalaceSite() {
        var scn = GetScenario();
        var kukuta = scn.GetLSCard("kukuta");
        var luke = scn.GetLSCard("luke");
        var chamber = scn.GetDSCard("chamber");
        var vader = scn.GetDSCard("vader");
        var entrance = scn.GetDSCard("entrance");

        scn.StartGame();
        scn.MoveLocationToTable(entrance);
        scn.MoveCardsToLocation(entrance, luke);
        Deploy(scn, vader, chamber);
        assertAtLocation(chamber, vader);
        assertFalse(scn.LSCardPlayAvailable(kukuta));
    }

    @Test
    public void KeChuKeKukutaCannotReturnAlien() {
        var scn = GetScenario();
        var kukuta = scn.GetLSCard("kukuta");
        var chamber = scn.GetDSCard("chamber");
        var bossk = scn.GetDSCard("bossk");

        scn.StartGame();
        Deploy(scn, bossk, chamber);
        assertAtLocation(chamber, bossk);
        assertFalse(scn.LSCardPlayAvailable(kukuta));
    }

    @Test
    public void KeChuKeKukutaCannotReturnImperialDeployedElsewhere() {
        var scn = GetScenario();
        var kukuta = scn.GetLSCard("kukuta");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        Deploy(scn, vader, scn.GetDSStartingLocation());
        assertAtLocation(scn.GetDSStartingLocation(), vader);
        assertFalse(scn.LSCardPlayAvailable(kukuta));
    }
}
