package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Tatooine: Great Pit Of Carkoon */
public class Card_221_034_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("boba", "217_31"); // Boba
                    put("boba2", "217_31"); // Boba
                }},
                new HashMap<>() {{
                    put("card", "221_34"); // Great Pit Of Carkoon
                    put("chamber", "6_162"); // Audience Chamber
                    put("jabba", "6_109"); // Jabba The Hutt
                    put("barge", "204_56"); // Jabba's Sail Barge
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TatooineGreatPitOfCarkoonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Tatooine: Great Pit Of Carkoon", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.JABBAS_PALACE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.PIT);
        }});
    }

    private int GetForceUsedToDeployBarge(boolean jabba) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        if (jabba)
            scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSCard("jabba"));
        scn.MoveCardsToDSHand(scn.GetDSCard("barge"));
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("barge"));
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void TatooineGreatPitOfCarkoonJabbasSailBargeDeploysMinusTwoHereIfJabbaAtAudienceChamber() {
        assertEquals(GetForceUsedToDeployBarge(false) - 2, GetForceUsedToDeployBarge(true));
    }

    @Test
    public void TatooineGreatPitOfCarkoonLightSideMayDeployBobaFettHereFromReserveDeckOrLostPileOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("boba2"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("boba"));
        assertTrue(scn.LSCardActionAvailable(scn.GetDSCard("card"), "from Lost Pile"));
        scn.LSUseCardAction(scn.GetDSCard("card"), "from Reserve Deck");
        scn.LSChooseCard(scn.GetLSCard("boba"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("card"), scn.GetLSCard("boba"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetDSCard("card")));
    }
}
