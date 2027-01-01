package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/** Rendezvous Point On Tatooine */
public class Card_211_030_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "211_30"); // Rendezvous Point On Tatooine
                    put("cantina", "1_128"); // Tatooine: Cantina
                    put("dune", "1_130"); // Tatooine: Dune Sea
                    put("system", "6_87"); // Tibrin
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void RendezvousPointOnTatooineStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Rendezvous Point On Tatooine", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST_OR_STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_11);
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void RendezvousPointOnTatooineDeploysTatooineBattlegroundFromReserveDeck() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("cantina"), scn.GetLSCard("system"));
        scn.LSPlayCard(scn.GetLSCard("card"), "Deploy a Tatooine battleground");
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount()); // Cantina and Dune Sea, not Tibrin
        scn.LSChooseCard(scn.GetLSCard("cantina"));
        scn.LSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("cantina"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void RendezvousPointOnTatooineStartsWithSeekingAnAudienceAndUpToTwoEffectsAfterJabbasPalaceSiteAndReturnsToHand() {
        var scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "211_30"); // Rendezvous Point On Tatooine
                    put("seeking", "112_7"); // Seeking An Audience
                    put("plan", "8_35"); // Battle Plan
                    put("doNot", "4_21"); // Do, Or Do Not
                    put("yarna", "6_59"); // Yarna d'al' Gargan
                }},
                new HashMap<>(),
                20, 20,
                StartingSetup.LSStartingLocation("6_81"), StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
        scn.StartGame();
        scn.LSChoose("Right");
        scn.LSChooseCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("seeking"));
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("plan"));
        scn.LSChooseCard(scn.GetLSCard("doNot"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("plan"), scn.GetLSCard("doNot"));
        assertInHand(scn.GetLSCard("card"));
    }
}
