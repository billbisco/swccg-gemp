package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Dantooine Operative */
public class Card_7_174_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "7_174"); // Dantooine Operative
                    put("planet", "1_282"); // Dantooine
                    put("forest", "7_284"); // Forest
                    put("jungle", "7_285"); // Jungle
                    put("helper", "1_195"); // Tonnika Sisters
                    put("trooper", "1_180"); // Imperial Pilot
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DantooineOperativeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Dantooine Operative", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.SPECIAL_EDITION);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.OPERATIVE);
        }});
        assertEquals(Species.PACITHHIP, card.getSpecies());
    }

    /** The Operative is at Dantooine: Forest. */
    private VirtualTableScenario GetAtSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("planet"));
        scn.MoveCardsToDSHand(scn.GetDSCard("forest"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployLocation(scn.GetDSCard("forest"));
        scn.PassAllResponses();
        assertEquals("Dantooine", scn.GetDSCard("forest").getPartOfSystem());
        scn.MoveCardsToLocation(scn.GetDSCard("forest"), scn.GetDSCard("card"));
        return scn;
    }
    @Test
    public void DantooineOperativePowerPlusOneAtSiteOrPlusTwoWithHelperOnPlanet() {
        var scn = GetAtSite();
        assertEquals(1 + 1, scn.GetPower(scn.GetDSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSCard("forest"), scn.GetDSCard("trooper"));
        assertEquals(1 + 1, scn.GetPower(scn.GetDSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSCard("forest"), scn.GetDSCard("helper"));
        assertEquals(1 + 2, scn.GetPower(scn.GetDSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(1, scn.GetPower(scn.GetDSCard("card")));
    }
    @Test
    public void DantooineOperativeAddsOneToYourForceDrainsAtSite() {
        var scn = GetAtSite();
        assertEquals(1 + 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("forest"), scn.DS), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSCard("forest"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("forest"), scn.DS), scn.epsilon);
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSStartingLocation(), scn.DS), scn.epsilon);
    }
    @Test
    public void DantooineOperativeDeploysOneSiteToPlanetFromReserveDeckOncePerDeployPhase() {
        var scn = GetAtSite();
        scn.LSPass();
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("jungle"));
        scn.DSUseCardAction(scn.GetDSCard("card"), "Deploy site from Reserve Deck");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("jungle"));
        scn.PassAllResponses();
        if (scn.DSDecisionAvailable("side")) scn.DSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("jungle"));
        assertEquals("Dantooine", scn.GetDSCard("jungle").getPartOfSystem());
        if (scn.LSAnyDecisionsAvailable()) scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
