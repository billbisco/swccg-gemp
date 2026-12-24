package com.gempukku.swccgo.cards.set2261.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static com.gempukku.swccgo.cards.LegacyVersionAssertions.assertLegacyVersion;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/** Let The Wookiee Win (V) original version of 1261_97. */
public class Card_2261_097_Tests {
    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(new HashMap<>(Map.of("v", "2261_97", "current", "1261_97")), new HashMap<>(Map.of()),
                10, 10, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void IdentityAndVersionInfo() {
        var scn = scenario();
        assertLegacyVersion(scn.GetLSCard("v").getBlueprint(), scn.GetLSCard("current").getBlueprint(), "1261_97", "",
                LocalDate.of(2009, 9, 4), LocalDate.of(2012, 7, 21),
                "USED: Reveal the top 3 cards of Reserve Deck; place one in hand, and the others on bottom of Used Pile (in any order). STARTING: If your starting location was a non-[Special Edition] location, ▼ an [Immune to Alter] Effect and any number of <> sites with < 3 total [Light Side Force]. Place this Interrupt in hand.");
    }

    /** Starts the game with the given card as Light Side's Starting Interrupt. */
    private static StartingSetup playStartingInterrupt(String card) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>();
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                scn.LSExpectDecision("Choose starting interrupt");
                scn.LSChooseCard(scn.GetLSCard(card));
                scn.PassAllResponses();
            }
        };
    }

    private VirtualTableScenario GetStartingScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wookiee", "2261_97");
                    put("forest", "7_121");
                    put("jungle", "7_122");
                    put("farm", "7_120");
                    put("desert", "7_119");
                    put("city", "7_125");
                    put("flaps", "1261_82");
                    put("chasm", "5_19");
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.LSStartingLocation("1_122"),
                StartingSetup.DefaultDSGroundLocation,
                playStartingInterrupt("wookiee"),
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private VirtualTableScenario GetRevealScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wookiee", "2261_97");
                    put("luke", "1_19");
                    put("biggs", "1_3");
                    put("trooper", "1_28");
                    put("falcon", "1_143");
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.DeclineLSStartingInterrupt,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void LetTheWookieeWinStartsWithSitesTotalingFewerThanThreeLightSideForceIcons() {
        var scn = GetStartingScenario();

        scn.StartGame();
        scn.LSExpectDecision("Choose card to deploy from Reserve Deck");
        scn.LSChooseCard(scn.GetLSCard("flaps"));
        scn.LSExpectDecision("Choose card");
        assertEquals(5, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("forest"));
        assertEquals(3, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("jungle"));
        scn.LSChoose("Left");

        assertInZone(Zone.LOCATIONS, scn.GetLSCard("forest"));
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("jungle"));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("flaps"));
        assertNotEquals(Zone.LOCATIONS, scn.GetLSCard("farm").getZone());
        assertInHand(scn.GetLSCard("wookiee"));
    }

    @Test
    public void LetTheWookieeWinMayStartWithASiteThatHasTwoLightSideForceIconsAlone() {
        var scn = GetStartingScenario();

        scn.StartGame();
        scn.LSChooseCard(scn.GetLSCard("flaps"));
        scn.LSChooseCard(scn.GetLSCard("farm"));
        scn.LSChooseCard(scn.GetLSStartingLocation());

        assertInZone(Zone.LOCATIONS, scn.GetLSCard("farm"));
        assertInHand(scn.GetLSCard("wookiee"));
        assertTrue(scn.DSDecisionAvailable("Choose Activate action"));
    }

    @Test
    public void LetTheWookieeWinMayStartWithoutAnySite() {
        var scn = GetStartingScenario();

        scn.StartGame();
        scn.LSChooseCard(scn.GetLSCard("flaps"));
        scn.LSExpectDecision("Choose card");
        scn.LSPass();

        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("flaps"));
        assertNotEquals(Zone.LOCATIONS, scn.GetLSCard("forest").getZone());
        assertInHand(scn.GetLSCard("wookiee"));
    }

    @Test
    public void LetTheWookieeWinRevealsTopThreeTakesOneAndPlacesTheOthersOnBottomOfUsedPile() {
        var scn = GetRevealScenario();
        var wookiee = scn.GetLSCard("wookiee");
        var luke = scn.GetLSCard("luke");
        var biggs = scn.GetLSCard("biggs");
        var trooper = scn.GetLSCard("trooper");
        var falcon = scn.GetLSCard("falcon");

        scn.StartGame();
        scn.MoveCardsToLSHand(wookiee);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSUsedPile(falcon);
        scn.MoveCardsToTopOfLSReserveDeck(luke, biggs, trooper);
        scn.LSPlayCard(wookiee, "Reveal top 3 cards of Reserve Deck");
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.LSDismissRevealedCards();
        scn.LSChooseCard(biggs);
        scn.PassAllResponses();
        scn.LSExpectDecision("bottom of Used Pile");
        scn.LSChooseCard(luke);
        scn.PassAllResponses();

        assertInHand(biggs);
        assertInZone(Zone.USED_PILE, luke);
        assertInZone(Zone.USED_PILE, trooper);
        assertInZone(Zone.USED_PILE, wookiee);
        var used = scn.GetLSUsedPile();
        assertTrue(used.indexOf(luke) > used.indexOf(falcon));
        assertTrue(used.indexOf(trooper) > used.indexOf(falcon));
        assertTrue(used.indexOf(wookiee) < used.indexOf(falcon));
    }

    @Test
    public void LetTheWookieeWinStatsIconsAndKeywordsAreCorrect() {
        var scn = GetRevealScenario();
        var card = scn.GetLSCard("wookiee").getBlueprint();

        assertEquals("Let The Wookiee Win", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.A_NEW_HOPE);
            add(Icon.LEGACY_BLOCK_6);
        }});
    }

}
