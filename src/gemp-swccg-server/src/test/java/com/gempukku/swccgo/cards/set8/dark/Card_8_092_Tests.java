package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_8_092_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jungle", "1_137");
                }},
                new HashMap<>() {{
                    put("scout", "8_92");
                    put("forest", "8_158");
                    put("bike", "8_169");
                    put("bike2", "8_169");
                    put("trooper", "1_194");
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
    public void BikerScoutTrooperStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("scout").getBlueprint();

        assertEquals("Biker Scout Trooper", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BIKER_SCOUT);
        }});
    }

    @Test
    public void BikerScoutTrooperIsPowerMinusOneWhileNotAtForestJungleOrEndorSite() {
        var scn = GetScenario();
        //test1: a Tatooine site; test2: jungle; test3: Endor forest
        var scout = scn.GetDSCard("scout");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("jungle"));
        scn.MoveLocationToTable(scn.GetDSCard("forest"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scout);
        assertEquals(1 - 1, scn.GetPower(scout)); //test1
        scn.MoveCardsToLocation(scn.GetLSCard("jungle"), scout);
        assertEquals(1, scn.GetPower(scout)); //test2
        scn.MoveCardsToLocation(scn.GetDSCard("forest"), scout);
        assertEquals(1, scn.GetPower(scout)); //test3
    }

    @Test
    public void BikerScoutTrooperAddsThreeToPowerOfSpeederBikeHePilotsAndIsForfeitPlusTwoAboard() {
        var scn = GetScenario();
        //test1: bike power 1 + 3
        var scout = scn.GetDSCard("scout");
        var bike = scn.GetDSCard("bike");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("forest"));
        scn.MoveCardsToLocation(scn.GetDSCard("forest"), bike);
        scn.BoardAsPilot(bike, scout);
        assertEquals(1 + 3, scn.GetPower(bike)); //test1
        assertEquals(2 + 2, scn.GetForfeit(scout));
    }

    @Test
    public void BikerScoutTrooperMayDeploySpeederBikeToSameSiteFromReserveDeckOnceDuringYourDeployPhase() {
        var scn = GetScenario();
        var scout = scn.GetDSCard("scout");
        var bike = scn.GetDSCard("bike");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("forest"));
        scn.MoveCardsToLocation(scn.GetDSCard("forest"), scout);
        scn.MoveCardsToTopOfOwnReserveDeck(bike, scn.GetDSCard("bike2"));
        scn.DSActivateForceCheat(0);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(bike, scn.GetDSCard("bike2"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(scout, "from Reserve Deck");
        scn.DSChooseCard(bike);
        scn.PassAllResponses();
        assertTrue(scn.CardsAtLocation(scn.GetDSCard("forest"), bike) || scn.CardsAtLocation(scn.GetDSCard("forest"), scn.GetDSCard("bike2")));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scout, "from Reserve Deck"));
    }
}
