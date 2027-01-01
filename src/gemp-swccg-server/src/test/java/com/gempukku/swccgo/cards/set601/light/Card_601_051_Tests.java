package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.querying.Cards;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.Consumer;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Let The Wookiee Win (V) (Legacy Block 6.1, 1261_97 / 601_51); text per the Virtual Cards Master List (2013). */
public class Card_601_051_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wookiee", "601_51");
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("han", "1_11");
                    put("obi", "1_21");
                }},
                new HashMap<>() {{
                }},
                20,
                20,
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
    public void LetTheWookieeWinStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("wookiee").getBlueprint();
        
        assertEquals("Let The Wookiee Win", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void LetTheWookieeWinVCurrentTextIsTheMasterListText() {
        var card = GetScenario().GetLSCard("wookiee").getBlueprint();
        assertTrue(card.hasVirtualSuffix());
        assertNull(card.getLegacyVersion());
        assertEquals("USED: Reveal the top 3 cards of Reserve Deck; place one in hand, and the others on bottom of Used Pile (in any order). STARTING: If your starting location was a non-[Special Edition] location, ▼ an [Immune to Alter] Effect and any number of <> sites with < 3 total [Light Side Force]. Place this Interrupt in hand.", card.getGameText());
    }

    private VirtualTableScenario GetStartScenario(String startingLocation, StartingSetup start) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wookiee", "601_51");
                    put("plan", "8_35");
                    put("foils", "7_75");
                    put("honor", "9_33");
                    put("desert", "7_119");
                    put("city", "7_125");
                    put("street", "7_127");
                    put("farm", "7_120");
                }},
                new HashMap<>() {{
                }},
                20,
                20,
                StartingSetup.LSStartingLocation(startingLocation),
                StartingSetup.DefaultDSGroundLocation,
                start,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private StartingSetup Start(Consumer<VirtualTableScenario> steps) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>();
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                steps.accept(scn);
            }
        };
    }

    private VirtualTableScenario StartWithEffectAndFirstSite(String firstSite, Consumer<VirtualTableScenario> afterFirstSite) {
        var scn = GetStartScenario("5_79", Start(s -> {
            s.LSChooseCard(s.GetLSCard("wookiee"));
            s.PassAllResponses();
            assertInZone(Zone.SIDE_OF_TABLE, s.GetLSCard("plan")); //the only Effect immune to Alter
            assertEquals(4, s.LSGetSelectableCount());
            s.LSChooseCard(s.GetLSCard(firstSite));
            afterFirstSite.accept(s);
        }));
        scn.StartGame(false);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("plan"));
        assertInZone(Zone.LOCATIONS, scn.GetLSCard(firstSite));
        return scn;
    }

    @Test
    public void LetTheWookieeWinVStartingDeploysTwoSitesOf1LightSideForceAndNoThird() {
        //test1: after a site with 1, the site with 2 may not be chosen
        //test2: after two sites with 1 each, nothing more deploys
        //test3: the Interrupt goes to hand
        var scn = StartWithEffectAndFirstSite("desert", s -> {
            s.LSChoose("Left");
            s.PassAllResponses();
            assertEquals(2, s.LSGetSelectableCount()); //test1
            assertFalse(s.LSHasCardChoiceAvailable(s.GetLSCard("farm"))); //test1
            s.LSChooseCard(s.GetLSCard("city"));
            s.LSChooseCard(s.GetLSCard("desert"));
            s.LSChoose("Left");
            s.PassAllResponses();
        });
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("city")); //test2
        assertNotEquals(Zone.LOCATIONS, scn.GetLSCard("street").getZone()); //test2
        assertNotEquals(Zone.LOCATIONS, scn.GetLSCard("farm").getZone()); //test2
        assertInHand(scn.GetLSCard("wookiee")); //test3
    }

    @Test
    public void LetTheWookieeWinVStartingDeploysNothingAfterASiteOf2LightSideForce() {
        var scn = StartWithEffectAndFirstSite("farm", s -> {
            s.LSChoose("Left");
            s.PassAllResponses();
        });
        assertNotEquals(Zone.LOCATIONS, scn.GetLSCard("desert").getZone());
        assertInHand(scn.GetLSCard("wookiee"));
    }

    @Test
    public void LetTheWookieeWinVMayNotStartFromASpecialEditionLocation() {
        var scn = GetStartScenario("7_131", Start(s -> assertFalse(s.LSDecisionAvailable("Choose starting interrupt"))));
        scn.StartGame();
        assertNotEquals(Zone.SIDE_OF_TABLE, scn.GetLSCard("plan").getZone());
    }

    @Test
    public void LetTheWookieeWinVUsedRevealsTop3CardsAndTakesOneIntoHand() {
        //test1: exactly the top 3 cards are choices
        //test2: the chosen one goes to hand, the others to the bottom of Used Pile
        var scn = GetScenario();
        var wookiee = scn.GetLSCard("wookiee");
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var han = scn.GetLSCard("han");
        var obi = scn.GetLSCard("obi");

        scn.StartGame();
        scn.MoveCardsToLSHand(wookiee);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(obi, han, leia, luke);
        scn.LSPlayCard(wookiee);
        scn.PassAllResponsesUntil("Top cards of Reserve Deck");
        scn.LSDismissRevealedCards();
        scn.DSDismissRevealedCards();
        scn.PassAllResponsesUntil("Choose card to take into hand");
        assertEquals(3, scn.LSGetSelectableCount()); //test1
        scn.LSChooseCard(leia);
        scn.PassAllResponsesUntil("Used Pile");
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        assertInHand(leia); //test2
        assertInZone(Zone.USED_PILE, luke, han); //test2
        assertInZone(Zone.TOP_OF_RESERVE_DECK, obi); //test1
        assertInZone(Zone.TOP_OF_USED_PILE, wookiee); //test2
    }
}
