package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_6_125_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corvette", "1_140");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("thul", "6_125");
                    put("hound", "4_168");
                    put("vsd", "2_155");
                    put("tanbris", "1_185");
                    put("vader", "1_168");
                    put("tatooine", "1_289");
                    put("stormtrooper", "1_194");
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
    public void ThulFainStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("thul").getBlueprint();

        assertEquals("Thul Fain", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.PILOT);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GAMBLER);
            add(Keyword.SMUGGLER);
        }});
    }

    /** Force used to deploy him aboard the starship. */
    private int DeployAboard(VirtualTableScenario scn, String starship) {
        var thul = scn.GetDSCard("thul");
        var tatooine = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard(starship));
        scn.MoveCardsToDSHand(thul);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(thul);
        scn.DSChooseCard(scn.GetDSCard(starship));
        scn.DSChoose("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(scn.GetDSCard(starship), thul));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void ThulFainDeploysFreeToYourIndependentStarship() {
        var scn = GetScenario();
        //test1: an independent starship
        //test2: a Star Destroyer
        assertEquals(0, DeployAboard(scn, "hound")); //test1
        assertEquals(2, DeployAboard(GetScenario(), "vsd")); //test2
    }

    /** Dark Side's total battle destiny with a destiny of 2 at Tatooine; Fain is aboard the Star Destroyer with the other character. */
    private int TotalDestiny(VirtualTableScenario scn, String other) {
        var corvette = scn.GetLSCard("corvette");
        var thul = scn.GetDSCard("thul");
        var vsd = scn.GetDSCard("vsd");
        var tatooine = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, vsd, corvette);
        scn.BoardAsPilot(vsd, thul, scn.GetDSCard(other));
        scn.DSStartBattleAndSkipToWeaponsSegment(tatooine);
        scn.PrepareDSDestiny(2);
        scn.PrepareLSDestiny(1);
        scn.SkipToEndOfPowerSegment(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void ThulFainAddsTwoToEachOfYourBattleDestinyDrawsWithTanbrisInBattleAtSystem() {
        var scn = GetScenario();
        //test1: with Lieutenant Tanbris
        //test2: with Vader, who adds 1 himself
        assertEquals(2 + 2, TotalDestiny(scn, "tanbris")); //test1
        assertEquals(2 + 1, TotalDestiny(GetScenario(), "vader")); //test2
    }

    @Test
    public void ThulFainAddsNothingToBattleDestinyAtSite() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var thul = scn.GetDSCard("thul");
        var tanbris = scn.GetDSCard("tanbris");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), thul, tanbris, stormtrooper, trooper);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(2);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(2, scn.GetDSTotalDestiny());
    }

    @Test
    public void ThulFainAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var thul = scn.GetDSCard("thul");
        var vsd = scn.GetDSCard("vsd");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, vsd);
        scn.BoardAsPilot(vsd, thul);
        assertEquals(6 + 2, scn.GetPower(vsd));
    }
}
