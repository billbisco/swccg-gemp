package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Toryn Farr */
public class Card_3_023o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "3_23o"); // Toryn Farr
                    put("falcon", "1_143"); // Millennium Falcon
                    put("speeder", "3_69"); // Snowspeeder
                    put("warroom", "3_57"); // Hoth: Echo Command Center (War Room)
                    put("generators", "3_61"); // Hoth: Main Power Generators (1st Marker)
                    put("cannon", "3_78"); // Planet Defender Ion Cannon
                    put("xwing", "1_146"); // X-wing
                    put("hoth", "3_55"); // Hoth
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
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
    public void TorynFarrStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Toryn Farr", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.HOTH);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }

    @Test
    public void TorynFarrAddsTwoToPowerOfStarshipShePilots() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var falcon = scn.GetLSCard("falcon");
        var hoth = scn.GetLSCard("hoth");

        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.MoveCardsToLocation(hoth, falcon);
        scn.BoardAsPilot(falcon, card);
        assertEquals(3 + 2, scn.GetPower(falcon));
    }

    @Test
    public void TorynFarrAddsNoPowerToVehicleShePilots() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var speeder = scn.GetLSCard("speeder");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, speeder);
        scn.BoardAsPilot(speeder, card);
        assertEquals(3, scn.GetPower(speeder));
    }

    @Test
    public void TorynFarrAddsOneToWeaponDestinyOfPlanetDefenderIonCannonFromWarRoom() {
        var scn = GetScenario();
        var destroyer = scn.GetDSCard("destroyer");

        FireCannon(scn, true);
        assertEquals(0, scn.GetPower(destroyer));
    }

    @Test
    public void TorynFarrIonCannonGetsNoBonusWhenNotAtWarRoom() {
        var scn = GetScenario();
        var destroyer = scn.GetDSCard("destroyer");

        FireCannon(scn, false);
        assertEquals(8, scn.GetPower(destroyer));
    }

    private void FireCannon(VirtualTableScenario scn, boolean atWarRoom) {
        var card = scn.GetLSCard("card");
        var hoth = scn.GetLSCard("hoth");
        var warroom = scn.GetLSCard("warroom");
        var generators = scn.GetLSCard("generators");
        var cannon = scn.GetLSCard("cannon");
        var xwing = scn.GetLSCard("xwing");
        var destroyer = scn.GetDSCard("destroyer");
        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(warroom);
        scn.MoveLocationToTable(generators);
        scn.MoveCardsToLocation(atWarRoom ? warroom : generators, card);
        scn.AttachCardsTo(generators, cannon);
        scn.MoveCardsToLocation(hoth, xwing, destroyer);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(5);
        scn.LSStartBattleAndSkipToWeaponsSegment(hoth);
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(cannon, "Fire");
        scn.LSChooseCard(destroyer);
        scn.PassAllResponses();
    }
}
