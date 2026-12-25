package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_13_021_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "13_21");
                    put("yavin", "1_135");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("devastator", "1_301");
                    put("comeWithMe", "2_118");
                    put("lateral", "1_222");
                }},
                20,
                20,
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
    public void HanChewieAndTheFalconStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("falcon").getBlueprint();

        assertEquals("Han, Chewie, And The Falcon", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(6, card.getManeuver(), scn.epsilon);
        assertEquals(7, card.getHyperspeed(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.REFLECTIONS_III);
            add(Icon.MAINTENANCE);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void HanChewieAndTheFalconPermanentPilotsProvideAbilityPowerAndBattleDestiny() {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        var yavin = scn.GetLSCard("yavin");
        var devastator = scn.GetDSCard("devastator");

        scn.StartGame();
        //test1: ability 5; test2: power 4 + 5; test3: one battle destiny for ability and one added
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, falcon, devastator);
        assertEquals(5, scn.GetLSAbilityAtLocation(yavin)); //test1
        assertEquals(9, scn.GetPower(falcon)); //test2
        assertEquals(6, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), falcon), scn.epsilon);
        scn.LSStartBattleAndSkipToWeaponsSegment(yavin);
        assertEquals(2, scn.GetLSBattleDestinyCount()); //test3
    }

    @Test
    public void HanChewieAndTheFalconIsImmuneToComeWithMeAndLateralDamage() {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        var yavin = scn.GetLSCard("yavin");
        var devastator = scn.GetDSCard("devastator");
        var comeWithMe = scn.GetDSCard("comeWithMe");
        var lateral = scn.GetDSCard("lateral");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, falcon);
        for (var card : new PhysicalCardImpl[]{comeWithMe, lateral})
            assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), falcon, card.getBlueprint().getTitle()));
        assertFalse(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), falcon, devastator.getBlueprint().getTitle()));
    }

    @Test
    public void HanChewieAndTheFalconUsesThreeForceToMaintainAtEndOfYourTurn() {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        var yavin = scn.GetLSCard("yavin");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, falcon);
        scn.SkipToLSTurn(Phase.DRAW);
        int force = scn.GetLSForcePileCount();
        scn.LSPass();
        scn.DSPass();
        scn.LSChooseOption("Use 3 Force to maintain");
        scn.PassAllResponses();
        assertAtLocation(yavin, falcon);
        assertEquals(3, scn.GetLSUsedPileCount());
    }

    @Test
    public void HanChewieAndTheFalconIsPlacedOutOfPlayWhenSacrificed() {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        var yavin = scn.GetLSCard("yavin");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, falcon);
        scn.SkipToLSTurn(Phase.DRAW);
        scn.LSPass();
        scn.DSPass();
        scn.LSChooseOption("Sacrifice");
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, falcon);
    }
}
