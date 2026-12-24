package com.gempukku.swccgo.cards.set3.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** You Will Go To The Dagobah System */
public class Card_3_054_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "3_54"); // You Will Go To The Dagobah System
                    put("zev", "3_27"); // Zev Senesca
                    put("scout", "3_16"); // Rebel Scout
                    put("han", "1_11"); // Han Solo
                    put("hut", "4_89"); // Dagobah: Yoda's Hut
                    put("cave", "4_83"); // Big One: Asteroid Cave Or Space Slug Belly
                    put("asteroid", "4_82"); // Big One
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.LSStartingLocation("6_87"), StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void YouWillGoToTheDagobahSystemStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("You Will Go To The Dagobah System", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Yoda's Hut, Big One: Asteroid Cave ([Dagobah] icon, not a Dagobah site) and these characters are on table. */
    private VirtualTableScenario GetStartedScenario(boolean presenceAtCave, int force, String... characters) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("hut"));
        scn.MoveLocationToTable(scn.GetLSCard("asteroid"));
        scn.MoveLocationToTable(scn.GetLSCard("cave"));
        for (var character : characters)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(character));
        if (presenceAtCave)
            scn.MoveCardsToLocation(scn.GetLSCard("cave"), scn.GetLSCard("leia"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.DrainLSForcePileTo(0);
        scn.LSActivateForceCheat(force);
        scn.LSPass();
        scn.LSChooseYes(); // activates no more Force
        scn.DSPass();
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void YouWillGoToTheDagobahSystemMovesYourHothCharacterToADagobahSiteForFree() {
        var scn = GetStartedScenario(false, 0, "zev", "scout", "han");
        scn.LSPlayCard(scn.GetLSCard("card"), "Move character to Dagobah site");
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("zev")));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("scout"), scn.GetLSCard("han"))); // ability 1; no [Hoth] icon
        scn.LSChooseCard(scn.GetLSCard("zev"));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("cave")));
        scn.LSChooseCard(scn.GetLSCard("hut"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("hut"), scn.GetLSCard("zev"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void YouWillGoToTheDagobahSystemUsesOneForceToMoveToADagobahIconLocationWhereYouHavePresence() {
        var scn = GetStartedScenario(true, 3, "zev");
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"), "Move character to Dagobah icon location");
        scn.LSChooseCard(scn.GetLSCard("zev"));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("asteroid"), scn.GetDSStartingLocation()));
        scn.LSChooseCard(scn.GetLSCard("cave"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("cave"), scn.GetLSCard("zev"));
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    private boolean MayMoveToCave(boolean presenceAtCave, int force) {
        var scn = GetStartedScenario(presenceAtCave, force, "zev");
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("card"), "Move character to Dagobah site"));
        return scn.LSCardPlayAvailable(scn.GetLSCard("card"), "Move character to Dagobah icon location");
    }

    @Test
    public void YouWillGoToTheDagobahSystemNeedsPresenceAndOneForceForOtherLocations() {
        assertTrue(MayMoveToCave(true, 1));
        assertFalse(MayMoveToCave(false, 1));
        assertFalse(MayMoveToCave(true, 0));
    }

    @Test
    public void YouWillGoToTheDagobahSystemPlaysOnlyDuringYourControlPhase() {
        var scn = GetStartedScenario(true, 3, "zev");
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
