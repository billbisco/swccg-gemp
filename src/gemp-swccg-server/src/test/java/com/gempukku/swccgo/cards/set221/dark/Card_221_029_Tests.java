package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Send A Detachment Down */
public class Card_221_029_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("card", "221_29"); // Send A Detachment Down
                    put("tatooine", "1_289"); // Tatooine
                    put("tie", "1_304"); // TIE Fighter
                    put("trooper", "1_194"); // Stormtrooper
                    put("bossk", "4_92"); // Bossk
                    put("dstrooper", "1_170"); // Death Star Trooper
                    put("snow", "3_91"); // Snowtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SendADetachmentDownStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Send A Detachment Down", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
    }

    private int GetForceActivated(boolean systemOccupied, String character) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(character));
        if (systemOccupied)
            scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("tie"));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn();
        return scn.DSActivateMaxForceAndPass();
    }

    @Test
    public void SendADetachmentDownAddsOneToForceGenerationAtTatooineSitesOccupiedWithTrooperWhileYouOccupyTatooine() {
        int force = GetForceActivated(false, "trooper");
        assertEquals(force + 1, GetForceActivated(true, "trooper"));
        assertEquals(force, GetForceActivated(true, "bossk"));
    }

    @Test
    public void SendADetachmentDownExchangesImperialTrooperInHandWithOneInReserveDeckDuringYourDeployPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("tie"));
        scn.MoveCardsToDSHand(scn.GetDSCard("snow"), scn.GetDSCard("bossk"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("dstrooper"));
        scn.DSUseCardAction(scn.GetDSCard("card"), "Exchange");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("dstrooper"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("dstrooper"), scn.GetDSCard("bossk"));
        assertEquals(2, scn.GetDSHandCount());
    }
}
