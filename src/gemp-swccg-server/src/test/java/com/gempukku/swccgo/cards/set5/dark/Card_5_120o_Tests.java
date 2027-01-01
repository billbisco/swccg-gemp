package com.gempukku.swccgo.cards.set5.dark;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_120o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("revolution", "1_62");
                    put("luke", "1_19");
                    put("lightsaber", "1_155");
                    put("ls_yavin", "1_135");
                }},
                new HashMap<>() {{
                    put("decree", "5_120o");
                    put("perimeter", "3_144");
                    put("north", "3_149");
                    put("tarkin", "1_179");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("kessel", "1_288");
                    put("hoth", "3_143");
                    put("tie", "1_304");
                    put("tie2", "1_304");
                    put("dungeon", "6_164");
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
    public void ImperialDecreePrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("decree").getBlueprint();

        assertEquals("Imperial Decree", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private int forceDrainWithLightsaber(VirtualTableScenario scn, boolean controlSecondRebelBaseLocation) {
        var decree = scn.GetDSCard("decree");
        var perimeter = scn.GetDSCard("perimeter");
        var north = scn.GetDSCard("north");
        var tarkin = scn.GetDSCard("tarkin");
        var trooper = scn.GetDSCard("trooper");
        var luke = scn.GetLSCard("luke");
        var lightsaber = scn.GetLSCard("lightsaber");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveLocationToTable(north);
        scn.MoveCardsToLocation(site, luke);
        scn.AttachCardsTo(luke, lightsaber);
        scn.MoveCardsToLocation(perimeter, tarkin);
        if (controlSecondRebelBaseLocation) {
            scn.MoveCardsToLocation(north, trooper);
        }
        scn.MoveCardsToDSHand(decree);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(decree);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, decree);

        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        scn.DSPass();
        scn.LSUseCardAction(lightsaber, "Add 1");
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
        return scn.GetForceDrainRemaining();
    }

    @Test
    public void ImperialDecreePrintedCancelsOpponentsForceDrainBonusesWhileYouControlTwoRebelBaseLocations() {
        var scn = GetScenario();
        assertEquals(1, forceDrainWithLightsaber(scn, true));
    }

    @Test
    public void ImperialDecreePrintedLeavesForceDrainBonusesWhileYouControlOnlyOneRebelBaseLocation() {
        var scn = GetScenario();
        assertEquals(2, forceDrainWithLightsaber(scn, false));
    }

    @Test
    public void ImperialDecreePrintedCancelsEffectsOfRevolutionWhileYouControlAPlanetSiteAndTwoSystems() {
        var scn = GetScenario();
        var decree = scn.GetDSCard("decree");
        var trooper = scn.GetDSCard("trooper");
        var kessel = scn.GetDSCard("kessel");
        var hoth = scn.GetDSCard("hoth");
        var tie = scn.GetDSCard("tie");
        var tie2 = scn.GetDSCard("tie2");
        var dungeon = scn.GetDSCard("dungeon");
        var revolution = scn.GetLSCard("revolution");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveLocationToTable(hoth);
        scn.MoveCardsToDSSideOfTable(decree);
        scn.MoveLocationToTable(dungeon);
        scn.MoveCardsToLSHand(revolution);
        scn.MoveCardsToLocation(dungeon, trooper);
        scn.MoveCardsToLocation(kessel, tie);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(revolution);
        scn.LSChooseCard(dungeon);
        scn.PassAllResponses();
        //test1: one system is not enough
        assertTrue(dungeon.isInverted()); //test1

        //test2: a planet site and two systems
        scn.MoveCardsToLocation(hoth, tie2);
        scn.DSPass();
        scn.LSPass();
        assertFalse(dungeon.isInverted()); //test2
    }
}
