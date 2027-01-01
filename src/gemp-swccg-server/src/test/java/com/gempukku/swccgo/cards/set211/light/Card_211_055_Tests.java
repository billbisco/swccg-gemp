package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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

/** Vice Admiral Holdo */
public class Card_211_055_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "211_55"); // Vice Admiral Holdo
                    put("corvette", "1_140"); // Corellian Corvette
                    put("falcon", "1_143"); // Millennium Falcon
                    put("luke", "1_19"); // Luke Skywalker
                    put("xwing", "2_71"); // Red 5
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ViceAdmiralHoldoStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Vice Admiral Holdo", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(1, card.getPolitics(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.RESISTANCE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.RESISTANCE);
            add(Icon.VIRTUAL_SET_11);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_VII);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ADMIRAL);
            add(Keyword.FEMALE);
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void ViceAdmiralHoldoAddsTwoToPowerOfCapitalStarshipOnly() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var corvette = scn.GetLSCard("corvette");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, corvette);
        int power = scn.GetPower(corvette);
        scn.BoardAsPilot(corvette, card);
        assertEquals(power + 2, scn.GetPower(corvette));
    }

    @Test
    public void ViceAdmiralHoldoAddsNoPowerToStarfighter() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var xwing = scn.GetLSCard("xwing");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, xwing);
        scn.BoardAsPilot(xwing, card);
        assertEquals(3, scn.GetPower(xwing));
    }

    @Test
    public void ViceAdmiralHoldoLeavesPlayWithCapitalStarshipToAddItsArmorAndHyperspeedToTotalBattleDestiny() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var corvette = scn.GetLSCard("corvette");
        var falcon = scn.GetLSCard("falcon");
        var luke = scn.GetLSCard("luke");
        var destroyer = scn.GetDSCard("destroyer");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, corvette, falcon, destroyer);
        scn.BoardAsPilot(corvette, card);
        scn.BoardAsPilot(falcon, luke);
        int x = scn.GetArmor(corvette) + scn.GetHyperspeed(corvette);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(lsSite);
        scn.LSUseCardAction(card, "out of play");
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, card, corvette);
        scn.PrepareLSDestiny(3);
        scn.SkipToDamageSegment(true);
        assertEquals(3 + x, scn.GetLSTotalDestiny());
    }
}
