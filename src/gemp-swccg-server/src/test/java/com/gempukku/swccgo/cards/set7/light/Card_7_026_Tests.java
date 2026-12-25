package com.gempukku.swccgo.cards.set7.light;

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

/** Kiffex Operative */
public class Card_7_026_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_26"); // Kiffex Operative
                    put("kiffex", "6_83"); // Kiffex
                    put("forest", "7_121"); // Forest
                    put("farm", "7_120"); // Farm
                    put("vul", "6_45"); // Vul Tazaene
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void KiffexOperativeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Kiffex Operative", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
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
        assertEquals(Species.SNIVVIAN, card.getSpecies());
    }

    /** The Operative is at Kiffex: Forest. */
    private VirtualTableScenario GetAtKiffexSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kiffex"));
        scn.MoveCardsToLSHand(scn.GetLSCard("forest"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployLocation(scn.GetLSCard("forest"));
        scn.PassAllResponses();
        assertEquals("Kiffex", scn.GetLSCard("forest").getPartOfSystem());
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSCard("card"));
        return scn;
    }
    @Test
    public void KiffexOperativeForfeitPlusOneAndPowerPlusOneWithSpyOrVulTazaeneOnKiffex() {
        for (String name : new String[] {"leia", "vul"}) {
            var scn = GetAtKiffexSite();
            assertEquals(3 + 1, scn.GetForfeit(scn.GetLSCard("card")));
            assertEquals(1, scn.GetPower(scn.GetLSCard("card")));
            scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSCard(name));
            assertEquals(1 + 1, scn.GetPower(scn.GetLSCard("card")));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
            assertEquals(3, scn.GetForfeit(scn.GetLSCard("card")));
            assertEquals(1, scn.GetPower(scn.GetLSCard("card")));
        }
    }
    @Test
    public void KiffexOperativeAddsOneToYourForceDrainsAtKiffexSite() {
        var scn = GetAtKiffexSite();
        assertEquals(1 + 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("forest"), scn.LS), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSFiller(1));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("forest"), scn.LS), scn.epsilon);
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSStartingLocation(), scn.LS), scn.epsilon);
    }
    @Test
    public void KiffexOperativeDeploysOneSiteToKiffexFromReserveDeckOncePerDeployPhase() {
        var scn = GetAtKiffexSite();
        scn.DSPass();
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("farm"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Deploy site from Reserve Deck");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("farm"));
        scn.PassAllResponses();
        if (scn.LSDecisionAvailable("side")) scn.LSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("farm"));
        assertEquals("Kiffex", scn.GetLSCard("farm").getPartOfSystem());
        if (scn.DSAnyDecisionsAvailable()) scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
