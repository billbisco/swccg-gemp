package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_027_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mad", "5_27");
                    put("artoo", "2_14");
                    put("luke", "1_19");
                    put("shutdown", "1_78");
                    put("professor", "4_40");
                    put("shocking", "5_68");
                    put("sense", "1_109");
                }},
                new HashMap<>() {{
                    put("mouse", "1_188");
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
    public void HoppingMadStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("mad").getBlueprint();

        assertEquals("Hopping Mad", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void HoppingMadDeploysOnlyOnOneOfYourDroids() {
        var scn = GetScenario();
        var mad = scn.GetLSCard("mad");
        var artoo = scn.GetLSCard("artoo");
        var luke = scn.GetLSCard("luke");
        var mouse = scn.GetDSCard("mouse");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(mad);
        scn.MoveCardsToLocation(dsLocation, artoo, luke, mouse);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(mad);
        assertEquals(1, scn.LSGetCardChoiceCount());
        scn.LSChooseCard(artoo);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(artoo, mad));
    }

    @Test
    public void HoppingMadTakesNamedCardIntoHandForOneForceDuringYourControlPhase() {
        var scn = GetScenario();
        //test1: only named cards
        //test2: for 1 Force, once this phase
        var mad = scn.GetLSCard("mad");
        var artoo = scn.GetLSCard("artoo");
        var shutdown = scn.GetLSCard("shutdown");
        var professor = scn.GetLSCard("professor");
        var shocking = scn.GetLSCard("shocking");
        var sense = scn.GetLSCard("sense");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, artoo);
        scn.AttachCardsTo(artoo, mad);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(mad));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(shutdown, professor, shocking, sense);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(mad);
        scn.PassAllResponses();
        assertEquals(3, scn.LSGetSelectableCount()); //test1
        scn.LSChooseCard(professor);
        scn.PassAllResponses();
        assertInHand(professor);
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test2
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(mad));
    }
}
