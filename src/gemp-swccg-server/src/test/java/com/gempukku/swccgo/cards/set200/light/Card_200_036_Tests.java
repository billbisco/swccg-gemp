package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

public class Card_200_036_Tests {
    private static final StartingSetup ColonyStart = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("colony", "109_4");
                put("bespinstart", "5_76");
                put("cloudcity", "5_77");
                put("carbon", "5_82");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("eye", "200_36");
                    put("skate", "10_20");
                    put("mirax", "10_12");
                    put("outrider", "10_17");
                    put("dash", "10_6");
                    put("zee", "109_5");
                    put("xwing", "1_146");
                    put("bespin", "5_76");
                    put("clouds", "5_77");
                    put("rebel", "1_28");
                    put("han", "1_11");
                }},
                new HashMap<>()
                {{
                    put("vader", "1_168");
                }},
                10,
                10,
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
    public void BeldonsEyeStatsAndKeywordsAreCorrect() {
        /**
         * Title: Beldon's Eye
         * Side: Light
         * Type: Effect
         * Uniqueness: Unique
         * Destiny: 6
         * Lore: Symbol for the Cloud City Miner’s Guild (not affiliated with the Galactic Miner’s Guild). Named after the beldons, giant creatures who generate Tibanna gas.
         * Game Text: Deploy on table. Your [Independent Starship] starships are defense value +2 at Bespin
         *              locations. Once per game, if Quiet Mining Colony on table, may simultaneously deploy a unique
         *              (•) [Independent Starship] starfighter and matching pilot (for -1 Force each) from your hand
         *              and/or Reserve Deck; reshuffle. [Immune to Alter]
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("eye").getBlueprint();

        assertEquals("Beldon's Eye", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.EFFECT, card.getCardCategory());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_0);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void BeldonsEyeAddsTwoToDefenseOfIndependentStarshipsAtBespinLocations() {
        var scn = GetScenario();

        var eye = scn.GetLSCard("eye");
        var zee = scn.GetLSCard("zee");
        var xwing = scn.GetLSCard("xwing");
        var bespin = scn.GetLSCard("bespin");
        var clouds = scn.GetLSCard("clouds");
        var outrider = scn.GetLSCard("outrider");

        scn.StartGame();

        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToLocation(bespin, zee, xwing);
        int zeeDefense = scn.GetDefense(zee);
        int xwingDefense = scn.GetDefense(xwing);
        scn.MoveCardsToLSSideOfTable(eye);
        assertEquals(zeeDefense + 2, scn.GetDefense(zee));
        assertEquals(xwingDefense, scn.GetDefense(xwing));
    }

    protected VirtualTableScenario GetColonyScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("eye", "200_36");
                    put("skate", "10_20");
                    put("mirax", "10_12");
                    put("outrider", "10_17");
                    put("rebel", "1_28");
                }},
                new HashMap<>()
                {{
                }},
                10,
                10,
                ColonyStart,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void BeldonsEyeDeploysStarfighterAndMatchingPilotForOneLessForceEach() {
        var scn = GetColonyScenario();

        var eye = scn.GetLSCard("eye");
        var skate = scn.GetLSCard("skate");
        var mirax = scn.GetLSCard("mirax");
        var outrider = scn.GetLSCard("outrider");
        var bespinstart = scn.GetLSCard("bespinstart");

        scn.StartGame();

        scn.MoveCardsToLSSideOfTable(eye);
        scn.MoveCardsToLSHand(skate);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(mirax, outrider);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(eye);
        //only the Pulsar Skate has its matching pilot
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(skate);
        scn.LSChooseCards(skate, mirax);
        scn.PassAllResponses();
        assertAtLocation(bespinstart, skate);
        assertTrue(scn.IsAboardAsPilot(skate, mirax));
        assertEquals(force - 2, scn.GetLSForcePileCount());
        //once per game
        scn.MoveCardsToLSHand(outrider);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(eye));
    }

    @Test
    public void BeldonsEyeDeploysBothFromHandWithoutSearchingReserveDeck() {
        var scn = GetColonyScenario();

        var eye = scn.GetLSCard("eye");
        var skate = scn.GetLSCard("skate");
        var mirax = scn.GetLSCard("mirax");
        var bespinstart = scn.GetLSCard("bespinstart");

        scn.StartGame();

        scn.MoveCardsToLSSideOfTable(eye);
        scn.MoveCardsToLSHand(skate, mirax);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(eye);
        scn.LSChooseNo();
        scn.LSChooseCard(skate);
        scn.LSChooseCard(mirax);
        scn.PassAllResponses();
        assertAtLocation(bespinstart, skate);
        assertTrue(scn.IsAboardAsPilot(skate, mirax));
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void BeldonsEyeNeedsQuietMiningColonyToDeployStarfighter() {
        var scn = GetScenario();

        var eye = scn.GetLSCard("eye");
        var skate = scn.GetLSCard("skate");
        var mirax = scn.GetLSCard("mirax");
        var bespin = scn.GetLSCard("bespin");

        scn.StartGame();

        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToLSSideOfTable(eye);
        scn.MoveCardsToLSHand(skate, mirax);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(eye));
    }
}
