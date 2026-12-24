package com.gempukku.swccgo.cards.set1261.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Rebel Fleet (V), first copy of the Virtual Block 6.1 release sheet (2009-09-04), card #83; blanked 2009-09-21. */
public class Card_1261_119_Tests {
    private static final String MAKE_3 = "Make destiny = 3";
    private static final String RETRIEVE = "Retrieve";

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("fleet", "1261_119");
                    put("han", "1_11");
                    put("obiwan", "1_21");
                    put("boshek", "1_4"); // alien
                    put("biggs", "1_3"); // Rebel, destiny 2
                    put("leia", "1_17"); // Rebel
                    put("xwing", "1_146"); // Rebel starship
                    put("corvette", "1_140"); // Rebel starship
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("alter", "1_234");
                }},
                10, 10,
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
    public void RebelFleetVStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("fleet").getBlueprint();
        assertEquals("Rebel Fleet", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon); // the underlying Special Edition card's destiny
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
            add(Icon.LEGACY_BLOCK_6);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_6_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals("Deploy on table. While all your ability on table is provided by Rebels, Rebel starships, or Jedi: if you just drew a Rebel for destiny, may make that destiny = 3, and, once per battle, if you just drew a Rebel for destiny may retrieve a Rebel starship (or vice versa). (Immune to Alter.)", card.getGameText());
    }

    @Test
    public void RebelFleetVDeploysOnTable() {
        var scn = GetScenario();
        var fleet = scn.GetLSCard("fleet");
        scn.StartGame();
        scn.MoveCardsToLSHand(fleet);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(fleet);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, fleet);
    }

    /** Han and Obi-Wan (and optionally another character) battle Vader; Light draws the given card for battle destiny. */
    private VirtualTableScenario battleDrawing(String drawn, String extraCharacter, boolean fleetOnTable, String... lost) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        if (fleetOnTable)
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("fleet"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"), scn.GetLSCard("obiwan"), scn.GetDSCard("vader"));
        if (extraCharacter != null)
            scn.MoveCardsToLocation(site, scn.GetLSCard(extraCharacter));
        for (String card : lost)
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard(card));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(3);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard(drawn));
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToPowerSegment();
        assertTrue(scn.LSDecisionAvailable("battle destiny?"));
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        return scn;
    }

    /** Dark passes until Light may respond to the drawn destiny. */
    private static boolean offered(VirtualTableScenario scn, PhysicalCardImpl card, String action) {
        for (int i = 0; i < 3 && !scn.LSAnyDecisionsAvailable() && scn.DSAnyDecisionsAvailable(); i++)
            scn.DSPass();
        return scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(card, action);
    }

    @Test
    public void RebelFleetVMakesAJustDrawnRebelDestinyThree() {
        var scn = battleDrawing("biggs", null, true);
        var fleet = scn.GetLSCard("fleet");
        assertEquals(2, scn.GetLSCard("biggs").getBlueprint().getDestiny(), scn.epsilon);
        assertTrue(offered(scn, fleet, MAKE_3));
        scn.LSUseCardAction(fleet, MAKE_3);
        scn.PassAllResponses();
        assertEquals(3, scn.GetLSTotalDestiny(), scn.epsilon);
    }

    @Test
    public void RebelFleetVRetrievesARebelStarshipWhenARebelIsDrawnOncePerBattle() {
        var scn = battleDrawing("biggs", null, true, "leia", "xwing");
        var fleet = scn.GetLSCard("fleet");
        var xwing = scn.GetLSCard("xwing");
        var leia = scn.GetLSCard("leia");
        assertTrue(offered(scn, fleet, RETRIEVE));
        scn.LSUseCardAction(fleet, RETRIEVE);
        for (int i = 0; i < 6 && xwing.getZone() == Zone.LOST_PILE || xwing.getZone() == Zone.TOP_OF_LOST_PILE; i++) {
            if (scn.LSHasCardChoiceAvailable(xwing))
                scn.LSChooseCard(xwing);
            else if (scn.DSAnyDecisionsAvailable())
                scn.DSPass();
            else
                scn.LSPass();
        }
        assertFalse(scn.GetLSLostPile().contains(xwing));
        assertTrue(scn.GetLSLostPile().contains(leia)); // a Rebel, not a Rebel starship
        assertFalse(offered(scn, fleet, RETRIEVE)); // once per battle
    }

    @Test
    public void RebelFleetVRetrievesARebelWhenARebelStarshipIsDrawn() {
        var scn = battleDrawing("corvette", null, true, "xwing", "leia");
        var fleet = scn.GetLSCard("fleet");
        var xwing = scn.GetLSCard("xwing");
        var leia = scn.GetLSCard("leia");
        assertTrue(offered(scn, fleet, RETRIEVE));
        assertFalse(scn.LSCardActionAvailable(fleet, MAKE_3)); // only a Rebel's destiny becomes 3
        scn.LSUseCardAction(fleet, RETRIEVE);
        for (int i = 0; i < 6 && scn.GetLSLostPile().contains(leia); i++) {
            if (scn.LSHasCardChoiceAvailable(leia))
                scn.LSChooseCard(leia);
            else if (scn.DSAnyDecisionsAvailable())
                scn.DSPass();
            else
                scn.LSPass();
        }
        assertFalse(scn.GetLSLostPile().contains(leia));
        assertTrue(scn.GetLSLostPile().contains(xwing));
    }

    @Test
    public void RebelFleetVDoesNothingWhenANonRebelIsDrawn() {
        var scn = battleDrawing("boshek", null, true, "xwing", "leia");
        assertFalse(offered(scn, scn.GetLSCard("fleet"), MAKE_3));
        assertFalse(offered(scn, scn.GetLSCard("fleet"), RETRIEVE));
    }

    @Test
    public void RebelFleetVDoesNothingWhileAnAlienProvidesAbility() {
        var scn = battleDrawing("biggs", "boshek", true, "xwing", "leia");
        assertFalse(offered(scn, scn.GetLSCard("fleet"), MAKE_3));
        assertFalse(offered(scn, scn.GetLSCard("fleet"), RETRIEVE));
    }

    @Test
    public void RebelFleetVIsImmuneToAlter() {
        var scn = GetScenario();
        var alter = scn.GetDSCard("alter");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("fleet"));
        scn.MoveCardsToDSHand(alter);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(alter));
    }
}
