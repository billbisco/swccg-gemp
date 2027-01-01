package com.gempukku.swccgo.cards.set111.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** A New Secret Base */
public class Card_111_001_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("base", "111_1"); // A New Secret Base
                    put("generators", "3_61"); // Hoth: Main Power Generators (1st Marker)
                    put("perimeter", "3_56"); // Hoth: Defensive Perimeter (3rd Marker)
                    put("sfoils", "7_75"); // S-foils
                    put("insert", "1_42"); // A Tremor In The Force
                    put("commandCenter", "3_57"); // Hoth: Echo Command Center (War Room)
                    put("corridor", "3_58"); // Hoth: Echo Corridor
                    put("echoEffect", "3_34"); // Echo Base Operations
                    put("echoEffect2", "13_17"); // Echo Base Sensors
                    put("hoth", "3_55"); // Hoth
                    put("tatooine", "1_127"); // Tatooine
                    put("alderaan", "1_121"); // Alderaan
                    put("yavin", "1_135"); // Yavin 4
                    put("warRoom", "1_139"); // Yavin 4: Massassi War Room
                    put("yavinBay", "1_136"); // Yavin 4: Docking Bay
                    put("scramble", "4_37"); // Scramble
                    put("kessel", "1_126"); // Kessel
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("decree", "5_120"); // Imperial Decree
                    put("alter", "1_234"); // Alter
                    put("vader", "1_168"); // Darth Vader
                    put("insert", "1_208"); // A Disturbance In The Force
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ANewSecretBaseStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("base").getBlueprint();

        assertEquals("A New Secret Base", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    /** Is the card offered in the pending Light Side choice from a card pile, and may it be chosen? */
    private boolean LSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.LSGetADParamAsList("blueprintId");
        var selectable = scn.LSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    /** A New Secret Base on Hoth: Main Power Generators (1st Marker). */
    private VirtualTableScenario GetBaseScenario(boolean base) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("generators"));
        if (base)
            scn.AttachCardsTo(scn.GetLSCard("generators"), scn.GetLSCard("base"));
        return scn;
    }

    @Test
    public void ANewSecretBaseDeploysOnlyOnFirstMarker() {
        var scn = GetBaseScenario(false);
        scn.MoveLocationToTable(scn.GetLSCard("perimeter"));
        scn.MoveCardsToLSHand(scn.GetLSCard("base"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("base"));
        if (TK(24, scn.LSDecisionAvailable("Choose where to deploy"))) {
            assertEquals(1, scn.LSGetCardChoiceCount());
            scn.LSChooseCard(scn.GetLSCard("generators"));
        }
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("generators"), scn.GetLSCard("base")));
    }

    @Test
    public void ANewSecretBaseIsImmuneToAlter() {
        var scn = GetBaseScenario(true);
        scn.MoveCardsToDSSideOfTable(scn.GetLSCard("scramble"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("alter"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("scramble")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("base")));
    }

    /** Light's Force drain at Kessel (two Dark Side icons), whose Light Side text adds 1. Dark controls the two given sites. */
    private int GetForceDrain(boolean base, String first, String second) {
        var scn = GetBaseScenario(base);
        var kessel = scn.GetLSCard("kessel");
        scn.MoveLocationToTable(kessel);
        scn.MoveLocationToTable(scn.GetLSCard(first));
        scn.MoveLocationToTable(scn.GetLSCard(second));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("decree"));
        scn.MoveCardsToLocation(scn.GetLSCard(first), scn.GetDSFiller(1));
        scn.MoveCardsToLocation(scn.GetLSCard(second), scn.GetDSFiller(2));
        scn.MoveCardsToLocation(kessel, scn.GetLSCard("xwing"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(kessel);
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void ANewSecretBaseKeepsYavin4LocationsFromCountingForImperialDecree() {
        // 2 without the bonus, 3 with it
        assertEquals(2, GetForceDrain(false, "yavinBay", "warRoom"));
        assertEquals(3, GetForceDrain(true, "yavinBay", "warRoom"));
        // Hoth locations are Rebel Base locations too, and still count
        assertEquals(2, GetForceDrain(true, "commandCenter", "corridor"));
        assertEquals(3, GetForceDrain(true, "commandCenter", "warRoom"));
    }

    @Test
    public void ANewSecretBaseCancelsSFoils() {
        var scn = GetBaseScenario(true);
        var sfoils = scn.GetLSCard("sfoils");
        scn.MoveCardsToLSHand(sfoils);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(2);
        scn.LSDeployCard(sfoils);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, sfoils);

        // already on table when A New Secret Base arrives
        var other = GetBaseScenario(false);
        other.MoveCardsToLSSideOfTable(other.GetLSCard("sfoils"));
        other.SkipToPhase(Phase.CONTROL);
        assertInZone(Zone.SIDE_OF_TABLE, other.GetLSCard("sfoils"));
        other.AttachCardsTo(other.GetLSCard("generators"), other.GetLSCard("base"));
        other.SkipToPhase(Phase.DEPLOY);
        assertInZone(Zone.TOP_OF_LOST_PILE, other.GetLSCard("sfoils"));
    }

    @Test
    public void ANewSecretBaseCancelsOnlyYourInsertCards() {
        var scn = GetBaseScenario(true);
        var insert = scn.GetLSCard("insert");
        scn.MoveCardsToLSHand(insert);
        scn.MoveCardsToDSHand(scn.GetDSCard("insert"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("insert"));
        scn.PassAllResponses();
        assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("insert"));

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(insert);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, insert);
    }

    private VirtualTableScenario GetTakeScenario() {
        var scn = GetBaseScenario(true);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("base"), "Take cards into hand");
        return scn;
    }

    private void assertTakes(String... names) {
        var scn = GetTakeScenario();
        var cards = new PhysicalCardImpl[names.length];
        for (int i = 0; i < names.length; ++i) {
            cards[i] = scn.GetLSCard(names[i]);
            assertTrue(LSMayChoose(scn, cards[i]));
        }
        scn.LSChooseCards(cards);
        if (TK(124, scn.LSDecisionAvailable("Choose up to")))
            scn.LSPass();
        scn.PassAllResponses();
        assertInHand(cards);
        assertEquals(names.length, scn.GetLSHandCount());

        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("base")));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("base")));
    }

    @Test
    public void ANewSecretBaseTakesTwoEchoSites() {
        assertTakes("commandCenter", "corridor");
    }

    @Test
    public void ANewSecretBaseTakesOneEchoSiteAndOneEchoEffect() {
        assertTakes("commandCenter", "echoEffect");
    }

    @Test
    public void ANewSecretBaseTakesOnePlanetSystemWithTwoLightSideIcons() {
        assertTakes("hoth");
    }

    @Test
    public void ANewSecretBaseOffersOnlyLegalCombinations() {
        var scn = GetTakeScenario();
        assertTrue(LSMayChoose(scn, scn.GetLSCard("corridor")));
        assertTrue(LSMayChoose(scn, scn.GetLSCard("tatooine")));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("alderaan"))); // one Light Side icon
        assertFalse(LSMayChoose(scn, scn.GetLSCard("warRoom"))); // two Light Side icons, but a site
        assertFalse(LSMayChoose(scn, scn.GetLSCard("perimeter"))); // no Echo in title

        // after one Effect: a site, but no second Effect and no system
        scn.LSChooseCard(scn.GetLSCard("echoEffect"));
        assertTrue(LSMayChoose(scn, scn.GetLSCard("corridor")));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("echoEffect2")));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("hoth")));
    }

    private static boolean TK(int n, boolean b) { System.out.println("\nTK 111_1 " + n + " " + b); return b; }
}
